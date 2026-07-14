package id.minion.presentation.routes

import id.minion.constant.AppConstants
import id.minion.data.dto.DeviceCommandRequest
import id.minion.domain.usecase.SendLockCommandUseCase
import id.minion.exception.AppException
import id.minion.utils.referredById
import id.minion.utils.respondCatching
import id.minion.utils.userId
import id.minion.utils.validation.validate
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

/**
 * Defines the routing logic for sending lock commands to devices.
 *
 * This function sets up the endpoint that allows an authenticated user to send
 * a lock or unlock command to a paired device.
 */
fun Route.lockCommandRoutes() {
    val sendLockCommandUseCase by inject<SendLockCommandUseCase>()

    authenticate("auth-jwt") {
        route("/locks/command") {
            /**
             * Sends a lock command to a specific device.
             *
             * Endpoint: `POST /api/v1/locks/command`
             *
             * @param request The command request containing the device ID and action.
             * @return A map indicating successful command publication.
             * @throws AppException.NotFound if the user ID cannot be determined from the token.
             * @throws AppException.BadRequest if the device is not paired to the user.
             */
            post {
                call.respondCatching {
                    val userId = call.referredById
                        ?: call.userId
                        ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    val request = call.receive<DeviceCommandRequest>()
                    request.validate()
                    sendLockCommandUseCase(userId, request.deviceId, request.action)
                    mapOf("status" to "Command published successfully")
                }
            }
        }
    }
}