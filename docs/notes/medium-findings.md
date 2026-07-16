# Note: Medium-severity findings

Status: **Fixed 2026-07-16** (plaintext-OTP storage retained as a conscious choice) · Created: 2026-07-16

A grouped list of medium-severity issues found during the 2026-07-16 project scan.

## 1. CORS allows any host with credentials — FIXED 2026-07-16

`src/main/kotlin/plugin/CORS.kt` no longer hardcodes `anyHost()`. Allowed origins are read from
`cors.allowedHosts` (env `CORS_ALLOWED_HOSTS`, comma-separated) and applied via
`allowHost(..., schemes = listOf("http", "https"))`. When none are configured it falls back to
`anyHost()` **and logs a warning**, so local dev keeps working while production locks down by
setting the env var. Config key added to `src/main/resources/application.yaml`.

## 2. Missing/invalid `role` claim returns 500 instead of 401 — FIXED 2026-07-16

`src/main/kotlin/utils/StringExt.kt` — `ApplicationCall.role` is now `UserRole?` and resolves via
`runCatching { UserRole.valueOf(it) }.getOrNull()`, returning null for a missing/invalid claim.
Route guards (`if (call.role != UserRole.ADMIN)`) then reject such tokens with **401** instead of
throwing an `IllegalArgumentException` that mapped to 500. Covered by the test
`GET users with a token missing the role claim returns 401 not 500` in `UserRoutesTest`.

## 3. OTP hygiene — PARTIALLY FIXED 2026-07-16

`src/main/kotlin/data/datasource/OtpRemoteDataSource.kt` — `insertOtp`:

- **Prior OTPs not invalidated → FIXED.** Issuing a new OTP now marks all existing unused OTPs for
  the device as used first, so only the newest code is valid at any time.
- **Off-by-one → FIXED.** `nextInt(999999)` changed to `nextInt(1_000_000)` for the full
  `000000..999999` range.
- **Plaintext storage → RETAINED (conscious choice).** OTPs are still stored in plaintext.
  Given the 6-digit code, 5-minute TTL, single-active-code guarantee, and that the plaintext is
  already returned to the admin to share, hashing was deemed unnecessary. Revisit if defense
  against DB compromise becomes a requirement (would need candidate-row fetch + hash-verify).

## Related

- OTP authorization scope: [otp-creation-scope.md](otp-creation-scope.md)
- 401 vs 403 for authenticated-but-forbidden: [non-admin-status-code.md](non-admin-status-code.md)
