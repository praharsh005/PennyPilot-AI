# PennyPilot AI

**Your money, minus the guesswork.**

PennyPilot AI is a full-stack personal-finance app: a polished Android client backed by a FastAPI service that turns bank statements into categorized spending, budgets, insights, risk assessment and an explainable investment plan.

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![FastAPI](https://img.shields.io/badge/Backend-FastAPI-009688?logo=fastapi&logoColor=white)
![Python](https://img.shields.io/badge/Python-3.12-3776AB?logo=python&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-0E5C4A)

---

## Why PennyPilot

Most finance apps stop at a pie chart. PennyPilot closes the loop:

1. **Upload** a PDF or CSV bank statement.
2. **Parse & categorize** every transaction with a rules + ML pipeline.
3. **Understand** where the money goes with trends, budgets and recurring-bill detection.
4. **Plan** with a risk questionnaire, credit-health score, loan eligibility and a what-if simulator.
5. **Ask** questions that are grounded in the user's own verified data — never invented numbers.

All financial data is scoped to the signed-in user. Statements are parsed server-side, the Android cache is encrypted, and the app ships with no analytics or ad SDKs.

## Screenshots

| Home | Insights | Budgets |
|:---:|:---:|:---:|
| <img src="docs/screenshots/home.png" width="260" alt="Home screen" /> | <img src="docs/screenshots/insights.png" width="260" alt="Insights screen" /> | <img src="docs/screenshots/budgets.png" width="260" alt="Budgets screen" /> |

| Plan | Ask | Investment plan |
|:---:|:---:|:---:|
| <img src="docs/screenshots/plan.png" width="260" alt="Plan hub" /> | <img src="docs/screenshots/ask.png" width="260" alt="Ask screen" /> | <img src="docs/screenshots/investment-plan.png" width="260" alt="Investment plan" /> |

## Features

| Area | What it does |
|---|---|
| **Statements** | PDF/CSV upload with format auto-detection, duplicate-safe ingest, paginated statement history |
| **Transactions** | Server-side categorization (rules → TF-IDF + Logistic Regression → fallback), manual corrections that feed the model, pagination and filters |
| **Insights** | Monthly summary, 6-month trend chart, category breakdown, savings rate |
| **Budgets** | Per-category monthly limits with live spend, utilisation bars and overrun alerts |
| **Recurring & EMIs** | Detects recurring subscriptions and loan EMIs, predicts the next expected date |
| **Risk profile** | 10-question risk-tolerance questionnaire blended 50/50 with spending behaviour into an explainable 0–100 score |
| **Investment plan** | Risk-aware allocation, market-data quotes, safe-EMI and loan-eligibility estimates, what-if spending simulator |
| **Ask PennyPilot** | Grounded assistant that explains the user's own overview, budgets, recurring items and plan (optional LLM) |
| **Offline-first client** | Encrypted Room cache, token store in DataStore, queued category corrections replayed on reconnect |
| **Security** | JWT access/refresh rotation, BCrypt hashing, per-user isolation, rate limiting, Keystore-sealed database passphrase |

## Tech stack

**Android** — Kotlin, Jetpack Compose, Material 3, Navigation Compose, Hilt, Retrofit + OkHttp, Kotlinx Serialization, Room + SQLCipher, DataStore, Coroutines/Flow, MVVM + Clean Architecture.

**Backend** — Python 3.12, FastAPI, SQLAlchemy 2, Alembic, Pydantic v2, PostgreSQL (SQLite supported for local development), PyJWT, bcrypt, pypdf, scikit-learn, joblib.

**Infrastructure** — Docker Compose for the API + PostgreSQL, Gradle 9 wrapper, release signing kept out of version control.

## Architecture

```mermaid
flowchart LR
    subgraph Android
        UI[Compose UI<br/>5 tabs + detail screens] --> VM[ViewModels]
        VM --> REPO[Repositories]
        REPO --> API[Retrofit API]
        REPO --> ROOM[(Room + SQLCipher)]
    end

    API -->|HTTPS / JSON| FASTAPI[FastAPI API]
    subgraph Backend
        FASTAPI --> AUTH[Auth + rate limiting]
        FASTAPI --> SVC[Services<br/>statements · insights · risk · recommendations]
        SVC --> PARSERS[PDF / CSV parsers]
        SVC --> ML[Rules + TF-IDF / Logistic Regression]
        SVC --> DB[(PostgreSQL / SQLite)]
        SVC --> LLM[Optional LLM]
    end
```

The backend follows a layered `API → Services → Repositories → Domain` design with a unified error contract. The Android client mirrors it with `ui → viewmodel → repository → remote/local`, so screens never talk to the network directly.

## Repository layout

```text
PennyPilot-AI/
├── android/                  # Kotlin + Compose app
│   ├── app/src/main/         # UI, view models, repositories, Room, DI
│   ├── app/src/test/         # 119 JVM unit tests
│   └── gradle/               # version catalog + wrapper
├── backend/
│   ├── app/
│   │   ├── api/v1/           # auth, statements, transactions, budgets,
│   │   │                     # insights, risk, recommendations, assistant
│   │   ├── services/         # business logic
│   │   ├── parsers/          # PDF + CSV statement parsers
│   │   ├── repositories/     # SQLAlchemy data access
│   │   ├── models/           # ORM entities
│   │   ├── schemas/          # Pydantic contracts
│   │   └── ml/               # categorizer + taxonomy
│   ├── alembic/              # migrations
│   ├── tests/                # unit + integration suites
│   └── Dockerfile
├── docs/
│   ├── reports/              # engineering, phase and release reports
│   └── screenshots/
├── docker-compose.yml
├── CHANGELOG.md
└── LICENSE
```

## Getting started

### Prerequisites

- **Python 3.12+** and `pip`
- **JDK 17** and **Android Studio** (SDK 37, Android 8.0+ device/emulator)
- Optional: **Docker Desktop** for the PostgreSQL stack

### 1. Backend — Docker (recommended)

```bash
docker compose up --build
```

The API starts at `http://localhost:8000`, applies Alembic migrations automatically, and uses PostgreSQL from the Compose stack.

### 2. Backend — local Python

```bash
cd backend
python -m venv .venv
# Windows
.venv\Scripts\activate
# macOS / Linux
source .venv/bin/activate

pip install -r requirements.txt
cp .env.example .env        # Windows: copy .env.example .env
alembic upgrade head
uvicorn app.main:app --reload --port 8000
```

For a zero-setup local database, point `DATABASE_URL` at SQLite before starting:

```bash
# Windows PowerShell
$env:DATABASE_URL = "sqlite:///./dev_pennypilot.db"
# macOS / Linux
export DATABASE_URL="sqlite:///./dev_pennypilot.db"
```

Useful URLs:

- API docs: <http://localhost:8000/docs>
- Health: <http://localhost:8000/api/v1/health>

### 3. Android app

Open the `android/` folder in Android Studio and run the `app` configuration, or build from the terminal:

```bash
cd android
# Windows
.\gradlew.bat :app:assembleDebug
# macOS / Linux
./gradlew :app:assembleDebug
```

The debug APK lands in `android/app/build/outputs/apk/debug/app-debug.apk`.

The debug build targets `http://127.0.0.1:8000/api/v1/`. To connect an emulator to a backend running on the host:

```bash
adb reverse tcp:8000 tcp:8000
```

`10.0.2.2` also reaches the host from the standard Android emulator; update `API_BASE_URL` in `android/app/build.gradle.kts` if you prefer that route. Cleartext HTTP is enabled **only** in debug builds.

### 4. Release builds

```bash
# Point at your production HTTPS endpoint
.\gradlew.bat :app:assembleRelease -PPENNYPILOT_API_BASE_URL=https://api.yourdomain.com/api/v1/
```

- Copy `android/keystore.properties.example` to `android/keystore.properties`, fill in the keystore paths and passwords. Signing files are git-ignored and never committed.
- Without a keystore the release APK is built **unsigned** and is not shippable. The build prints an explicit warning.
- `PENNYPILOT_API_BASE_URL` can also be provided as an environment variable.

## Configuration

Copy `backend/.env.example` to `backend/.env` and adjust:

| Variable | Purpose |
|---|---|
| `DATABASE_URL` | `postgresql+psycopg2://…` in production, `sqlite:///./dev_pennypilot.db` locally |
| `JWT_SECRET_KEY` | Strong random secret; production startup fails on the default value |
| `ACCESS_TOKEN_EXPIRE_MINUTES` / `REFRESH_TOKEN_EXPIRE_DAYS` | Token lifetimes |
| `CORS_ORIGINS` | JSON array of allowed origins |
| `MAX_UPLOAD_MB` | Upload size ceiling (default 10 MB) |
| `LLM_BASE_URL`, `LLM_API_KEY`, `LLM_MODEL` | Optional OpenAI-compatible endpoint for the Ask tab |

> The Ask tab is intentionally disabled until all three LLM values are configured. The API returns `503 llm_not_configured` instead of fabricating an answer.

## API overview

All routes are under `/api/v1`.

| Route | Method | Description |
|---|---|---|
| `/auth/register`, `/auth/login`, `/auth/refresh` | POST | JWT access/refresh rotation |
| `/auth/me` | GET | Current user |
| `/statements` | GET | Paginated statement history |
| `/statements/upload` | POST | Upload a PDF/CSV statement |
| `/transactions` | GET | Paginated, filterable transactions |
| `/transactions/{id}/category` | PATCH | Correct a category (feeds the model) |
| `/budgets`, `/budgets/{category}` | GET / PUT / DELETE | Monthly category budgets |
| `/insights/summary`, `/insights/monthly-trends`, `/insights/category-breakdown` | GET | Spending insights |
| `/insights/recurring` | GET | Recurring bills and EMIs |
| `/insights/risk-profile` | GET | Credit-health snapshot |
| `/risk/questions`, `/risk/questionnaire`, `/risk/profile` | GET / PUT / GET | Risk-tolerance flow |
| `/recommendations`, `/recommendations/what-if` | GET / POST | Investment plan and simulator |
| `/assistant/chat` | POST | Grounded assistant (requires LLM config) |
| `/categories` | GET | Authoritative category taxonomy |
| `/health` | GET | Liveness + database check |

Errors share one envelope:

```json
{ "error": { "code": "invalid_month", "message": "Month must use YYYY-MM", "details": {} } }
```

## Tests

```bash
# Backend — unit + integration
cd backend
pytest

# Android — JVM unit tests
cd android
.\gradlew.bat :app:testDebugUnitTest
```

Backend tests run against an isolated SQLite database and exercise auth, parsing, categorization, budgets, insights, risk and recommendations. Android tests cover view models, repositories, formatting and offline queue behaviour.

Current suite: **239 backend tests** and **119 Android JVM tests**, all passing.

## Security & privacy

- Passwords are hashed with BCrypt; access tokens are short-lived and refresh tokens rotate on every use.
- Every query is scoped by `user_id`; integration tests cover cross-user isolation.
- Login/register endpoints are rate-limited per client.
- The Android Room database is encrypted with SQLCipher; the passphrase is generated on-device and sealed by the Android Keystore.
- Tokens live in DataStore, never in logs. Release builds disable cleartext traffic and Android backups.
- No secrets, keystores, databases or `.env` files are tracked in this repository.

## Known limitations

- The assistant needs an external OpenAI-compatible LLM; without it the tab explains that it is not configured.
- Release signing and the production API URL must be supplied by the operator.
- Market quotes use a public data source and are informational, not investment advice.

## Documentation

- [Engineering report](docs/reports/ENGINEERING_REPORT.md)
- [Release readiness review](docs/reports/RELEASE_READINESS_REPORT.md)
- [Phase 2 completion report](docs/reports/PHASE_2_COMPLETION_REPORT.md)
- [Phase 3 completion report](docs/reports/PHASE_3_COMPLETION_REPORT.md)
- [Phase 3 verification report](docs/reports/PHASE_3_VERIFICATION_REPORT.md)
- [Changelog](CHANGELOG.md)

## License

MIT — see [LICENSE](LICENSE).

---

Built as a B.Tech final-year major project. If PennyPilot helped you think about your money more clearly, a star is appreciated.
