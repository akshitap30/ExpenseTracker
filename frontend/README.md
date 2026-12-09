# ExpenseTracker frontend

A responsive React and TypeScript interface for the existing Spring Boot ExpenseTracker API. It uses the real backend for authentication and expense data; it does not include a mock-data mode.

## API contract mapping

| Backend endpoint | Frontend API function | Page / component |
|---|---|---|
| `POST /auth/login` (`username`, `password` → `{ token }`) | `authApi.login` | Sign in |
| `POST /auth/register` (`username`, `email`, `password`) | `authApi.register` | Create account |
| `GET /expenses/summary` (`totalAmount`, `expenseCount`) | `expenseApi.summary` | Overview KPI |
| `GET /expenses` (current user’s expenses) | `expenseApi.all` | Overview, analytics, receipts |
| `GET /expenses/page?page=&size=` (Spring `Page`) | `expenseApi.page` | Transactions pagination |
| `GET /expenses/search?title=` | `expenseApi.search` | Transaction title search |
| `GET /expenses/category?category=` | `expenseApi.byCategory` | Category filter |
| `POST /expenses`, `PUT /expenses/{id}`, `DELETE /expenses/{id}` | `expenseApi.create/update/remove` | Add, edit, remove transactions |
| `POST /expenses/{id}/receipt` (`multipart/form-data`, field `file`) | `expenseApi.uploadReceipt` | Receipt upload |
| `GET /expenses/{id}/receipt` (binary download) | `expenseApi.downloadReceipt` | Receipt open/download |
| `GET /api/ai/monthly-summary?month=YYYY-MM` | `aiApi.monthlySummary` | AI monthly review |

```mermaid
flowchart LR
  UI[React pages] --> Q[TanStack Query]
  Q --> API[Typed API functions]
  API --> AX[Axios client + JWT]
  AX -->|Bearer token| SB[Spring Boot API]
  SB --> PG[(PostgreSQL)]
  SB --> RD[(Existing Redis summary cache)]
  SB --> AI[AI provider, monthly review only]
```

## Features

- JWT sign in and registration using the backend’s username-based request contract. The client attaches a 15-minute bearer token, rotates the refresh token after a 401, and revokes the refresh token at sign-out.
- Overview with the backend’s cached total/count, current month total derived from returned expenses, recent activity, and category distribution.
- Transaction creation, editing, deletion, title search, category filtering, date filtering, sorting, and pagination.
- Receipt upload with image preview and the backend’s PDF/JPG/PNG, 10 MB constraints; attached receipts can be opened or downloaded.
- Monthly AI review with category totals, insights, suggestions, and the backend’s `AI_UNAVAILABLE`/`NO_EXPENSES` statuses.
- Analytics derived from the expense records returned by `GET /expenses`.
- Responsive desktop sidebar, mobile bottom navigation, reduced-motion support, visible keyboard focus, and inline loading/error/empty states.

## Stack

React 19, TypeScript, Vite, React Router, TanStack Query, Axios, React Hook Form, Zod, Framer Motion, Lucide React, and Recharts.

## Local setup

Requirements: Node.js 20.19+ or 22.12+, npm, and the Spring Boot backend running on port `8080`.

```bash
cd frontend
npm install
npm run dev
```

Open the Vite URL shown in the terminal (normally `http://localhost:5173`). The Vite development server proxies `/auth`, `/expenses`, and `/api` to `http://localhost:8080`, so local development avoids browser CORS restrictions.

Copy `.env.example` to `.env` to set local frontend variables. `VITE_API_BASE_URL` may be left empty for the development proxy. For a production build, set it to the public Spring Boot API origin, such as `https://api.example.com`, before building.

The backend still needs its existing environment variables for PostgreSQL, JWT, and mail. To run it with Docker Compose, start from the repository root using its `.env` and `docker compose up --build`. For local frontend development without Docker, start Spring Boot with its normal environment configuration.

## Build and preview

```bash
npm run build
npm run preview
```

`npm run build` performs TypeScript project checks and emits the static site to `frontend/dist`. Deploy that directory to any static host configured to route unknown paths to `index.html`.

## Deployment and CORS

Set `VITE_API_BASE_URL` to the deployed backend origin at build time. Configure the backend `CORS_ALLOWED_ORIGINS` variable as a comma-separated list of exact frontend origins (scheme and host, no path), for example `https://expenses.example.com`. The backend defaults to `http://localhost:5173` for local development. The API uses the JWT `Authorization` header and does not require cookie credentials.

Never put API keys or backend secrets in frontend variables. `VITE_*` values are included in public browser assets.

## Known API limits

- The backend has no date-range, combined search/filter, server sort, or comparison endpoint. Title/category filters use the available endpoints; date filtering and sorting are applied to the data returned to the current view.
- Analytics are derived client-side from `GET /expenses`, because no analytics endpoint exists. The backend’s all-expense endpoint is unpaged; very large accounts may benefit from a future aggregate endpoint.
- Receipt files belong to an expense. The receipt page lists attachments. In the new expense form, selecting a PNG or JPEG sends it to the configured vision model. The user reviews the returned fields and confirms before an expense is created.
- The backend does not expose profile/settings routes, budgets, recurring transactions, or month-over-month statistics. Those are not simulated here.
- The monthly AI endpoint is available only when the backend AI provider is configured. Its deterministic fallback is labeled and not presented as AI-generated.

## Screenshots

Add current desktop and mobile screenshots here after running the app against a local backend. Do not use fabricated transaction data in product screenshots.
