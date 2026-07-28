package id.minion.presentation.routes

import id.minion.constant.AppConstants
import id.minion.data.mapper.toResponse
import id.minion.domain.usecase.GetLockEventLogsUseCase
import id.minion.exception.AppException
import id.minion.i18n.Msg
import id.minion.utils.PageRequest
import id.minion.utils.inject
import id.minion.utils.referredById
import id.minion.utils.respondCatching
import id.minion.utils.userId
import io.ktor.server.auth.*
import io.ktor.server.routing.*

private const val DEVICE_ID_QUERY = "deviceId"

/**
 * Defines the routing logic for reading the lock event audit trail.
 *
 * This function sets up the flat, owner-scoped log listing. The device-nested variant
 * (`GET /api/v1/devices/{deviceId}/logs`) lives in {@link deviceRoutes} and delegates to the same
 * {@link GetLockEventLogsUseCase}, so ownership is enforced identically for both.
 */
fun Route.lockLogRoutes() {
    val getLockEventLogs = inject<GetLockEventLogsUseCase>()

    route("/logs") {
        authenticate("auth-jwt") {
            /**
             * Handles GET requests to retrieve a page of lock event logs for every device paired to
             * the authenticated owner, newest first.
             *
             * Endpoint: `GET /api/v1/logs?deviceId={deviceId}&page={page}&limit={limit}`
             *
             * Any authenticated caller may read their own device history; there is no admin gate.
             * A blank or absent `deviceId` spans all of the owner's devices.
             *
             * @return A {@link PagedResponse} of {@link LockEventLogResponse} with pagination metadata.
             * @throws AppException.NotFound if the user ID cannot be determined from the token, or
             *   if `deviceId` is supplied but is not paired to the caller.
             */
            get {
                call.respondCatching(payloadName = "GetLockEventLogs") {
                    val ownerId = call.referredById
                        ?: call.userId
                        ?: throw AppException.NotFound(Msg.UserNotFound)
                    val query = call.request.queryParameters
                    val pageRequest = PageRequest.from(
                        query[AppConstants.Pagination.PAGE_PARAMETER],
                        query[AppConstants.Pagination.LIMIT_PARAMETER]
                    )
                    val deviceId = query[DEVICE_ID_QUERY]?.takeIf { it.isNotBlank() }
                    getLockEventLogs(ownerId, deviceId, pageRequest).toResponse()
                }
            }
        }
    }
}
