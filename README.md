# SpendLens

A personal finance tracker for Indian UPI and bank statements. Upload Google Pay, HDFC, or any other bank PDF/CSV statement and SpendLens automatically parses, categorizes, and visualizes your spending.

## Screenshots

<p align="center">
  <img src="docs/screenshot-login.svg" alt="Login" width="320"/>
  &nbsp;&nbsp;
  <img src="docs/screenshot-dashboard.svg" alt="Dashboard" width="580"/>
</p>

## Features

- **Google OAuth2 login** — sign in with your Google account
- **Guest demo** — try all features instantly with pre-loaded sample transactions, no account needed
- **Statement import** — upload Google Pay PDFs or CSV bank statements; async import with real-time progress
- **AI categorization** — merchants are auto-classified using Gemini AI (Food & Dining, Transport, Shopping, etc.)
- **Smart rules** — re-categorize any transaction and a rule is saved to override future imports for that merchant
- **Dashboard** — monthly spending breakdown with pie chart and budget velocity indicators
- **Budgets** — set monthly limits per category and track On Track / At Risk / Over Budget status
- **Subscriptions** — automatic detection of recurring monthly charges
- **Trends** — 6-month spending trend chart by category
- **Settings** — manage merchant classification rules

## Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 21, Spring Boot 3, Spring Security, Spring Data JPA |
| Database | PostgreSQL + Flyway migrations |
| Auth | Google OAuth2 + JWT (HttpOnly, SameSite=Strict cookies) |
| AI | Google Gemini API (merchant classification) |
| File storage | Local filesystem (dev) / AWS S3 (prod) |
| Encryption | AES-256 for transaction descriptions at rest |
| Frontend | React 18, TypeScript, Vite, TanStack Query |
| Styling | Tailwind CSS |
| Charts | Recharts |

## Project Structure

```
bmad/
├── spendlens-api/      # Spring Boot backend (port 8081)
│   └── src/main/java/com/spendlens/
│       ├── controller/ # REST endpoints
│       ├── service/    # Business logic
│       ├── domain/     # JPA entities
│       ├── parser/     # PDF/CSV statement parsers
│       ├── security/   # JWT + OAuth2
│       └── repository/ # Spring Data repositories
└── spendlens-web/      # React frontend (port 5173)
    └── src/
        ├── features/   # Feature modules (dashboard, transactions, etc.)
        ├── shared/     # Shared components and utilities
        └── types/      # TypeScript API types
```

## Getting Started

### Prerequisites

- Java 21+
- Node.js 18+
- PostgreSQL 14+
- Google Cloud project with OAuth2 credentials
- Google Gemini API key (optional — falls back to "Other" category without it)

### Database setup

```sql
CREATE DATABASE spendlens;
CREATE USER spendlens WITH PASSWORD 'spendlens';
GRANT ALL PRIVILEGES ON DATABASE spendlens TO spendlens;
```

### Environment variables

Copy `start-backend.bat` and fill in your values:

| Variable | Description |
|----------|-------------|
| `SPRING_PROFILES_ACTIVE` | Set to `dev` for local development |
| `DATABASE_URL` | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/spendlens` |
| `DATABASE_USERNAME` | Database user |
| `DATABASE_PASSWORD` | Database password |
| `GOOGLE_CLIENT_ID` | OAuth2 client ID from Google Cloud Console |
| `GOOGLE_CLIENT_SECRET` | OAuth2 client secret |
| `JWT_SECRET` | Base64-encoded secret, min 256 bits |
| `GEMINI_API_KEY` | Gemini API key for AI categorization |
| `FRONTEND_URL` | Frontend origin, e.g. `http://localhost:5173` |

### Run locally

**Backend:**
```bash
# Windows
start-backend.bat

# Or manually
set SPRING_PROFILES_ACTIVE=dev
cd spendlens-api
mvn spring-boot:run -Dmaven.test.skip=true
```

**Frontend:**
```bash
# Windows
start-frontend.bat

# Or manually
cd spendlens-web
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173) and sign in with Google.

### First use

1. Sign in with Google
2. Go to **Statements** and upload a Google Pay PDF or bank CSV
3. Wait for the import to complete (real-time progress shown)
4. View categorized transactions in **Transactions**
5. Check **Dashboard** for your spending breakdown

## Supported Statement Formats

| Format | Notes |
|--------|-------|
| Google Pay PDF | Auto-detected by content even if filename doesn't contain "gpay" |
| CSV | Generic CSV with date, description, amount columns |

## Production Deployment

Set `SPRING_PROFILES_ACTIVE=prod` and configure `application-prod.yml` with:
- Real PostgreSQL connection
- AWS S3 bucket for file storage
- `COOKIE_SECURE=true`
- A strong random `JWT_SECRET`

## License

MIT
