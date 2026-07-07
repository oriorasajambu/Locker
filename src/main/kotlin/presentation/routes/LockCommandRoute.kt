package id.minion.presentation.routes

import id.minion.data.dto.DeviceCommandRequest
import id.minion.domain.usecase.SendLockCommandUseCase
import id.minion.exception.AppException
import id.minion.plugin.JsonHeaderValidator
import id.minion.utils.respondCatching
import io.ktor.server.auth.authenticate
import io.ktor.server.request.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

fun Route.lockCommandRoutes() {
    val sendLockCommandUseCase by inject<SendLockCommandUseCase>()

    authenticate("auth-jwt") {
        route("/locks/{deviceId}/command") {
            post {
                call.respondCatching {
                    val deviceId = call.parameters["deviceId"] ?: throw AppException.BadRequest("Missing deviceId")
                    val request = call.receive<DeviceCommandRequest>()
                    sendLockCommandUseCase(deviceId, request.action)
                    mapOf("status" to "Command published successfully")
                }
            }
        }
    }
}