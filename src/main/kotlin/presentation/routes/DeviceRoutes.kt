package id.minion.presentation.routes

import id.minion.constant.AppConstants
import id.minion.data.dto.InitiateDevicePairingRequest
import id.minion.data.dto.toResponse
import id.minion.data.mapper.toResponse
import id.minion.domain.usecase.GetAllPairedDeviceUseCase
import id.minion.domain.usecase.InitiateDevicePairingUseCase
import id.minion.exception.AppException
import id.minion.utils.inject
import id.minion.utils.respondCatching
import id.minion.utils.userId
import id.minion.utils.validation.validate
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*

fun Route.deviceRoutes() {
    val getAllDevices = inject<GetAllPairedDeviceUseCase>()
    val initiatePairing = inject<InitiateDevicePairingUseCase>()

    route("/devices") {
        authenticate("auth-jwt") {
            get {
                call.respondCatching(payloadName = "GetDevices") {
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    getAllDevices(userId).toResponse()
                }
            }

            // POST /api/v1/devices/pair/initiate — records intent only, does NOT pair
            post("/pair/initiate") {
                call.respondCatching(
                    payloadName = "InitiateDevicePairing",
                    successStatus = HttpStatusCode.Accepted // 202 — pairing is async now
                ) {
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    val request = call.receive<InitiateDevicePairingRequest>()
                    request.validate()
                    initiatePairing(userId, request.deviceId, request.deviceName).toResponse()
                }
            }
        }
    }
}