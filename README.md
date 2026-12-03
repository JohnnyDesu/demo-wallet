# DemoWallet — Android Mobile Wallet

## 1. Overview
**Demo Wallet** is a lightweight, multi-currency Android wallet application built with Kotlin and XML Views. It allows an authenticated user to view balances across multiple currency accounts (`USD`, `EUR`, `SGD`) and inspect each account's 30-day transaction statement ordered from newest to oldest, complete with running post-transaction balances.

The codebase prioritizes clean separation of concerns, financial calculation accuracy (`BigDecimal`), minimal external dependencies, and testability over UI complexity.

---

## 2. Requirements
* **Platform:** Android 8.0 (API 26) through Android 16 (API 36)
* **Compile SDK:** 36
* **JDK:** Java 17 (bundled with Android Studio Ladybug / Meerkat or newer)
* **Build System:** Gradle 8.x with Android Gradle Plugin `8.13.2` and Kotlin `2.1.10`
* **IDE:** Android Studio Ladybug (2024.2.1+) or newer recommended

---

## 3. How to Run

### Clone & Build from Terminal
```bash
git clone <https://github.com/JohnnyDesu/demo-wallet.git>
cd demo-wallet

# Run unit tests and Android Lint static/security analysis
./gradlew testDebugUnitTest lintDebug

# Assemble debug APK
./gradlew assembleDebug
```
*(On Windows, substitute `./gradlew` with `.\gradlew.bat`.)*

### Install & Launch on a Connected Emulator or Device
```bash
./gradlew installDebug
adb shell am start -n com.hybrid.demowallet/.MainActivity
```
Alternatively, open the root directory in **Android Studio**, wait for Gradle sync to complete, select an emulator or physical device (API 26+), and click **Run ('app')**. No API keys, local secrets, or external backend setup are required.

---

## 4. Test Credentials
Use the mocked authentication credentials below on the Login screen:

* **Username:** `demo@example.com`
* **Password:** `password123`

---

## 5. Architecture

### Layered Clean Architecture + MVVM
The project is structured into three unidirectional layers so UI components never depend on data-source details:

```text
Presentation Layer (ui/)
  Fragments (XML + ViewBinding) -> ViewModels (StateFlow)
        │
        ▼
Domain Layer (domain/)
  UseCases (LoginUseCase, GetAccountStatementUseCase) + Repository Interfaces + Domain Models
        │
        ▼
Data Layer (data/)
  Repository Implementations -> Room Database (local/) + MockWalletService (remote/)
```

### Layer Responsibilities & Data Flow
1. **Presentation (`ui/`)**: Fragments render immutable `StateFlow` UI states (`Loading`, `Success`, `Empty`, `Error`) exposed by Jetpack `ViewModel`s and forward user actions. Zero business validation, SQL, or service logic lives in Fragments.
2. **Domain (`domain/`)**: Pure Kotlin module free of Android framework imports. Contains domain models (`WalletAccount`, `Transaction`), repository contracts (`AuthRepository`, `WalletRepository`), and business rules (`LoginUseCase`, `GetAccountStatementUseCase`).
3. **Data (`data/`)**: `WalletRepositoryImpl` and `AuthRepositoryImpl` coordinate `MockWalletService` (simulating remote auth and multi-currency ledger data) with a local `Room` SQLite cache (`WalletDatabase`) that serves as the reactive single source of truth via Kotlin `Flow`.

### Key Engineering Decisions
* **`BigDecimal` for Monetary Values:** All balances and transaction amounts use `BigDecimal` in domain logic and exact plain-string serialization in SQLite to prevent IEEE 754 floating-point rounding errors.
* **Centralized Currency Formatting:** `CurrencyFormatter` formats balances and signed amounts across `USD` (`$`), `EUR` (`€`), `SGD` (`S$`), and fallback ISO 4217 currencies in one place without per-account duplication.
* **Injectable Clock for Time-Window Logic:** `GetAccountStatementUseCase` accepts a `clockMillis: () -> Long` provider so 30-day cutoff boundaries are 100% deterministic in unit tests.
* **Manual Dependency Container (`WalletApp`):** Dependencies are wired explicitly in `WalletApp` + `WalletViewModelFactory` rather than introducing annotation-processing DI frameworks (Hilt/Dagger) for a 3-screen app.

