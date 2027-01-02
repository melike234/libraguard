# LibraGuard - Developer Documentation

LibraGuard is a **Library Management System** built for the Software Verification and Validation (*Yazılım Doğrulama ve Geçerleme*) course to demonstrate an end-to-end **fail-fast dual CI/CD pipeline (GitHub Actions + Jenkins)**, **3-role RBAC**, **19 Thymeleaf dark-mode web screens**, **107 automated tests**, **107 concrete Clean Prompt specs**, and a **4-agent AI test suite** powered by free LLM APIs (Google Gemini / Groq) or local Ollama.

Core stack: **Java 17**, **Spring Boot 3.4.3**, **Spring Security (BCrypt)**, **Spring Data JPA**, **H2 (dev/test)** & **PostgreSQL (`prod` profile)**, **Thymeleaf**, **Springdoc OpenAPI / Swagger**, **Spring Boot Actuator**, **JUnit 5 + Mockito + JaCoCo**, **Selenium 4.28.1 (Headless Chrome)**, **Python 3.12 (`requests`)**, and **Docker**.

---

## 1. Architecture

### Project Structure & Organization

```text
libraguard/
├── .github/
│   ├── workflows/ci.yml              # GitHub Actions 5-stage fail-fast pipeline
│   └── prompts/                      # 107 concrete Clean Prompt .prompt.md specs + README.md
├── ai-agent/                         # 4 Python AI test agents & requirements.txt
├── docs/
│   ├── ER_DIYAGRAMI.md               # 7-table Mermaid ER diagram
│   ├── GEREKSINIMLER.md              # Business rules & 3-role RBAC matrix
│   └── jenkins-ngrok.md              # Jenkins recovery & ngrok webhook setup guide
├── src/
│   ├── main/java/com/libraguard/
│   │   ├── config/                   # SecurityConfig, OpenApiConfig, DataInitializer
│   │   ├── controller/               # REST APIs + WebController + ExtendedWebController
│   │   ├── dto/                      # Java record request/response DTOs
│   │   ├── exception/                # GlobalExceptionHandler & typed exceptions
│   │   ├── model/                    # Book, Member, Loan, Reservation, Feedback, AuditLog, AppUser, Role
│   │   ├── repository/               # Spring Data JPA repositories (7 repositories)
│   │   └── service/                  # Business rules, LibraryPolicy, Reservation, Feedback, AdminAnalytics, AuditLog
│   ├── main/resources/
│   │   ├── static/css/style.css      # Dark-mode responsive UI stylesheet + collapsible sidebar
│   │   ├── templates/                # 19 Thymeleaf screens + fragments/layout.html
│   │   ├── application.properties    # Default H2 + Actuator + demo seed toggle
│   │   └── application-prod.properties # PostgreSQL production profile
│   └── test/java/com/libraguard/     # 22 test classes (unit, controller, integration, e2e, ai)
├── .env.example                      # Sample PostgreSQL & free LLM environment variables
├── DeveloperDocs.md                  # This authoritative engineering reference
├── docker-compose.yml                # One-command LibraGuard + PostgreSQL 16 stack
├── Dockerfile                        # Multi-stage Maven build -> Temurin 17 JRE runtime
├── Jenkinsfile                       # Declarative 6-stage fail-fast Jenkins pipeline
├── pom.xml                           # Maven dependencies, Surefire e2e filter, JaCoCo >=60%
└── README.md                         # Project & presentation overview
```

### Source Responsibility Mapping

