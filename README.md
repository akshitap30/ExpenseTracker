# ExpenseTracker

**A personal expense ledger with receipts, category analytics, and a monthly spending review.**

[![Java CI](https://github.com/akshitap30/ExpenseTracker/actions/workflows/ci.yml/badge.svg)](https://github.com/akshitap30/ExpenseTracker/actions/workflows/ci.yml) · [Quick start](#quick-start) · [Architecture](docs/ARCHITECTURE.md) · [Technology licenses](docs/TECHNOLOGY-LICENSES.md)

![Illustrated ledger showing groceries, a train fare, and a notebook recorded under three categories](docs/media/ledger.gif)

## From transaction to monthly review

| In the workspace | What you can do |
| --- | --- |
| **Transactions** | Record an amount, date, title, and category. Search, edit, or remove entries in your own ledger. |
| **Receipts** | Attach a PDF, JPEG, or PNG to an expense and download it later. Maximum file size is 10 MB. |
| **Analytics** | Compare category totals and see which purchases account for the largest share. |
| **AI review** | Choose a month for spending insights based on aggregate figures. Recorded totals remain available when the AI provider is offline. |

![Illustrated monthly review showing Food at 720 rupees, Travel at 180, and Shopping at 300](docs/media/review.gif)

*Both illustrations use the same fictional purchases.*

## Watch the AI workflow

![Local browser recording of a fictional café receipt being scanned, reviewed and saved, followed by a Gemini monthly review](docs/media/ai-demo.gif)

The recording uses a fictional ₹240 receipt in an isolated local database. Both extraction and monthly insights came from live Gemini requests. The editable draft only becomes a transaction after confirmation.

## Quick start

Use JDK 21, Node.js 22.12 or later, and PostgreSQL. Start in the repository root. For the local database, create a database named `expense_tracker` and give the configured user access. Redis on port 6379 enables summary caching.

**1. Configure the backend.** Create a local `.env` file in the repository root. Replace the example credentials and generate a random JWT secret of at least 32 bytes. For Compose, the application and PostgreSQL credentials must match.

```dotenv
POSTGRES_DB=expense_tracker
POSTGRES_USER=postgres
POSTGRES_PASSWORD=replace-with-your-database-password
DB_URL=jdbc:postgresql://localhost:5432/expense_tracker
DB_USERNAME=postgres
DB_PASSWORD=replace-with-your-database-password
JWT_SECRET=replace-with-a-random-secret-of-at-least-32-bytes
MAIL_USERNAME=
MAIL_PASSWORD=
UPLOAD_DIR=uploads

# Optional monthly insights via Google's compatible API
AI_PROVIDER=gemini
AI_BASE_URL=https://generativelanguage.googleapis.com/v1beta/openai
AI_MODEL=gemini-3.1-flash-lite
AI_API_KEY=
```

For welcome emails, supply Mailtrap credentials that permit delivery to your recipients. For Gemini, place the key in the backend environment and restart Spring Boot after changing it.

**2. Start the API** in PowerShell. On macOS or Linux use `./mvnw spring-boot:run`.

```powershell
.\mvnw.cmd spring-boot:run
```

**3. Start the web app** in a second terminal.

```sh
cd frontend
npm ci
npm run dev
```

Open the [web app](http://localhost:5173), create an account, then sign in. Vite forwards API requests to Spring Boot on port 8080. Explore the routes in [Swagger UI](http://localhost:8080/swagger-ui/index.html).

<details>
<summary><strong>Run the backend with Docker Compose</strong></summary>

The Dockerfile copies the packaged JAR. Build it first, then start the API, PostgreSQL, and Redis together. Keep ports 5432, 6379, and 8080 available for Compose. Start the frontend separately as above.

```powershell
.\mvnw.cmd package
docker compose up --build
```

</details>

## Inside the project

The React and TypeScript frontend calls a Spring Boot API. Spring Security authenticates requests with JWTs. PostgreSQL stores the ledger, Redis caches summaries, and receipt files live under the configured upload directory. The monthly review sends aggregate expense figures to the configured AI provider.

| Resource | Entry point |
| --- | --- |
| Frontend routes, configuration, and API mappings | [Frontend guide](frontend/README.md) |
| Backend structure and data flow | [Architecture notes](docs/ARCHITECTURE.md) |
| Monthly review API | `GET /api/ai/monthly-summary?month=YYYY-MM` with a bearer token |
| Backend tests | `.\mvnw.cmd test` on Windows or `./mvnw test` on macOS/Linux |
| Frontend production build | `npm run build` from the frontend directory |

## Authentication and verification

Access tokens last 15 minutes. Login also issues an opaque refresh token for a seven-day session. The server stores its SHA-256 digest, rotates it on `POST /auth/refresh`, and revokes it on `POST /auth/logout`. Both endpoints take a JSON body with a `refreshToken` field. The frontend performs refresh and logout automatically.

New accounts receive the USER role. ADMIN accounts can read operational metrics under `/actuator/metrics`. A database operator can promote an existing account by setting its `users.role` to `ADMIN` by account ID. Expense access remains owner-scoped for both roles.

Run `./mvnw verify` for the backend tests and the 70% JaCoCo line-coverage gate. With a running Docker engine, set `RUN_POSTGRES_TESTS=true` to include the PostgreSQL 16 Testcontainers query test. GitHub Actions sets this automatically, builds the frontend, and runs [the k6 workload](perf/dashboard.js) against disposable PostgreSQL and Redis services. The workflow publishes coverage, test reports, and per-route latency in its verification artifact.

### Measured results

[GitHub Actions run 48371571650](https://github.com/akshitap30/ExpenseTracker/actions/runs/48371571650) reported **83.73% backend line coverage** (746 of 891 lines). Its PostgreSQL integration test passed, and the frontend production build succeeded.

The k6 workload used one synthetic account with 30 expenses, 4 virtual users, and 120 reads per endpoint on a single GitHub-hosted runner. All 360 requests succeeded.

| Authenticated endpoint | p95 response time |
| --- | ---: |
| Dashboard summary | 31.19 ms |
| Paginated expenses | 31.24 ms |
| Category filter | 29.40 ms |

Redis recorded **116 hits and 4 misses**, a **96.67% hit rate** for this cold-start, read-only workload. These measurements describe the CI fixture and its small dataset.

## Licenses and credits

ExpenseTracker is © 2026 Akshita Pardeshi and released under the [MIT License](LICENSE). The [technology license inventory](docs/TECHNOLOGY-LICENSES.md) covers the Java and npm dependencies, database, cache, development tools, CI actions, and optional hosted services.
