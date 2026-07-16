package id.minion.presentation.routes

import id.minion.constant.AppConstants
import id.minion.data.dto.OtpRequest
import id.minion.data.dto.UpdateUserRequest
import id.minion.data.dto.toResponse
import id.minion.domain.model.UserRole
import id.minion.domain.usecase.*
import id.minion.exception.AppException
import id.minion.utils.inject
import id.minion.utils.respondCatching
import id.minion.utils.PagedResponse
import id.minion.utils.role
import id.minion.utils.userId
import id.minion.utils.validation.validate
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*

private const val ID = "id"

/**
 * Defines the routing logic for user-related API endpoints.
 *
 * This function sets up routes for user management, including
 * fetching, creating, updating, and deleting users, all protected by JWT authentication.
 */
fun Route.userRoutes() {
    // Resolve at route-setup time — once per server start, not per request
    val getAllUsers = inject<GetAllUsersUseCase>()
    val getUserById = inject<GetUserByIdUseCase>()
    val updateUser = inject<UpdateUserUseCase>()
    val deleteUser = inject<DeleteUserUseCase>()
    val createOtp = inject<CreateOtpUseCase>()

    authenticate("auth-jwt") {
        route("/users") {
            /**
             * Handles GET requests to retrieve all users.
             *
             * Endpoint: `/api/v1/users`
             *
             * @return A list of all users in response format.
             */
            get {
                call.respondCatching(payloadName = "GetAllUsers") {
                    if (call.role != UserRole.ADMIN) throw AppException.Unauthorized(AppConstants.Message.UNAUTHORIZED)
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    getAllUsers(userId).map { it.toResponse() }
                }
            }

            /**
             * Handles GET requests to retrieve a paginated list of users.
             *
             * Endpoint: `/api/v1/users/paged?page={page}&limit={limit}`
             *
             * @return A {@link PagedResponse} containing the list of users and pagination metadata.
             */
            get("/paged") {
                call.respondCatching(payloadName = "GetAllUsersPaged") {
                    if (call.role != UserRole.ADMIN) throw AppException.Unauthorized(AppConstants.Message.UNAUTHORIZED)
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    val page = call.request.queryParameters[AppConstants.Pagination.PAGE_PARAMETER]?.toIntOrNull()
                        ?: AppConstants.Pagination.DEFAULT_PAGE
                    val limit = call.request.queryParameters[AppConstants.Pagination.LIMIT_PARAMETER]?.toIntOrNull()
                        ?: AppConstants.Pagination.DEFAULT_LIMIT
                    val paged = getAllUsers(userId, page, limit)
                    PagedResponse(
                        data = paged.data.map { it.toResponse() },
                        page = paged.page,
                        limit = paged.limit,
                        total = paged.total,
                    )
                }
            }

            /**
             * Handles GET requests to retrieve a single user by ID.
             *
             * Endpoint: `/api/v1/users/{id}`
             *
             * @param id The ID of the user to retrieve.
             * @return The requested user in response format.
             * @throws AppException.BadRequest if the ID is not a valid integer.
             */
            get("/{id}") {
                call.respondCatching(payloadName = "GetUserById") {
                    if (call.role != UserRole.ADMIN) throw AppException.Unauthorized(AppConstants.Message.UNAUTHORIZED)
                    val id = call.parameters[ID]?.toIntOrNull()
                        ?: throw AppException.BadRequest(AppConstants.Message.MUST_BE_INTEGER.format(ID))
                    getUserById(id).toResponse()
                }
            }

            /**
             * Handles OTP request creation for a device.
             *
             * Endpoint: `POST /api/v1/users/otp`
             *
             * @param request The OTP request data containing the device ID.
             * @return An {@link OtpResponse} containing the generated OTP.
             * @throws AppException.NotFound if the device is not paired to the user.
             */
            post("/otp") {
                call.respondCatching(payloadName = "CreateOtp") {
                    if (call.role != UserRole.ADMIN) throw AppException.Unauthorized(AppConstants.Message.UNAUTHORIZED)
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    val request = call.receive<OtpRequest>()
                    request.validate()
                    createOtp(userId, request.deviceId)
                }
            }

            /**
             * Handles updating an existing user's profile and credentials.
             *
             * Endpoint: `PUT /api/v1/users/{id}`
             *
             * @param id The ID of the user to update.
             * @param request The user data containing the updated information.
             * @return The updated user in response format.
             * @throws AppException.BadRequest if the ID or request payload is invalid.
             */
            put("/{id}") {
                call.respondCatching(payloadName = "UpdateUser") {
                    if (call.role != UserRole.ADMIN) throw AppException.Unauthorized(AppConstants.Message.UNAUTHORIZED)
                    val parentId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    val id = call.parameters[ID]?.toIntOrNull()
                        ?: throw AppException.BadRequest(AppConstants.Message.MUST_BE_INTEGER.format(ID))
                    val request = call.receive<UpdateUserRequest>()
                    request.validate()
                    updateUser(
                        childId = id,
                        parentId = parentId,
                        name = request.name,
                        email = request.email,
                        rawPassword = request.password,
                        referralCode = request.referralCode
                    ).toResponse()
                }
            }

            /**
             * Handles deleting a user by ID.
             *
             * Endpoint: `DELETE /api/v1/users/{id}`
             *
             * @param id The ID of the user to delete.
             * @return A successful response (HTTP 200 OK) with no content.
             * @throws AppException.NotFound if the user does not exist.
             */
            delete("/{id}") {
                call.respondCatching(payloadName = "DeleteUser") {
                    if (call.role != UserRole.ADMIN) throw AppException.Unauthorized(AppConstants.Message.UNAUTHORIZED)
                    val parentId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    val id = call.parameters[ID]?.toIntOrNull()
                        ?: throw AppException.BadRequest(AppConstants.Message.MUST_BE_INTEGER.format(ID))
                    deleteUser(parentId = parentId, childId = id)
                    null // 200 OK with data: null
                }
            }
        }
    }
}