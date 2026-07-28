package id.minion.support

import id.minion.data.dto.OtpResponse
import id.minion.domain.model.DevicePairing
import id.minion.domain.model.LockEventLog
import id.minion.domain.model.User
import id.minion.domain.model.UserRole
import id.minion.domain.repository.TokenBlacklistRepository
import id.minion.domain.usecase.*
import id.minion.i18n.Localizer
import id.minion.plugin.configureRouting
import id.minion.plugin.configureSecurity
import id.minion.plugin.configureSerialization
import id.minion.plugin.configureStatusPages
import id.minion.security.JwtConfig
import id.minion.security.JwtService
import id.minion.security.PasswordHasher
import id.minion.utils.ApiResponse
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.server.application.*
import io.ktor.server.config.*
import io.ktor.server.testing.*
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import java.time.LocalDateTime

/**
 * Shared test harness for route-level tests.
 *
 * It boots a Ktor [testApplication] with ONLY the plugins routes need
 * (serialization, security, status pages, routing) and installs a Koin module that
 * provides real security beans (so real, verifiable JWTs can be minted) plus mocked
 * use cases. `configureDatabase()` and `configureMqtt()` are deliberately omitted so no
 * test ever touches a real database or MQTT broker.
 */

const val TEST_SECRET = "test-secret-built-for-testing-purposes-only-0123456789"
const val TEST_ISSUER = "id.minion"
const val TEST_AUDIENCE = "id.minion-users"
const val TEST_REALM = "id.minion API"
private const val TEST_EXPIRES_MS = 3_600_000L

/** JSON used to (de)serialize request/response bodies in tests. */
val testJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
}

/** Real JWT service used by tests to mint tokens; shares the secret/issuer/audience with the app under test. */
val testJwtService = JwtService(JwtConfig(TEST_SECRET, TEST_ISSUER, TEST_AUDIENCE, TEST_REALM, TEST_EXPIRES_MS))

/** Fixture: an ADMIN user. */
val adminUser = User(
    id = 1,
    name = "Admin",
    email = "admin@minion.id",
    passwordHash = "hashed",
    referralCode = "ADMIN123",
    referredById = null,
    role = UserRole.ADMIN,
)

/** Fixture: a standard (non-admin) user. */
val normalUser = User(
    id = 2,
    name = "Jane",
    email = "jane@minion.id",
    passwordHash = "hashed",
    referralCode = "USER1234",
    referredById = null,
    role = UserRole.USER,
)

/** Fixture: a paired device belonging to [normalUser]. */
val deviceFixture = DevicePairing(
    id = 10,
    userId = normalUser.id,
    deviceId = "lock-001",
    deviceName = "Front Door",
    cmdKey = "a".repeat(64),
    isActive = true,
    pin = "123456",
)

/** Fixture: a lock event log entry for [deviceFixture], at a fixed UTC instant. */
val lockEventLogFixture = LockEventLog(
    id = 1,
    deviceId = deviceFixture.deviceId,
    event = "unlock",
    eventSource = "app",
    success = "true",
    detail = "unlocked via app",
    timestamp = LocalDateTime.of(2026, 7, 28, 4, 12, 33),
)

/** Fixture: an OTP response. */
val otpFixture = OtpResponse(
    deviceId = "lock-001",
    code = "654321",
    expiresAt = "2099-01-01T00:00:00Z",
    isUsed = false,
)

fun adminToken(): String = testJwtService.generateToken(adminUser)
fun userToken(): String = testJwtService.generateToken(normalUser)

/**
 * Mints a valid, correctly-signed token that deliberately omits the `role` claim, to exercise
 * the guard behavior for malformed/legacy tokens.
 */
fun tokenWithoutRole(userId: Int = adminUser.id): String = com.auth0.jwt.JWT.create()
    .withJWTId(java.util.UUID.randomUUID().toString())
    .withIssuer(TEST_ISSUER)
    .withAudience(TEST_AUDIENCE)
    .withClaim("userId", userId)
    .withExpiresAt(java.util.Date(System.currentTimeMillis() + TEST_EXPIRES_MS))
    .sign(com.auth0.jwt.algorithms.Algorithm.HMAC256(TEST_SECRET))

