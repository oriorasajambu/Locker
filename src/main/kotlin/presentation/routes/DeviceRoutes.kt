package id.minion.presentation.routes
import id.minion.i18n.Msg

import id.minion.constant.AppConstants
import id.minion.data.dto.InitiateDevicePairingRequest
import id.minion.data.dto.UpdatePinRequest
import id.minion.data.dto.toResponse
import id.minion.data.mapper.toResponse
import id.minion.domain.model.UserRole
import id.minion.domain.usecase.GetAllPairedDeviceUseCase
import id.minion.domain.usecase.GetLockEventLogsUseCase
import id.minion.domain.usecase.InitiateDevicePairingUseCase
import id.minion.domain.usecase.UpdatePinUseCase
import id.minion.exception.AppException
import id.minion.utils.PageRequest
import id.minion.utils.inject
import id.minion.utils.referredById
import id.minion.utils.respondCatching
import id.minion.utils.role
import id.minion.utils.t
import id.minion.utils.userId
import id.minion.utils.validation.validate
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*

private const val DEVICE_ID = "deviceId"

/**
 * Defines the routing logic for device-related API endpoints.
 *
 * This function sets up routes for managing paired devices, including
 * listing all devices, reading a device's event log, and initiating the
 * pairing process for a new device.
 */
fun Route.deviceRoutes() {
    val getAllDevices = inject<GetAllPairedDeviceUseCase>()
    val initiatePairing = inject<InitiateDevicePairingUseCase>()
    val updatePin = inject<UpdatePinUseCase>()
    val getLockEventLogs = inject<GetLockEventLogsUseCase>()

    route("/devices") {
        authenticate("auth-jwt") {
            /**
             * Handles GET requests to retrieve all devices paired to the authenticated user.
             *
             * Endpoint: `/api/v1/devices`
             *
             * @return A list of {@link DevicePairing} objects in response format.
             * @throws AppException.NotFound if the user ID cannot be determined from the token.
             */
            get {
                call.respondCatching(payloadName = "GetDevices") {
                    val userId = call.referredById
                        ?: call.userId
                        ?: throw AppException.NotFound(Msg.UserNotFound)
                    getAllDevices(userId).toResponse()
                }
            }

            /**
             * Handles GET requests to retrieve a page of lock event logs for one device paired to
             * the authenticated owner, newest first.
             *
             * Endpoint: `GET /api/v1/devices/{deviceId}/logs?page={page}&limit={limit}`
             *
             * Device-nested view of `GET /api/v1/logs?deviceId=...`; both delegate to the same
             * {@link GetLockEventLogsUseCase}, so ownership is enforced identically.
             *
             * @param deviceId The ID of the device whose logs are requested.
             * @return A {@link PagedResponse} of {@link LockEventLogResponse} with pagination metadata.
             * @throws AppException.NotFound if the user ID cannot be determined from the token, or
             *   if the device is not paired to the caller.
             */
            get("/{$DEVICE_ID}/logs") {
                call.respondCatching(payloadName = "GetDeviceLogs") {
                    val ownerId = call.referredById
                        ?: call.userId
                        ?: throw AppException.NotFound(Msg.UserNotFound)
                    val deviceId = call.parameters[DEVICE_ID]
                        ?: throw AppException.NotFound(Msg.DeviceNotFound)
                    val pageRequest = PageRequest.from(
                        call.request.queryParameters[AppConstants.Pagination.PAGE_PARAMETER],
                        call.request.queryParameters[AppConstants.Pagination.LIMIT_PARAMETER]
                    )
                    getLockEventLogs(ownerId, deviceId, pageRequest).toResponse()
                }
            }

            /**
             * Initiates the device pairing process for a new device.
             *
             * This endpoint records the user's intent to pair a device. It does not complete the pairing;
             * completion is handled asynchronously via messaging events.
             *
             * Endpoint: `POST /api/v1/devices/pair/initiate`
             *
             * @param request The pairing request containing the device ID and optional device name.
             * @return An {@link InitiateDevicePairingRequest} response containing the pairing request details.
             * @throws AppException.Conflict if the device is already paired or currently being paired by another user.
             * @throws AppException.NotFound if the user ID cannot be determined from the token.
             */
            post("/pair/initiate") {
                call.respondCatching(
                    payloadName = "InitiateDevicePairing",
                    successStatus = HttpStatusCode.Accepted // 202 — pairing is async now
                ) {
                    if (call.role != UserRole.ADMIN) throw AppException.Unauthorized(Msg.Unauthorized)
                    val userId = call.userId ?: throw AppException.NotFound(Msg.UserNotFound)
                    val request = call.receive<InitiateDevicePairingRequest>()
                    request.validate()
                    initiatePairing(userId, request.deviceId, request.deviceName, request.pin).toResponse()
                }
            }

            /**
             * Changes the keypad PIN of an already-paired device.
             *
             * Endpoint: `POST /api/v1/devices/pin`
             *
             * Publishes a signed `update_pin` command to the device and updates the stored PIN.
             *
             * @param request The PIN-update request (deviceId + new pin).
             * @return A map indicating the PIN update was published.
             * @throws AppException.Unauthorized if the caller is not an admin.
             * @throws AppException.NotFound if the device is not paired to the caller.
             */
            post("/pin") {
                call.respondCatching(payloadName = "UpdatePin") {
                    if (call.role != UserRole.ADMIN) throw AppException.Unauthorized(Msg.Unauthorized)
                    val userId = call.userId ?: throw AppException.NotFound(Msg.UserNotFound)
                    val request = call.receive<UpdatePinRequest>()
                    request.validate()
                    updatePin(userId, request.deviceId, request.pin)
                    mapOf("status" to call.t(Msg.PinUpdatePublished))
                }
            }
        }
    }
}