---

## 6. Dependencies
Following a **"less is more"** philosophy, networking/JSON/mocking frameworks (Retrofit, OkHttp, Gson, Hilt, MockK) were intentionally omitted in favor of standard Kotlin & Android SDK APIs (`java.math.BigDecimal`, `java.time.format.DateTimeFormatter`, in-memory test fakes). Every included library serves a distinct purpose:

| Dependency | Purpose |
| :--- | :--- |
| `androidx.appcompat` / `core-ktx` / `constraintlayout` | Core Android backward compatibility and responsive XML layouts. |
| `com.google.android.material:material` | Accessible Material 3 form inputs, cards, toolbar, and error states. |
| `androidx.lifecycle:lifecycle-viewmodel-ktx` & `runtime-ktx` | Configuration-surviving MVVM `ViewModel`s and lifecycle-safe `repeatOnLifecycle` state collection. |
| `androidx.navigation:navigation-fragment-ktx` & `ui-ktx` | Single-Activity fragment navigation and deterministic back-stack clearing on Login/Logout. |
| `androidx.room:room-runtime` & `room-ktx` (with KSP) | Structured local SQLite caching with reactive `Flow` queries and compile-time SQL verification. |
| `kotlinx-coroutines-android` | Structured concurrency for non-blocking database and simulated remote calls. |
| `junit:junit` & `kotlinx-coroutines-test` *(test only)* | Fast JVM unit testing of UseCases, ViewModels, and formatters. |

---

## 7. Security
### Security Controls Implemented
* **No Sensitive Logging:** Passwords and session tokens are never written to `Logcat` or network interceptors.
* **Password Hygiene:** The password input buffer in `LoginFragment` is cleared immediately upon authentication, and passwords are never persisted to disk.
* **Sandbox & Backup Hardening:** `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, and `data_extraction_rules.xml` prevent ADB/cloud extraction of the local SQLite database and session preferences.
* **Logout Cleanup:** Logging out clears both the session token (`SessionManager`) and cached account/transaction tables in Room (`ON DELETE CASCADE`).
* **No Real Secrets:** Only the documented demo mock credentials exist in `MockWalletService` for offline evaluation; `.gitignore` blocks keystores and local properties.

### Static Analysis Performed
Ran Android Lint (`./gradlew lintDebug`) with security rules (`TrustAllX509TrustManager`, `BadHostnameVerifier`, `HardcodedDebugMode`, `ExportedContentProvider`, `InsecureBaseConfiguration`, `WorldReadableFiles`) enforced as build-breaking errors.
* **Result:** Passed with **0 security vulnerabilities or high-severity findings**.

---

## 8. Trade-offs & Future Improvements

### Intentionally Kept Simple
* **Session Persistence:** Authentication state uses an opaque token in private `SharedPreferences` rather than OAuth2 refresh tokens or hardware-backed keystore encryption.
* **Data Synchronization:** The mock data source replaces the local Room snapshot on refresh rather than implementing delta sync or cursor pagination.
* **Manual DI:** Constructor injection via `WalletApp` keeps build times fast and code transparent for a small scope.

### Production Improvements
* **Encrypted Storage & Biometrics:** Store OAuth2 access/refresh tokens encrypted via Android Keystore (`Jetpack DataStore` + Tink) and add `BiometricPrompt` re-authentication on app resume.
* **Network Security:** Connect `WalletRepositoryImpl` to a real HTTPS API with TLS certificate pinning (`network_security_config.xml`).
* **Pagination:** Introduce Jetpack Paging 3 (`PagingSource` in Room) if transaction histories scale beyond 30 days to thousands of entries.
* **SQLite Encryption:** Encrypt the local Room database at rest using SQLCipher for defense-in-depth on rooted devices.