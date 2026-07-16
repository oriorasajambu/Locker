# Note: Non-admin access returns 401, not 403

Status: **Open decision** · Created: 2026-07-16

## Context

Several admin-only endpoints reject non-admin (authenticated) callers by throwing
`AppException.Unauthorized`, which maps to **HTTP 401 Unauthorized**. Semantically, a
request that is *authenticated but lacks permission* is usually a **403 Forbidden**;
401 is for *missing/invalid authentication*.

This means a valid `USER`-role token hitting an admin route currently gets the same 401
status as a request with no token at all (they differ only in the response `message`).

## Where

The admin gate pattern:

```kotlin
if (call.role != UserRole.ADMIN) throw AppException.Unauthorized(AppConstants.Message.UNAUTHORIZED)
```

- `src/main/kotlin/presentation/routes/UserRoutes.kt` — all `/api/v1/users/*` endpoints
  (GET list, GET paged, GET `{id}`, PUT `{id}`, DELETE `{id}`, POST `/otp`).
- `src/main/kotlin/presentation/routes/DeviceRoutes.kt` — `POST /api/v1/devices/pair/initiate`.

Status mapping lives in `AppException` (`Unauthorized` → 401, `Forbidden` → 403) and
`utils/ResponseBuilder.kt` / `plugin/StatusPage.kt`.

Note: `GET /api/v1/devices` and `POST /api/v1/locks/command` require only a valid JWT (no
role check), so they are unaffected.

## Decision needed

Should non-admin (authenticated) callers receive **403 Forbidden** instead of 401?

- **If yes:** change the admin-gate throws from `AppException.Unauthorized(...)` to
  `AppException.Forbidden(AppConstants.Message.FORBIDDEN)` in the two route files above,
  then update the route tests that currently assert 401 for the non-admin cases
  (`UserRoutesTest`, `DeviceRoutesTest`) to expect 403.
- **If no (keep 401):** no code change; this note records the intentional choice.

## Current test coverage

Route tests assert the **actual current behavior (401)** for non-admin cases, so they will
turn red if the status is changed — a deliberate signal to update them alongside the fix.
See `src/test/kotlin/presentation/routes/UserRoutesTest.kt` and `DeviceRoutesTest.kt`.
