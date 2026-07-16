# Note: Low-severity / consistency findings

Status: **Partially fixed 2026-07-16** (items 1 & 2 fixed; item 3 open) · Created: 2026-07-16

Minor issues and inconsistencies found during the 2026-07-16 project scan. Low impact; cleanup
items rather than bugs.

## 1. `println` used instead of the SLF4J logger — FIXED 2026-07-16

The MQTT pipeline logged via `println` while the rest of the app uses SLF4J/Logback.

- `src/main/kotlin/domain/usecase/StartLockMessagingUseCase.kt` — now uses a
  `LoggerFactory.getLogger(javaClass)` logger (`error` for failures, `info` for state/status).
- `src/main/kotlin/data/mapper/LockMessageMapper.kt` — removed a stray debug
  `println("Encoded: $encoded")` that leaked signed command payloads to stdout.

(Note: the earlier reference to prints in `PairDeviceUseCase` was inaccurate — that class already
logs via `LockLogRepository`; the pairing-failure print lived in `StartLockMessagingUseCase`.)

## 2. Timezone inconsistency for timestamps — FIXED 2026-07-16

`UserDataSource.create` already used UTC while other datasources used `LocalDateTime.now()`
(system zone), even though read-back paths (`DevicePairingMapper`) interpret stored values as UTC.
Standardized all writes on `LocalDateTime.now(ZoneOffset.UTC)`:

- `TokenBlacklistDataSource`, `OtpRemoteDataSource`, `DevicePairingDataSource`,
  `DevicePairingRequestDataSource`, `LockLogDataSource`, `LockMessageMapper`.
- `DevicePairingRequestDataSource` also converted `expiresAt` from `ZoneId.systemDefault()` to
  `ZoneOffset.UTC`, matching how the value is read back.

## 3. No token-blacklist cleanup scheduling / no refresh flow — OPEN

- `TokenBlacklistDataSource.purgeExpired()` **already exists** (deletes rows where
  `expiresAt < now`) but is never invoked. It needs to be wired to a periodic job
  (e.g. a scheduled coroutine on the app scope) to actually bound table growth. This is a small
  feature, not a mechanical cleanup, so it's left for a separate change.
- Access tokens live 24h with no refresh-token mechanism — a product decision to revisit if
  shorter-lived sessions are desired.

## Related

- Broader scan groupings: [medium-findings.md](medium-findings.md),
  [pagination-total-count.md](pagination-total-count.md)
