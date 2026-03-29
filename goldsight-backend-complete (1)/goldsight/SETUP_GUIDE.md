# GoldSight AI — Complete Project Audit & IntelliJ Setup Guide

---

## ✅ What Is Complete

### Backend (Spring Boot — Java 21)
| Package | Files | Status |
|---|---|---|
| `model/` | User, GoldDeposit, YieldPrediction, AnomalyAlert | ✅ Complete |
| `repository/` | UserRepo, DepositRepo, PredictionRepo, AlertRepo | ✅ Complete |
| `service/` | AuthService, UserDetailsServiceImpl, GoldDepositService, YieldPredictionService, AnomalyDetectionService, MlInferenceService, SatelliteDataService, NotificationService | ✅ Complete |
| `controller/` | AuthController, GoldDepositController, YieldPredictionController, AnomalyDetectionController, DashboardController | ✅ Complete |
| `config/` | SecurityConfig, RedisConfig, AsyncConfig, WebSocketConfig | ✅ Complete |
| `security/` | JwtTokenService, JwtAuthenticationFilter | ✅ Complete |
| `exception/` | GlobalExceptionHandler, ResourceNotFoundException, EmailAlreadyExistsException, InvalidTokenException | ✅ Complete |
| `dto/request/` | LoginRequest, RegisterRequest, RefreshTokenRequest, PredictionRequest, AnomalyDetectionRequest, GoldDepositRequest, AcknowledgeAlertRequest | ✅ Complete |
| `dto/response/` | ApiResponse, AuthResponse, PredictionResponse, AnomalyAlertResponse, GoldDepositResponse | ✅ Complete |
| `resources/` | application.yml, V1__init_schema.sql | ✅ Complete |

### ML Engine (Java — Weka/Smile)
| File | Status |
|---|---|
| GoldYieldModelTrainer.java | ✅ Complete |
| TrainingDataGenerator.java | ✅ Complete |
| GoldSample.java | ✅ Complete |
| ModelArtifact.java | ✅ Complete |

### Frontend
| File | Status |
|---|---|
| goldsight-dashboard.html | ✅ Complete |
| goldsight-auth.html | ✅ Complete (wired to real API) |

---

## ⚠️ What Is NOT Complete (intentional stubs)

| Feature | Location | What to add in production |
|---|---|---|
| Email sending | `NotificationService.java` | Add `spring-boot-starter-mail` + configure SMTP |
| Real satellite data | `SatelliteDataService.java` | Replace simulation with Google Earth Engine API calls |
| OAuth2 (Google/Microsoft) | `SecurityConfig.java` | Add `spring-boot-starter-oauth2-client` + configure client IDs |
| File upload for CSV datasets | `GoldDepositController.java` | Add `MultipartFile` endpoint + MinIO upload |
| Password reset token storage | `AuthService.java` | Persist reset token to DB with expiry, validate on reset |
| ML model loading from disk | `MlInferenceService.java` | Deserialize the trained `.model` file from ml-engine |

---

## 🔧 Step-by-Step IntelliJ Setup

### Step 1 — Prerequisites

Install these before opening the project:

- **Java 21** (Temurin/Eclipse recommended)
  - Download: https://adoptium.net/temurin/releases/?version=21
  - macOS: `brew install --cask temurin@21`
  - Windows: Use the installer from adoptium.net

- **Docker Desktop** (for PostgreSQL + Redis)
  - Download: https://www.docker.com/products/docker-desktop

- **IntelliJ IDEA** — Community or Ultimate both work

---

### Step 2 — Enable Lombok and Annotation Processing

This is the most common cause of red errors on first open.

1. Open IntelliJ → **Settings** (Cmd+, / Ctrl+,)
2. Go to **Plugins** → search "Lombok" → Install if not present → Restart
3. Go to **Build, Execution, Deployment → Compiler → Annotation Processors**
4. Check ✅ **Enable annotation processing**
5. Click **Apply**

---

### Step 3 — Open the Project

1. **File → Open** → navigate to the `goldsight/backend/` folder
2. IntelliJ will detect the `pom.xml` — click **Open as Maven Project**
3. Wait for Maven to download all dependencies (~2 min first time)
4. If Maven import doesn't start automatically: right-click `pom.xml` → **Maven → Reload Project**

---

### Step 4 — Set the JDK

1. **File → Project Structure** (Cmd+; / Ctrl+Shift+Alt+S)
2. **Project → SDK** → select **Java 21** (add it if not listed)
3. **Project language level** → set to **21**
4. Click **Apply → OK**

---

### Step 5 — Start Infrastructure with Docker

Open a terminal in the `goldsight/` folder (where `docker-compose.yml` is):

```bash
docker compose up postgres redis -d
```

Verify they are running:
```bash
docker compose ps
# Should show: goldsight-postgres   Up   0.0.0.0:5432->5432/tcp
#              goldsight-redis       Up   0.0.0.0:6379->6379/tcp
```

The database schema (tables, indexes, seed data) is applied automatically
by Flyway when the Spring Boot app first starts.

---

### Step 6 — Configure Environment Variables in IntelliJ

The app uses environment variables for secrets. Set them in the run config:

1. In IntelliJ top toolbar → click **Add Configuration** (or edit existing)
2. Click **+** → **Spring Boot**
3. Set:
   - **Main class**: `com.goldsight.GoldSightApplication`
   - **JDK**: Java 21