| Path | Responsibility | Key Entry Points |
|---|---|---|
| **[`LibraGuardApplication.java`](src/main/java/com/libraguard/LibraGuardApplication.java#L7)** | Spring Boot entry point | **[`LibraGuardApplication`](src/main/java/com/libraguard/LibraGuardApplication.java#L7)** |
| **[`SecurityConfig.java`](src/main/java/com/libraguard/config/SecurityConfig.java#L26)** | Dual filter chain: JSON `401/403` for `/api/**`, form login + `403` page for web | **[`SecurityConfig`](src/main/java/com/libraguard/config/SecurityConfig.java#L26)** |
| **[`DataInitializer.java`](src/main/java/com/libraguard/config/DataInitializer.java#L24)** | Seeds 7 demo accounts, 75 books (with descriptions/quotes/favorites), realistic loans/fines, dated reservations & feedbacks | **[`DataInitializer`](src/main/java/com/libraguard/config/DataInitializer.java#L24)** |
| **[`OpenApiConfig.java`](src/main/java/com/libraguard/config/OpenApiConfig.java#L9)** | Configures Swagger UI metadata (`/swagger-ui.html`, `/v3/api-docs`) | **[`OpenApiConfig`](src/main/java/com/libraguard/config/OpenApiConfig.java#L9)** |
| **[`LibraryPolicy.java`](src/main/java/com/libraguard/service/LibraryPolicy.java#L6)** | Pure business constants & fine math (max 3 loans, 14 free days, 5 TL/day, 150 TL cap) | **[`LibraryPolicy`](src/main/java/com/libraguard/service/LibraryPolicy.java#L6)** |
| **[`BookService.java`](src/main/java/com/libraguard/service/BookService.java#L18)** | ISBN 10/13 normalization & uniqueness, copy limits, delete guard for borrowed books | **[`BookService`](src/main/java/com/libraguard/service/BookService.java#L18)** |
| **[`MemberService.java`](src/main/java/com/libraguard/service/MemberService.java#L17)** | Locale-safe email normalization, uniqueness, active/passive toggling | **[`MemberService`](src/main/java/com/libraguard/service/MemberService.java#L17)** |
| **[`LoanService.java`](src/main/java/com/libraguard/service/LoanService.java#L22)** | Borrow/return rules, duplicate active borrow guard, stock sync, overdue check, fine calculation | **[`LoanService`](src/main/java/com/libraguard/service/LoanService.java#L22)** |
| **[`ReservationService.java`](src/main/java/com/libraguard/service/ReservationService.java#L20)** | Book waiting-list reservations for depleted titles, duplicate/active-loan guards, cancellation | **[`ReservationService`](src/main/java/com/libraguard/service/ReservationService.java#L20)** |
| **[`FeedbackService.java`](src/main/java/com/libraguard/service/FeedbackService.java#L18)** | Member complaints & suggestions, admin response/status workflow, topic & resolution-rate analytics | **[`FeedbackService`](src/main/java/com/libraguard/service/FeedbackService.java#L18)** |
| **[`AdminAnalyticsService.java`](src/main/java/com/libraguard/service/AdminAnalyticsService.java#L16)** | Stock restock alerts for depleted/high-demand books, category & top-demanded book chart datasets | **[`AdminAnalyticsService`](src/main/java/com/libraguard/service/AdminAnalyticsService.java#L16)** |
| **[`AuthService.java`](src/main/java/com/libraguard/service/AuthService.java#L20)** | User registration (`MEMBER`), BCrypt password change, admin role promotion | **[`AuthService`](src/main/java/com/libraguard/service/AuthService.java#L20)** |
| **[`GlobalExceptionHandler.java`](src/main/java/com/libraguard/exception/GlobalExceptionHandler.java#L19)** | Maps validation, business, not-found, conflict/integrity, and auth errors to `ApiError` | **[`GlobalExceptionHandler`](src/main/java/com/libraguard/exception/GlobalExceptionHandler.java#L19)** |
| **[`WebController.java`](src/main/java/com/libraguard/controller/WebController.java#L33)** | Core Thymeleaf views (`/login`, `/dashboard`, `/books`, `/members`, `/loans`) | **[`WebController`](src/main/java/com/libraguard/controller/WebController.java#L33)** |
| **[`ExtendedWebController.java`](src/main/java/com/libraguard/controller/ExtendedWebController.java#L32)** | Extended 10 views (`/register`, details/forms, overdue, `/my-loans`, `/profile`, `/admin/*`, `/access-denied`) | **[`ExtendedWebController`](src/main/java/com/libraguard/controller/ExtendedWebController.java#L32)** |

### Major Architecture or Data Flow

```mermaid
flowchart LR
    Commit["Git Commit / Push"] --> Unit["1. Unit Tests + JaCoCo >=60%"]
    Unit --> Int["2. Integration Tests (MockMvc + H2)"]
    Int --> E2E["3. Selenium E2E (Headless Chrome)"]
    E2E --> AI["4. AI Agent Suite (Gap + Functional + Security + Perf)"]
    AI --> Deploy["5. Deploy (Docker / Health Smoke Test)"]
```

### Architectural Decisions

#### Dual `SecurityFilterChain` (`@Order(1)` API + `@Order(2)` Web)
- **Context / Rationale**: REST clients, Swagger, and AI agents require JSON `401/403` responses with HTTP Basic/session support and CSRF disabled on `/api/**`, while browser users need Thymeleaf form login, CSRF protection, and `/access-denied` redirects.
- **Decision**: Split into two ordered `SecurityFilterChain` beans in **[`SecurityConfig`](src/main/java/com/libraguard/config/SecurityConfig.java#L26)** backed by **[`DbUserDetailsService`](src/main/java/com/libraguard/service/DbUserDetailsService.java#L12)** and `BCryptPasswordEncoder`.

#### Separate AI-Generated Test Package & Free LLM Fallback
- **Context / Rationale**: Course rubric requires AI-generated gap tests in a dedicated folder and zero-cost LLM support (Gemini / Groq / Ollama) without breaking CI when no secret key is configured.
- **Decision**: **[`ai_gap_test_agent.py`](ai-agent/ai_gap_test_agent.py#L1)** writes to **[`AiGeneratedGapTest.java`](src/test/java/com/libraguard/ai/AiGeneratedGapTest.java#L15)** and falls back cleanly from `GEMINI_API_KEY` → `GROQ_API_KEY` → `OLLAMA_URL` → deterministic analysis.

---

## 2. Quick Start

### Prerequisites
- **Java JDK 17** (`JAVA_HOME` pointing to JDK 17)
- **Apache Maven 3.9.9+** (on Windows with corporate/antivirus SSL inspection, `MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=Windows-ROOT`)
- **Google Chrome** (for Selenium Headless Chrome E2E tests)
- **Python 3.12+** with `pip install -r ai-agent/requirements.txt`
- **Optional:** Docker Desktop, Jenkins (runs on port `8080` locally), `GEMINI_API_KEY` or `GROQ_API_KEY`

### Standard Run Path
Because local Jenkins uses port `8080`, run LibraGuard locally on **`8081`**:

```powershell
# 1. Start the application on port 8081 (IntelliJ IDEA Terminal or PowerShell)
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"

# 2. Open in browser:
#    Web UI (15 screens): http://localhost:8081
#    Swagger UI:          http://localhost:8081/swagger-ui.html
#    Health Check:        http://localhost:8081/actuator/health
```

### Manual Build & Run
```powershell
# Package runnable JAR
mvn -B -DskipTests package

# Build & run with Docker
docker build -t libraguard:latest .
docker run -p 8081:8080 libraguard:latest

# Run all 4 AI agents against a running instance
$env:APP_BASE_URL = "http://localhost:8081"
python ai-agent/ai_gap_test_agent.py
python ai-agent/ai_test_agent.py
python ai-agent/ai_security_agent.py
python ai-agent/ai_performance_agent.py
```

---

## 3. Data and Persistence

### Storage Location

| Store | Backing Medium | Key / Path | Purpose & Lifetime |
|---|---|---|---|
| Dev / Test DB | H2 In-Memory | `jdbc:h2:mem:libraguard` | Resets on restart; seeded via **[`DataInitializer`](src/main/java/com/libraguard/config/DataInitializer.java#L19)** when `libraguard.seed.enabled=true` (`false` in tests) |
| Production DB | PostgreSQL | `application-prod.properties` (`DB_URL`) | Persistent store via `--spring.profiles.active=prod` |
| AI Reports | Local Markdown | `ai-agent/reports/*.md` (gitignored) | Generated per CI/local run; archived as CI artifacts |

### Schema or Data Model
- **`users` ([`AppUser`](src/main/java/com/libraguard/model/AppUser.java#L16))**: `id`, `username` (unique), `full_name`, `email` (unique), `password_hash` (BCrypt, never serialized), `role` (`ADMIN` / `LIBRARIAN` / `MEMBER`), `created_at`.
- **`books` ([`Book`](src/main/java/com/libraguard/model/Book.java#L12))**: `id`, `title`, `author`, `isbn` (unique, 10 or 13 digits), `category`, `total_copies`, `available_copies`, `description`, `quote`.
- **`members` ([`Member`](src/main/java/com/libraguard/model/Member.java#L14))**: `id`, `full_name`, `email` (unique, case-insensitive), `active`, `created_at`.
- **`loans` ([`Loan`](src/main/java/com/libraguard/model/Loan.java#L19))**: `id`, `book_id` (FK), `member_id` (FK), `borrow_date`, `due_date` (`+14d`), `return_date`, `status` (`ACTIVE` / `RETURNED`), `fine_amount` (TL).
- **`reservations` ([`Reservation`](src/main/java/com/libraguard/model/Reservation.java#L19))**: `id`, `book_id` (FK), `member_id` (FK), `status` (`WAITING` / `FULFILLED` / `CANCELLED`), `created_at`.
- **`feedbacks` ([`Feedback`](src/main/java/com/libraguard/model/Feedback.java#L16))**: `id`, `type` (`COMPLAINT` / `SUGGESTION`), `status` (`OPEN` / `IN_PROGRESS` / `RESOLVED`), `category`, `subject`, `message`, `user_name`, `user_email`, `admin_reply`, `created_at`, `updated_at`.

---

## 4. API and Integration Surface

### Endpoints, Commands, or Public Interfaces

| Route | Method(s) | Allowed Roles | Notes (Status Codes) |
|---|---|---|---|
| `/api/auth/register`, `/api/auth/login` | `POST` | Public | `201`/`200`; `400` validation, `401` bad creds, `409` duplicate |
| `/api/auth/me` | `GET` | Any authenticated | `200` (`UserResponse`, no password hash); `401` unauthenticated |
| `/api/admin/users`, `/api/admin/users/{id}/role` | `GET`, `PUT` | `ADMIN` | `401` unauthenticated, `403` for `LIBRARIAN`/`MEMBER`, `404` missing user |
| `/api/books`, `/api/books/{id}` | `GET` | `ADMIN`, `LIBRARIAN`, `MEMBER` | Optional `?query=` and `?category=`; `404` missing |
| `/api/books`, `/api/books/{id}` | `POST`, `PUT`, `DELETE` | `ADMIN`, `LIBRARIAN` | `400` bad ISBN/copies/borrowed delete, `403` for `MEMBER`, `409` duplicate ISBN |
| `/api/members`, `/api/members/{id}`, `/api/members/{id}/status` | `GET`, `POST`, `PUT`, `PATCH`, `DELETE` | `ADMIN`, `LIBRARIAN` | `400` invalid email, `403` for `MEMBER`, `404` missing, `409` duplicate email |
| `/api/loans`, `/api/loans/borrow`, `/api/loans/{id}/return` | `GET`, `POST` | `ADMIN`, `LIBRARIAN` | `400` stock 0 / passive / overdue / >3 active / already returned, `404` missing |
| `/actuator/health`, `/v3/api-docs`, `/swagger-ui.html` | `GET` | Public | Health smoke test & OpenAPI spec consumed by AI agent |

---

## 5. User Interface and Usage Guide

### Design
- Clean slate/indigo responsive card & table theme in **[`style.css`](src/main/resources/static/css/style.css)** with shared role-aware navbar in **[`layout.html`](src/main/resources/templates/fragments/layout.html)**.
- Demo logins (password `libraguard`): `admin` (`ADMIN`), `librarian` (`LIBRARIAN`), `member` (`MEMBER`).

### 15 Web Screens
- **Public:** `/login`, `/register`
- **All Authenticated Roles:** `/dashboard`, `/books`, `/books/{id}`, `/profile`, `/access-denied` (`403`)
- **`MEMBER`:** `/my-loans`
- **`ADMIN` & `LIBRARIAN`:** `/books/new`, `/books/{id}/edit`, `/members`, `/members/{id}`, `/loans`, `/loans/overdue`
- **`ADMIN` Only:** `/admin/users`, `/admin/reports`

---

## 6. Implemented Features

### 1. Three-Role RBAC & Security
- **Files**: **[`SecurityConfig.java`](src/main/java/com/libraguard/config/SecurityConfig.java#L26)**, **[`AuthController.java`](src/main/java/com/libraguard/controller/AuthController.java#L24)**, **[`AdminUserController.java`](src/main/java/com/libraguard/controller/AdminUserController.java#L16)**
- **Behavior**: BCrypt password hashing, `401` JSON on unauthenticated API calls, `403` JSON on API role escalation, `/access-denied` page on unauthorized web routes, zero password/hash exposure.

### 2. Library Business Rules
- **Files**: **[`LibraryPolicy.java`](src/main/java/com/libraguard/service/LibraryPolicy.java#L6)**, **[`BookService.java`](src/main/java/com/libraguard/service/BookService.java#L18)**, **[`LoanService.java`](src/main/java/com/libraguard/service/LoanService.java#L22)**
- **Limits & Guards**: Max 3 active loans/member; 14 free days then 5 TL/day capped at 150 TL; blocks zero-stock, inactive members, members with overdue loans, double returns, and deleting books with borrowed copies; enforces 10/13-digit unique ISBNs.

### 3. 4-Agent AI Test Suite
- **Files**: **[`ai_gap_test_agent.py`](ai-agent/ai_gap_test_agent.py)**, **[`ai_test_agent.py`](ai-agent/ai_test_agent.py)**, **[`ai_security_agent.py`](ai-agent/ai_security_agent.py)**, **[`ai_performance_agent.py`](ai-agent/ai_performance_agent.py)**
- **Behavior**: Reads `jacoco.xml` to generate **[`AiGeneratedGapTest.java`](src/test/java/com/libraguard/ai/AiGeneratedGapTest.java#L15)**, discovers `/v3/api-docs` endpoints, runs 12 functional boundary checks, 15 security checks (401/403/SQLi/XSS/headers/leakage), and parallel load + duplicate-ISBN race checks; uses `GEMINI_API_KEY` (configured in both GitHub Secrets and Jenkins Global Env Vars) with `gemini-2.5-flash` → `gemini-3.6-flash` → `gemini-2.0-flash` fallback.

### 4. Dual Fail-Fast CI/CD & Clean Prompts
- **Files**: **[`ci.yml`](.github/workflows/ci.yml)**, **[`Jenkinsfile`](Jenkinsfile)**, **[`prompts/README.md`](.github/prompts/README.md)**
- **Behavior**: Any failed gate halts downstream stages and deploy; 73 `.prompt.md` files map 1:1 to every `@Test` method.

---

## 7. Tests (Automated & Regression)

### Test Command
- **Unit + Integration + Web + AI-Generated + JaCoCo Gate (`>=60%` line coverage):**
  ```powershell
  mvn -B test jacoco:check
  ```
  - **Verified Result:** `66/66 PASS` (`0` failures, `0` errors), JaCoCo `All coverage checks have been met.` (`38s`).
- **Selenium E2E (Headless Chrome + failure screenshot capture to `target/e2e-screenshots/`):**
  ```powershell
  mvn -B test -Dgroups=e2e "-Dsurefire.excludedGroups=skip-none"
  ```
  - **Verified Result:** `7/7 PASS` (`34s`).
- **Live 4-Agent Suite (verified both locally and inside Jenkins Build `#3` — `2m 52s`, `Finished: SUCCESS`):**
  - Gap Agent: 13 classes analyzed -> `AiGeneratedGapTest.java` (`exit 0`)
  - Functional AI Agent: `12/12 PASS` (`exit 0`)
  - Security Agent: `15/15 PASS` (`exit 0`)
  - Performance Agent: `race_ok=True` (`exit 0`)

### Automated Test Suites & Regression Coverage

| Test Suite | Tests | Coverage & Regression Guards |
|---|---:|---|
| **[`LibraGuardApplicationTests.java`](src/test/java/com/libraguard/LibraGuardApplicationTests.java)** | 1 | Spring Boot context startup |
| **[`BookServiceTest.java`](src/test/java/com/libraguard/unit/BookServiceTest.java)** | 9 | ISBN 10/13 normalization, uniqueness, copy bounds, borrowed delete block |
| **[`MemberServiceTest.java`](src/test/java/com/libraguard/unit/MemberServiceTest.java)** | 8 | Email normalization, duplicate rejection, status toggle, CRUD |
| **[`LibraryPolicyTest.java`](src/test/java/com/libraguard/unit/LibraryPolicyTest.java)** | 5 | 14-day due date, 0 TL on-time, 5 TL/day, 150 TL cap, overdue boundary |
| **[`LoanServiceTest.java`](src/test/java/com/libraguard/unit/LoanServiceTest.java)** | 8 | Stock 0, inactive/overdue/max-3 blocks, late fine, double return block |
| **[`AuthServiceTest.java`](src/test/java/com/libraguard/unit/AuthServiceTest.java)** | 6 | Registration (`MEMBER` + BCrypt), duplicate username/email, role & password change |
| **[`AiGeneratedGapTest.java`](src/test/java/com/libraguard/ai/AiGeneratedGapTest.java)** | 2 | AI-generated JaCoCo gap boundary tests (`com.libraguard.ai`) |
| **[`AuthAndRbacControllerTest.java`](src/test/java/com/libraguard/controller/AuthAndRbacControllerTest.java)** | 6 | Real HTTP Basic `401`, `403`, `200`, `201`, `409` across all 3 roles + no password leak |
| **[`BookControllerTest.java`](src/test/java/com/libraguard/controller/BookControllerTest.java)** | 3 | `/api/books` CRUD, search/filter, `400/404/409`, `/v3/api-docs` |
| **[`MemberControllerTest.java`](src/test/java/com/libraguard/controller/MemberControllerTest.java)** | 2 | `/api/members` CRUD, PATCH status, `400/404/409` |
| **[`LoanControllerTest.java`](src/test/java/com/libraguard/controller/LoanControllerTest.java)** | 2 | `/api/loans` borrow/return stock & fine, `400/404` |
| **[`WebControllerTest.java`](src/test/java/com/libraguard/controller/WebControllerTest.java)** | 4 | Login redirect, invalid login error, core pages, `MEMBER` `403` |
| **[`ExtendedWebControllerTest.java`](src/test/java/com/libraguard/controller/ExtendedWebControllerTest.java)** | 7 | Registration, details/forms, overdue, my-loans, profile, admin users/reports, `LIBRARIAN` `403` |
| **[`LibraryFlowIntegrationTest.java`](src/test/java/com/libraguard/integration/LibraryFlowIntegrationTest.java)** | 3 | Cross-module 3-loan cap, overdue block + 150 TL fine cap, `/actuator/health` `UP` |
| **[`LibraGuardE2ETest.java`](src/test/java/com/libraguard/e2e/LibraGuardE2ETest.java)** | 7 | Headless Chrome: login, register, logout, 3-role 403 checks, add book/member/borrow/return |

---

## 8. Verification Checklist (Manual)

1. Open `http://localhost:8081` → log in as `admin` / `libraguard` → verify all navbar tabs including `Kullanıcılar` and `Raporlar` load without error.
2. Log out → log in as `member` / `libraguard` → verify `/books` and `/my-loans` load, while `/members` and `/admin/users` show the `403` page.
3. Open `http://localhost:8081/swagger-ui.html` → verify all 5 API tag groups (`Auth`, `Admin Users`, `Books`, `Members`, `Loans`) appear.
4. Open Jenkins `http://localhost:8080/job/LibraGuard/` → check **Stages** (6 green stages), **Test Sonuçları**, and Build `#3` artifacts (`jacoco/index.html` + 4 AI reports).

---

## 9. Troubleshooting

| Symptom | Fix |
|---|---|
| `Port 8080 was already in use` | Local Jenkins service owns `8080`. Run LibraGuard with `--server.port=8081`. |
| Jenkins Turkish UI shows **`Yapılandırma Hataları`** on a green build | Known Jenkins Turkish translation quirk for **Build Artifacts** (`/artifact/`). Click it to view JaCoCo and AI reports — not an error. |
| IntelliJ shows `Untrusted Server's Certificate` for `ingest.us.sentry.io` | IntelliJ's own telemetry hitting network SSL proxy; click **Reject** (unrelated to LibraGuard). |
| `mvn` fails with SSL handshake on corporate/school Wi-Fi | Ensure `MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=Windows-ROOT` is set (already configured in `Jenkinsfile`). |

---

## 10. Important Bug Fixes

### Jenkins Windows Pipeline

#### Bug: Stage 6 Health Smoke Test Hung Forever, Then Failed on PowerShell 5.1
- **Symptom**: Build `#1` hung indefinitely in Stage 6; Build `#2` finished in 2m with `exit code 1` despite Spring Boot returning HTTP 200 on `/actuator/health`.
- **Root Cause**: (1) `Start-Process` without `-RedirectStandardOutput` held Jenkins's non-interactive stdout pipe open. (2) Spring Boot Actuator responds with `application/vnd.spring-boot.actuator.v3+json`, which Windows PowerShell 5.1's `Invoke-WebRequest` returns as `byte[]` instead of `string`, causing `-match '"UP"'` to always fail.
- **Fix**: Added `-RedirectStandardOutput`/`-RedirectStandardError`, `timeout(10 MINUTES)`, separate port `8090`, and switched check to `Invoke-RestMethod` (`$resp.status -eq "UP"`) in **[`Jenkinsfile`](Jenkinsfile#L157)**.
- **Regression Coverage**: Verified by Jenkins Build `#3` completing all 6 stages in `2m 52s` (`Finished: SUCCESS`).

### Concurrency & Test Filtering

#### Bug: Concurrent Duplicate ISBN Returned HTTP 500 Instead of 409
- **Symptom**: Parallel `POST /api/books` requests with the same ISBN could pass `existsByIsbn()` simultaneously and trigger an unhandled `DataIntegrityViolationException`.
- **Root Cause**: Unique DB constraint exception was not mapped in `GlobalExceptionHandler`.
- **Fix**: Added `@ExceptionHandler(DataIntegrityViolationException.class)` returning `409 Conflict` in **[`GlobalExceptionHandler`](src/main/java/com/libraguard/exception/GlobalExceptionHandler.java#L44)**.
- **Regression Coverage**: Verified live by **[`ai_performance_agent.py`](ai-agent/ai_performance_agent.py#L51)** (`5` concurrent duplicate POSTs → `1× 201`, `0× 500`, `race_ok=True`).

#### Bug: Surefire Ignored `-DexcludedGroups=none` for Selenium E2E
- **Symptom**: Running E2E tests reported `Tests run: 0`.
- **Root Cause**: Hardcoded `<excludedGroups>e2e</excludedGroups>` in `pom.xml` was not overridden by CLI `-DexcludedGroups`.
- **Fix**: Parameterized `<surefire.excludedGroups>e2e</surefire.excludedGroups>` in **[`pom.xml`](pom.xml#L23)** and invoked `-Dgroups=e2e -Dsurefire.excludedGroups=skip-none`.
- **Regression Coverage**: Verified `7/7 PASS` locally and in Jenkins Stage 4.

---

## 11. Open Problems

### Local `ngrok.exe` Blocked by Windows Security / Antivirus
- **Symptom**: Running `ngrok.exe` locally fails with `Erişim engellendi` (Access Denied) after download/update.
- **Root Cause**: Windows Security / local AV policy blocks tunneling executables in user folders.
- **Attempted So Far**: Installed via `winget` (`3.3.1` → self-updated `3.39.17`) and direct official ZIP into `%LOCALAPPDATA%\Programs\ngrok`; both were blocked on execution by host security.
- **Status / Next Directions**: Deferred to user decision — either manually allow `ngrok.exe` in Windows Security Protection History and register the webhook per **[`jenkins-ngrok.md`](docs/jenkins-ngrok.md)**, or enable Jenkins **`Poll SCM`** (`H/2 * * * *`) to auto-trigger on GitHub pushes without `ngrok`.

---

## 12. References & Archived Media (`DevDocs_Media/`)

| Reference | Original Source | Archived Local Media | Context / What Was Used |
|---|---|---|---|
| LibraGuard GitHub Repository | https://github.com/melike234/libraguard | None (code repository) | Primary project remote, Actions CI, and `GEMINI_API_KEY` secret |
| Clean Prompt Reference (`JacocoRestTest-main`) | Local course reference (`JacocoRestTest-main/.github/prompts/`) | None (text template) | `.github/prompts/<TestClass>/<method>.prompt.md` structure and README table format |
| Google AI Studio (Gemini API) | https://aistudio.google.com/apikey | None (external portal) | Free-tier `GEMINI_API_KEY` for AI test agents |
| Springdoc OpenAPI | https://springdoc.org | None (official docs) | Spring Boot 3.4.3 compatible `springdoc-openapi-starter-webmvc-ui:2.8.5` |
