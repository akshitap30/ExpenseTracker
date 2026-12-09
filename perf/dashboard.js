import http from 'k6/http'
import { check } from 'k6'
import { Trend } from 'k6/metrics'

const routes = [
  ['/expenses/summary', new Trend('summary_ms', true)],
  ['/expenses/page?page=0&size=10', new Trend('page_ms', true)],
  ['/expenses/category?category=Food', new Trend('category_ms', true)],
]
export const options = { vus: 4, iterations: 120, thresholds: { checks: ['rate==1'] } }
export default function () {
  for (const [path, trend] of routes) {
    const res = http.get('http://127.0.0.1:18080' + path, {
      headers: { Authorization: 'Bearer ' + __ENV.BENCH_TOKEN },
    })
    trend.add(res.timings.duration)
    check(res, { 'HTTP 200': r => r.status === 200 })
  }
}
export function handleSummary(data) {
  const report = { requests: data.metrics.http_reqs.values.count, success: data.metrics.checks.values.rate }
  for (const name of ['summary_ms', 'page_ms', 'category_ms']) {
    report[name] = data.metrics[name].values['p(95)']
  }
  return { 'target/benchmark.json': JSON.stringify(report, null, 2) }
}