4. Click **Modify options → Add VM options** and paste:
   ```
   -Dspring.profiles.active=default
   ```
5. Click **Modify options → Environment variables** and add:
   ```
   DB_USERNAME=goldsight_user
   DB_PASSWORD=goldsight_pass
   REDIS_HOST=localhost
   REDIS_PORT=6379
   JWT_SECRET=goldsight-local-dev-secret-key-minimum-32-chars
   ```
6. Click **Apply → OK**

---

### Step 7 — Run the Application

Click the ▶️ green Run button (or Shift+F10).

You should see in the console:
```
Started GoldSightApplication in 4.2 seconds
Tomcat started on port(s): 8080
```

Test it:
```bash
# Health check
curl http://localhost:8080/actuator/health
# Should return: {"status":"UP"}

# Register a test user
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Theophilus",
    "lastName": "Paintsil",
    "email": "theo@goldsight.ai",
    "organisation": "GoldSight AI",
    "password": "Secure@123",
    "role": "MINING_OPERATOR"
  }'

# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "theo@goldsight.ai", "password": "Secure@123"}'
```

---

### Step 8 — Open the Frontend

Open `goldsight-auth.html` directly in Chrome/Firefox.

The auth page calls `http://localhost:8080` — this works because CORS is
configured to allow `null` origin (file:// requests).

If you use VS Code Live Server (port 5173 or 5500), that is also whitelisted.

---

## 🐛 Common Errors and Fixes

### ❌ "Cannot resolve symbol 'Getter' / 'Builder' / 'Data'"
**Fix:** Lombok annotation processing is not enabled.
→ Settings → Build → Compiler → Annotation Processors → ✅ Enable

### ❌ "Could not autowire — no beans of type UserDetailsService"
**Fix:** Make sure `UserDetailsServiceImpl` is in the `com.goldsight.service` package
and has the `@Service` annotation. Spring Boot auto-scans from `com.goldsight`.

### ❌ "Connection refused to localhost:5432"
**Fix:** PostgreSQL is not running.
```bash
docker compose up postgres -d
```

### ❌ "Flyway: Table 'users' already exists"
**Fix:** The DB was partially created. Either:
```bash
# Option A: Wipe and restart
docker compose down -v && docker compose up postgres -d
# Option B: In application.yml, change:
spring.flyway.baseline-on-migrate: true
```

### ❌ "Connection refused to localhost:6379"
**Fix:** Redis is not running.
```bash
docker compose up redis -d
```

### ❌ "JWT token is expired / invalid"
**Fix:** The `JWT_SECRET` env variable must be at least 32 characters.
Check it in your run configuration environment variables.

### ❌ "Access to XMLHttpRequest blocked by CORS" in browser console
**Fix:** The frontend is running on an origin not in the whitelist.
Open `SecurityConfig.java` and add your origin to `allowedOriginPatterns`.

### ❌ Red squiggles on `@Setter`/`@Getter` in User.java
**Fix:** Change `@Data` to `@Getter @Setter` — User implements UserDetails
which defines methods like `isEnabled()` and `isAccountNonLocked()`.
The model already uses `@Getter @Setter` — confirm it is not `@Data`.

---

## 📂 Final Project Structure

```
goldsight/
├── backend/                          ← Open THIS folder in IntelliJ
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/goldsight/
│       ├── GoldSightApplication.java
│       ├── config/          (4 files)
│       ├── controller/      (5 files)
│       ├── dto/
│       │   ├── request/     (7 files)
│       │   └── response/    (5 files)
│       ├── exception/       (4 files)
│       ├── model/           (4 files)
│       ├── repository/      (4 files)
│       ├── security/        (2 files)
│       └── service/         (8 files)
│
├── ml-engine/                        ← Run separately to train model
│   └── src/main/java/com/goldsight/ml/
│
├── goldsight-dashboard.html          ← Open in browser
├── goldsight-auth.html               ← Open in browser
└── docker-compose.yml
```

---

## 🚀 API Reference Summary

| Method | Endpoint | Auth | Role |
|--------|----------|------|------|
| POST | `/api/v1/auth/register` | ❌ | — |
| POST | `/api/v1/auth/login` | ❌ | — |
| POST | `/api/v1/auth/refresh` | ❌ | — |
| POST | `/api/v1/auth/forgot-password` | ❌ | — |
| GET | `/api/v1/deposits` | ✅ | Any |
| POST | `/api/v1/deposits` | ✅ | ADMIN, MINING_OPERATOR |
| PUT | `/api/v1/deposits/{id}` | ✅ | ADMIN, MINING_OPERATOR (owner) |
| DELETE | `/api/v1/deposits/{id}` | ✅ | ADMIN, MINING_OPERATOR (owner) |
| POST | `/api/v1/predictions` | ✅ | ADMIN, MINING_OPERATOR, CONSULTANT |
| GET | `/api/v1/predictions/{id}/history` | ✅ | Any |
| POST | `/api/v1/anomalies/analyze` | ✅ | ADMIN, GOVERNMENT_AGENT, ENV_MONITOR |
| GET | `/api/v1/anomalies/active` | ✅ | Any |
| PATCH | `/api/v1/anomalies/{id}/acknowledge` | ✅ | ADMIN, GOVERNMENT_AGENT |
| GET | `/api/v1/dashboard/summary` | ✅ | Any |
| WS | `ws://localhost:8080/ws` | — | Subscribe: `/topic/alerts` |
