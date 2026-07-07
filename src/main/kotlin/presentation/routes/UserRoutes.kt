package id.minion.presentation.routes

import id.minion.constant.AppConstants
import id.minion.data.dto.OtpRequest
import id.minion.data.dto.UpdateUserRequest
import id.minion.data.dto.toResponse
import id.minion.domain.usecase.CreateOtpUseCase
import id.minion.domain.usecase.DeleteUserUseCase
import id.minion.domain.usecase.GetAllUsersUseCase
import id.minion.domain.usecase.GetUserByIdUseCase
import id.minion.domain.usecase.UpdateUserUseCase
import id.minion.exception.AppException
import id.minion.plugin.JsonHeaderValidator
import id.minion.utils.inject
import id.minion.utils.respondCatching
import id.minion.utils.userId
import id.minion.utils.validation.validate
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*

private const val ID = "id"
private const val GET_ALL_USERS = "GetAllUsers"
private const val GET_USERS_PAGED = "GetUsersPaged"
private const val GET_USER_BY_ID = "GetUserById"
private const val UPDATE_USER = "UpdateUser"
private const val DELETE_USER = "DeleteUser"
private const val CREATE_OTP = "CreateOtp"

/**
 * Defines the routing logic for user-related API endpoints.
 *
 * This function sets up all the routes for user management, including
 * fetching, creating, updating, and deleting users.
 *
 * @return A Ktor Route object containing the user routes.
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
                call.respondCatching(payloadName = GET_ALL_USERS) {
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    getAllUsers(userId).map { it.toResponse() }
                }
            }

            /**
             * Handles GET requests to retrieve a paginated list of users.
             *
             * Endpoint: `/api/v1/users/paged?page={page}&limit={limit}`
             *
             * @return A PagedResponse containing the list of users and pagination metadata.
             */
            get("/paged") {
                call.respondCatching(payloadName = GET_USERS_PAGED) {
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    val page = call.request.queryParameters[AppConstants.Pagination.PAGE_PARAMETER]?.toIntOrNull()
                        ?: AppConstants.Pagination.DEFAULT_PAGE
                    val limit = call.request.queryParameters[AppConstants.Pagination.LIMIT_PARAMETER]?.toIntOrNull()
                        ?: AppConstants.Pagination.DEFAULT_LIMIT
                    getAllUsers(userId, page, limit)
                }
            }

            /**
             * Handles GET requests to retrieve a single user by ID.
             *
             * Endpoint: `/api/v1/users/{id}`
             *
             * @return The requested user in response format.
             * @throws AppException.BadRequest if the ID is not a valid integer.
             */
            get("/{id}") {
                call.respondCatching(payloadName = GET_USER_BY_ID) {
                    val id = call.parameters[ID]?.toIntOrNull()
                        ?: throw AppException.BadRequest(AppConstants.Message.MUST_BE_INTEGER.format(ID))
                    getUserById(id).toResponse()
                }
            }

            post("/otp") {
                call.respondCatching(payloadName = CREATE_OTP) {
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    val request = call.receive<OtpRequest>()
                    request.validate()
                    createOtp(userId, request.deviceId)
                }
            }

            /**
             * Handles PUT requests to update an existing user.
             *
             * Endpoint: `/api/v1/users/{id}`
             *
             * @param id The ID of the user to update.
             * @param request The user data containing the updated information.
             * @return The updated user in response format.
             * @throws AppException.BadRequest if the ID or request payload is invalid.
             */
            put("/{id}") {
                call.respondCatching(payloadName = UPDATE_USER) {
                    val id = call.parameters[ID]?.toIntOrNull()
                        ?: throw AppException.BadRequest(AppConstants.Message.MUST_BE_INTEGER.format(ID))
                    val request = call.receive<UpdateUserRequest>()
                    request.validate()
                    updateUser(
                        id = id,
                        name = request.name,
                        email = request.email,
                        rawPassword = request.password,
                        referralCode = request.referralCode
                    ).toResponse()
                }
            }

            /**
             * Handles DELETE requests to remove a user by ID.
             *
             * Endpoint: `/api/v1/users/{id}`
             *
             * @param id The ID of the user to delete.
             * @return A successful response (HTTP 200 OK) with no content.
             * @throws AppException.BadRequest if the ID is not a valid integer.
             */
            delete("/{id}") {
                call.respondCatching(payloadName = DELETE_USER) {
                    val id = call.parameters[ID]?.toIntOrNull()
                        ?: throw AppException.BadRequest(AppConstants.Message.MUST_BE_INTEGER.format(ID))
                    deleteUser(id)
                    null // 200 OK with data: null
                }
            }
        }
    }
}