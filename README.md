# 🔒 Minion Locker API

Minion is a secure, event-driven backend for **smart lock / IoT locker devices**, built with Kotlin and Ktor. It lets authenticated users pair with physical lock devices (e.g. ESP32) and control them in real time over MQTT — locking, unlocking, issuing one-time PINs, and tracking every lock event.

The server exposes a RESTful API for user management, authentication, and device pairing, and runs a background MQTT pipeline that reacts to device telemetry, OTP requests, and pairing confirmations.

## 🚀 Features

| Feature | Description |
| :--- | :--- |
| **Authentication** | Sign up / login issuing JWT bearer tokens; passwords hashed with bcrypt. |
| **Token Revocation** | Logout blacklists the token's `jti` so revoked tokens are rejected on every request. |
| **Role-Based Access** | Admin-only routes for user management, device pairing, and OTP issuance. |
| **Device Pairing** | Two-phase, asynchronous pairing: the server records intent and publishes a request over MQTT; the device confirms back and the pairing is finalized. |
| **Lock Commands** | Send `LOCK` / `UNLOCK` commands to paired devices, signed with HMAC-SHA256 + nonce to prevent replay/forgery. |
| **OTP / Guest PIN** | Issue one-time passwords; devices verify guest PINs over MQTT and receive `UNLOCK` / `DENY` responses. |
| **Event Logging** | All lock and pairing events are persisted from the real-time MQTT stream, and readable over the API scoped to the caller's devices. |
| **MQTT Abuse Protection** | Rolling rate-limit drops messages from abusive publishers. |
| **Validation** | Declarative `Validatable` rules map input errors to HTTP 422. |
| **Pagination** | Paginated user and event-log retrieval with configurable page/limit. |
| **API Docs** | OpenAPI spec + Swagger UI served by the app. |

## 🛠️ Tech Stack

*   **Language:** Kotlin (JVM 17)
*   **Framework:** Ktor (Netty engine)
*   **Database:** Exposed ORM — MySQL (HikariCP pooling) or SQLite
*   **Messaging:** MQTT (real-time device communication)
*   **Dependency Injection:** Koin
*   **Security:** JWT (java-jwt), bcrypt (jBCrypt), HMAC-SHA256 command signing
*   **Serialization:** Kotlinx Serialization (JSON)
*   **Caching:** Caffeine

## 📂 Project Structure

The project follows a Clean, layered architecture (Domain, Data, Presentation).

```
.
├── src/main/kotlin/
│   ├── Application.kt          # Entry point; wires all Ktor plugins in order
│   ├── constant/               # Global constants (routes, messages, MQTT topics)
│   ├── data/                   # Data layer
│   │   ├── datasource/         # DB + MQTT data sources
│   │   ├── dto/                # Request/response DTOs (with validation rules)
│   │   ├── mapper/             # DB/domain/response mappers
│   │   ├── repository/         # Repository implementations
│   │   └── table/              # Exposed table & column definitions
│   ├── domain/                 # Business logic layer
│   │   ├── model/              # Core entities (User, DevicePairing, LockAction, …)
│   │   ├── repository/         # Repository interfaces
│   │   └── usecase/            # Single-responsibility business logic
│   ├── di/module/              # Koin modules (Database, Mqtt, Repository, Security, UseCase)
│   ├── exception/              # AppException / ValidationException
│   ├── plugin/                 # Ktor plugin config (Koin, DB, Security, Mqtt, Routing, …)
│   ├── presentation/routes/    # API routes (Auth, User, Device, LockCommand, LockLog)
│   ├── security/               # JWT, command signing, MQTT traffic control, hashing
│   └── utils/                  # ApiResponse, pagination, validation framework
├── src/main/resources/         # application.yaml, logback.xml, openapi.json
└── src/test/kotlin/            # Unit & integration tests
```

## ⚙️ Getting Started

### Prerequisites

*   Java Development Kit (JDK 17+)
*   Gradle
*   An MQTT broker (e.g. Mosquitto) reachable by the server
*   MySQL (optional — SQLite works out of the box)

### Configuration

Configuration lives in `src/main/resources/application.yaml` and can be overridden with environment variables.

**Database**

| Variable | Description | Default |
| :--- | :--- | :--- |
| `DB_DRIVER` | Database driver (`mysql` or `sqlite`). | `mysql` |
| `DB_HOST` | Database host address. | `localhost` |
| `DB_PORT` | Database port. | `3306` |
| `DB_NAME` | Database name. | `db_locker` |
| `DB_USER` | Database username. | `root` |
| `DB_PASSWORD` | Database password. | (empty) |
| `DB_POOL_SIZE` | HikariCP pool size (MySQL only). | `10` |
| `SQLITE_PATH` | Path to the SQLite database file. | `./data/app.db` |

