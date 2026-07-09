package id.minion.presentation.routes

import id.minion.constant.AppConstants
import id.minion.data.dto.DeviceCommandRequest
import id.minion.domain.usecase.SendLockCommandUseCase
import id.minion.exception.AppException
import id.minion.utils.respondCatching
import id.minion.utils.userId
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

fun Route.lockCommandRoutes() {
    val sendLockCommandUseCase by inject<SendLockCommandUseCase>()

    authenticate("auth-jwt") {
        route("/locks/command") {
            post {
                call.respondCatching {
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    val request = call.receive<DeviceCommandRequest>()
                    sendLockCommandUseCase(userId, request.deviceId, request.action)
                    mapOf("status" to "Command published successfully")
                }
            }
        }
    }
}