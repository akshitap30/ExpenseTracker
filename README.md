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

## Licenses and credits

ExpenseTracker is © 2026 Akshita Pardeshi and released under the [MIT License](LICENSE). The [technology license inventory](docs/TECHNOLOGY-LICENSES.md) covers the Java and npm dependencies, database, cache, development tools, CI actions, and optional hosted services.