**Authentication (JWT)**

| Variable | Description | Default |
| :--- | :--- | :--- |
| `JWT_SECRET` | Signing secret — **override in production**. | `change-this-to-a-long-random-string` |

Token issuer/audience/realm and a 24-hour expiry are set in `application.yaml`.

**MQTT**

| Variable | Description | Default |
| :--- | :--- | :--- |
| `MQTT_BROKER_URL` | MQTT broker URL. | `tcp://localhost:1883` |
| `MQTT_CLIENT_ID` | Client ID for the server's MQTT connection. | `ktor-server-01` |
| `MQTT_USERNAME` | MQTT username. | `backend_service` |
| `MQTT_PASSWORD` | MQTT password. | (empty) |

> ⚠️ **Security note:** The defaults above are for local development only. Supply a real `MQTT_PASSWORD` and `JWT_SECRET` via environment variables before deploying — no production secrets are committed to the repo.

## 🏃 Building & Running

| Task              | Description                                |
|:------------------|:-------------------------------------------|
| `./gradlew clean` | Clean the project.                         |
| `./gradlew test`  | Run all unit and integration tests.        |
| `./gradlew build` | Compile and package the project artifacts. |
| `./gradlew run`   | Run the server application.                |

On a successful start you'll see:

```
INFO  Application - Application started in 0.303 seconds.
INFO  Application - Responding at http://0.0.0.0:8080
```

**Utility endpoints:** `GET /` (welcome), `GET /health`, and Swagger UI at `/swagger` (`GET /openapi.json`).

## 🌐 REST API Reference

All API endpoints are prefixed with `/api/v1`. Endpoints marked 🔒 require a `Bearer` JWT; those marked 👑 additionally require the **ADMIN** role.

### Authentication — `/auth`

| Method | Endpoint | Auth | Description | Request Body |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/auth/signup` | — | Register a new user; returns a token. (201) | `SignUpRequest` |
| `POST` | `/auth/login` | — | Authenticate; returns a token. | `LoginRequest` |
| `POST` | `/auth/logout` | 🔒 | Revoke the current token. | None |

### Users — `/users`

| Method | Endpoint | Auth | Description | Request Body |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/users` | 🔒👑 | List all users. | None |
| `GET` | `/users/paged?page={p}&limit={l}` | 🔒👑 | Paginated user list. | None |
| `GET` | `/users/{id}` | 🔒👑 | Get a user by ID. | None |
| `PUT` | `/users/{id}` | 🔒👑 | Update a user. | `UpdateUserRequest` |
| `DELETE` | `/users/{id}` | 🔒👑 | Delete a user. | None |
| `POST` | `/users/otp` | 🔒👑 | Issue a one-time PIN for a paired device. | `OtpRequest` |

### Devices — `/devices`

| Method | Endpoint | Auth | Description | Request Body |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/devices` | 🔒 | List devices paired to the current user. | None |
| `POST` | `/devices/pair/initiate` | 🔒👑 | Initiate pairing (async, returns 202 Accepted). | `InitiateDevicePairingRequest` |
| `POST` | `/devices/pin` | 🔒👑 | Change a paired device's keypad PIN (publishes a signed `update_pin`). | `UpdatePinRequest` |
| `GET` | `/devices/{deviceId}/logs?page={p}&limit={l}` | 🔒 | Paginated event log for one paired device. | None |

### Locks — `/locks`

| Method | Endpoint | Auth | Description | Request Body |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/locks/command` | 🔒 | Send a `LOCK`/`UNLOCK` command to a paired device. | `DeviceCommandRequest` |

### Event Logs — `/logs`

| Method | Endpoint | Auth | Description | Request Body |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/logs?deviceId={id}&page={p}&limit={l}` | 🔒 | Paginated event log across the caller's devices; `deviceId` narrows it to one. | None |

Both log endpoints return the same payload and are **owner-scoped**, not admin-gated: any authenticated caller reads only devices paired to them (resolved as `referredById ?: userId`, so a referred account reads its parent's devices). Requesting a device you don't own returns `404`, the same as for an unknown device — so the response never confirms whether a device exists.

Entries are ordered newest first and clamped to each device's pairing date, so a device that changes hands never exposes the previous owner's history. `limit` is capped at 100.

```jsonc
// GET /api/v1/logs?deviceId=lock-001&page=1&limit=5
{
  "success": true,
  "message": "Success",
  "data": {
    "data": [
      {
        "id": 42,
        "deviceId": "lock-001",
        "event": "unlock",          // otp_verify, unlock, guest_pin_rejected, …
        "eventSource": "app",       // keypad, app, server, esp32
        "success": "true",
        "detail": "unlocked via app",
        "timestamp": "2026-07-28T04:12:33Z"
      }
    ],
    "page": 1, "limit": 5, "total": 37
  }
}
```

> ℹ️ `timestamp` is an **ISO-8601 UTC instant** (always suffixed `Z`), unlike `createdAt`/`pairedAt` elsewhere in the API, which are epoch milliseconds.

### Request Bodies

```jsonc
// SignUpRequest
{ "name": "Jane", "email": "jane@example.com", "password": "min8chars", "referralCode": "optional" }

