#!/usr/bin/env bash
# Run only against the disposable PostgreSQL and Redis services in CI.
set -euo pipefail
export SERVER_PORT=18080 SPRING_MAIL_HOST=127.0.0.1 SPRING_MAIL_PORT=1
java -jar target/ExpenseTracker-*.jar >target/benchmark-server.log 2>&1 &
server=$!
trap 'kill "$server" 2>/dev/null || true' EXIT
base=http://127.0.0.1:18080
for i in {1..90}; do
  if curl -fsS "$base/actuator/health" >/dev/null 2>&1; then break; fi
  sleep 1
done
post() { curl -fsS -H 'Content-Type: application/json' -d "$2" "$base$1"; }
account='{"username":"benchmark","email":"benchmark@example.invalid","password":"ephemeral-bench-pass"}'
post /auth/register "$account" >/dev/null
export BENCH_TOKEN
BENCH_TOKEN=$(post /auth/login "$account" | jq -er .token)
# Use a separate metrics identity. Load traffic uses an ordinary user.
admin='{"username":"metrics","email":"metrics@example.invalid","password":"ephemeral-metrics-pass"}'
post /auth/register "$admin" >/dev/null
PGPASSWORD="$DB_PASSWORD" psql -h localhost -U "$DB_USERNAME" -d expense_tracker_test -v ON_ERROR_STOP=1 -c "UPDATE users SET role='ADMIN' WHERE username='metrics'"
metrics_token=$(post /auth/login "$admin" | jq -er .token)
for i in {1..30}; do
  curl -fsS -H "Authorization: Bearer $BENCH_TOKEN" -H 'Content-Type: application/json' -d "{\"title\":\"Item $i\",\"amount\":$i,\"category\":\"Food\",\"date\":\"2026-01-01\"}" "$base/expenses" >/dev/null
done
counter() { curl -fsS -H "Authorization: Bearer $metrics_token" "$base/actuator/metrics/expense.cache.$1" | jq -er '.measurements[0].value'; }
hits=$(counter hits); misses=$(counter misses)
k6 run perf/dashboard.js
jq --argjson h "$(counter hits)" --argjson m "$(counter misses)" --argjson h0 "$hits" --argjson m0 "$misses" '. + {hits:($h-$h0), misses:($m-$m0)} | . + {hit_rate:(.hits/(.hits+.misses))}' target/benchmark.json >target/performance.json
cat target/performance.json
