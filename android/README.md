# PennyPilot AI — Android app

Kotlin + Jetpack Compose client for PennyPilot AI. The app is a five-tab personal-finance workspace (Home, Insights, Budgets, Plan, Ask) plus stack destinations for statements, upload, recurring bills, risk profile and the investment plan.

## Stack

- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- MVVM + Clean Architecture (`ui → viewmodel → repository → remote/local`)
- Hilt for dependency injection
- Retrofit + OkHttp with an auth interceptor and refresh authenticator
- Room + SQLCipher for the encrypted offline cache
- DataStore for the JWT pair
- Kotlinx Serialization, Coroutines/Flow

## Build & run

Open this folder in Android Studio and run the `app` configuration, or use the wrapper:

```bash
# Debug APK
.\gradlew.bat :app:assembleDebug

# JVM unit tests
.\gradlew.bat :app:testDebugUnitTest
```

The debug API base URL is `http://127.0.0.1:8000/api/v1/`; connect the emulator to a host backend with:

```bash
adb reverse tcp:8000 tcp:8000
```

Cleartext HTTP is allowed only in the debug variant (`src/debug/res/xml/network_security_config.xml`). Release builds require an HTTPS endpoint supplied via `PENNYPILOT_API_BASE_URL` and signing details in the git-ignored `keystore.properties`.

## Source map

```text
app/src/main/java/com/pennypilot/app/
├── data/
│   ├── local/          # Room entities, DAOs, SQLCipher database, token store
│   ├── remote/         # Retrofit API, DTOs, interceptors, mappers
│   └── repository/     # Auth, statements, transactions, budgets, insights, plan
├── di/                 # Hilt modules
├── domain/             # Models and API error types
├── ui/
│   ├── auth/           # Welcome back / create account
│   ├── home/           # Overview, transactions, quick actions
│   ├── insights/       # Summary, trends, category breakdown
│   ├── budgets/        # Budget CRUD and overrun states
│   ├── plan/           # Plan hub
│   ├── assistant/      # Ask PennyPilot
│   ├── recommendations/# Investment plan + what-if simulator
│   ├── recurring/      # Recurring bills and EMIs
│   ├── risk/           # Questionnaire and risk profile
│   ├── statements/     # Statement history
│   ├── upload/         # Statement upload
│   ├── components/     # Shared design-system components
│   ├── theme/          # Emerald/paper design language
│   └── util/           # Formatting helpers
```

## Design language

Deep emerald (`#0E5C4A`) on warm paper (`#F6F7F3`), brass accents, custom typography and shapes, flat bordered cards, category avatars and a small shared component library (`PennyTopBar`, `PennyCard`, `StatTile`, `Callout`, `EmptyState`, `StatusPill`, `MoneyText`).