// LoginRequest
{ "email": "jane@example.com", "password": "min8chars" }

// UpdateUserRequest
{ "name": "Jane", "email": "jane@example.com", "password": "min8chars", "referralCode": "optional" }

// InitiateDevicePairingRequest  (pin: digits only, 6–8 chars, deviceId: ≤64 chars)
{ "deviceId": "lock-001", "deviceName": "Front Door", "pin": "123456" }

// UpdatePinRequest  (pin: digits only, 6–8 chars)
{ "deviceId": "lock-001", "pin": "739155" }

// DeviceCommandRequest  (action: LOCK or UNLOCK)
{ "deviceId": "lock-001", "action": "UNLOCK" }

// OtpRequest
{ "deviceId": "lock-001" }
```

## 📡 MQTT Topics

Devices communicate over MQTT under the base topic `home/lock`. The server subscribes to device telemetry and publishes commands.

| Direction | Topic | Purpose |
| :--- | :--- | :--- |
| Device → Server | `home/lock/+/log` | Lock event logs |
| Device → Server | `home/lock/+/state` | Lock state updates |
| Device → Server | `home/lock/+/status` | Device status updates |
| Device → Server | `home/lock/+/guest_pin` | Guest PIN / OTP verification requests |
| Device → Server | `home/lock/+/pairing-complete` | Pairing confirmation |
| Server → Device | `home/lock/{deviceId}/paired` | Pairing payload (cmd key + PIN) |
| Server → Device | `home/lock/{deviceId}/cmd` | Signed lock commands |

### How pairing works

1. An admin calls `POST /devices/pair/initiate`. The server generates a command key, publishes a `paired` message to the device, and stores a **PENDING** request with a 10-minute window (→ `202 Accepted`).
2. The device confirms on `home/lock/{deviceId}/pairing-complete`.
3. The background pipeline finalizes the pairing (idempotently), storing the `DevicePairing` record. Late/expired confirmations are logged and rejected.

### How commands are secured

Each outgoing command is signed with **HMAC-SHA256** using the device's per-pairing command key, so only the server holding that key can produce valid commands, and the nonce guards against replay:

*   Lock/unlock and OTP replies sign `action|nonce`.
*   `update_pin` (change a device's keypad PIN without re-pairing) signs `update_pin|<newPin>|<nonce>`, binding the new PIN into the signature. The PIN is applied optimistically after publish and must be digits-only within the configured length bounds.

**Layer 3 — inbound `guest_pin` verification.** The ESP32 signs every guest OTP submission the same way (`sig = HMAC-SHA256(cmdKey, otp|nonce)`) and includes a strictly increasing per-device nonce. The backend recomputes the HMAC (constant-time compare) and rejects a stale/replayed nonce **before** checking the OTP; failures are logged as `guest_pin_rejected` and answered with `DENY`. The last accepted nonce is tracked per pairing (`device_pairings.last_nonce`) and starts at 0 on each fresh pairing.

## 🧱 Architecture Notes

*   **Plugin order matters** — `Application.module()` initializes Koin → Database → Serialization → Security → MQTT → StatusPages → CORS → CallLogging → Routing.
*   **Real-time pipeline** — `StartLockMessagingUseCase` launches concurrent collectors (under a `supervisorScope`) for logs, state, status, OTP, and pairing events, then connects to the broker.
*   **Errors** — a global StatusPages handler maps `AppException`/`ValidationException` to consistent `ApiResponse` JSON envelopes.

## 📝 Notes & Open Decisions

Design notes, known issues, and pending decisions live in [`docs/notes/`](docs/notes/):

*   [Non-admin access returns 401, not 403](docs/notes/non-admin-status-code.md) — open decision on the status code returned when an authenticated non-admin hits an admin-only route.
*   [Paginated user list returns a wrong `total`](docs/notes/pagination-total-count.md) — `/users/paged` counts all users instead of the caller's children.
*   [OTP creation is not scoped to the requesting user](docs/notes/otp-creation-scope.md) — an admin can mint an OTP for another user's device.
*   [Medium-severity findings](docs/notes/medium-findings.md) — permissive CORS, 500-on-bad-role-claim, and OTP hygiene.
*   [Low-severity / consistency findings](docs/notes/low-consistency-findings.md) — `println` logging, timezone mismatch, token cleanup / refresh.