/**
 * Holder for all use-case mocks a route may resolve at setup time.
 *
 * `configureRouting()` wires every route file, and each resolves its use cases via
 * `inject<T>()` during setup — so ALL use cases must be present in Koin even for a test
 * that exercises only one route. Each mock is `relaxed` and only the one(s) under test
 * are stubbed per test.
 */
class RouteMocks {
    val signUpUseCase: SignUpUseCase = mockk(relaxed = true)
    val loginUseCase: LoginUseCase = mockk(relaxed = true)
    val logoutUseCase: LogoutUseCase = mockk(relaxed = true)
    val getAllUsersUseCase: GetAllUsersUseCase = mockk(relaxed = true)
    val getUserByIdUseCase: GetUserByIdUseCase = mockk(relaxed = true)
    val updateUserUseCase: UpdateUserUseCase = mockk(relaxed = true)
    val deleteUserUseCase: DeleteUserUseCase = mockk(relaxed = true)
    val createOtpUseCase: CreateOtpUseCase = mockk(relaxed = true)
    val getAllPairedDeviceUseCase: GetAllPairedDeviceUseCase = mockk(relaxed = true)
    val initiateDevicePairingUseCase: InitiateDevicePairingUseCase = mockk(relaxed = true)
    val updatePinUseCase: UpdatePinUseCase = mockk(relaxed = true)
    val sendLockCommandUseCase: SendLockCommandUseCase = mockk(relaxed = true)
    val getLockEventLogsUseCase: GetLockEventLogsUseCase = mockk(relaxed = true)
    val tokenBlacklistRepository: TokenBlacklistRepository = mockk(relaxed = true)

    init {
        coEvery { tokenBlacklistRepository.isRevoked(any()) } returns false
    }
}

private fun Application.installTestKoin(mocks: RouteMocks) {
    install(Koin) { modules(testModule(mocks)) }
}

private fun testModule(mocks: RouteMocks) = module {
    single { JwtConfig(TEST_SECRET, TEST_ISSUER, TEST_AUDIENCE, TEST_REALM, TEST_EXPIRES_MS) }
    single { JwtService(get()) }
    single { PasswordHasher() }
    single { Localizer() }
    single<TokenBlacklistRepository> { mocks.tokenBlacklistRepository }
    single { mocks.signUpUseCase }
    single { mocks.loginUseCase }
    single { mocks.logoutUseCase }
    single { mocks.getAllUsersUseCase }
    single { mocks.getUserByIdUseCase }
    single { mocks.updateUserUseCase }
    single { mocks.deleteUserUseCase }
    single { mocks.createOtpUseCase }
    single { mocks.getAllPairedDeviceUseCase }
    single { mocks.initiateDevicePairingUseCase }
    single { mocks.updatePinUseCase }
    single { mocks.sendLockCommandUseCase }
    single { mocks.getLockEventLogsUseCase }
}

/**
 * Boots the route test application with the given [mocks] and runs [block] against it.
 */
fun routeTest(
    mocks: RouteMocks = RouteMocks(),
    block: suspend ApplicationTestBuilder.() -> Unit,
) = testApplication {
    environment {
        config = MapApplicationConfig(
            "jwt.secret" to TEST_SECRET,
            "jwt.issuer" to TEST_ISSUER,
            "jwt.audience" to TEST_AUDIENCE,
            "jwt.realm" to TEST_REALM,
        )
    }
    application {
        installTestKoin(mocks)
        configureSerialization()
        configureSecurity()
        configureStatusPages()
        configureRouting()
    }
    block()
}

/** Serializes [value] to a JSON request body string. */
inline fun <reified T> jsonBody(value: T): String = testJson.encodeToString(value)

/** Deserializes the response body into an [ApiResponse] of [T]. */
suspend inline fun <reified T> HttpResponse.apiResponse(): ApiResponse<T> =
    testJson.decodeFromString(bodyAsText())
