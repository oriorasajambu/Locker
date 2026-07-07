package id.minion.presentation.routes

import id.minion.constant.AppConstants
import id.minion.data.dto.CreateUserLogRequest
import id.minion.data.dto.toResponse
import id.minion.domain.usecase.*
import id.minion.exception.AppException
import id.minion.utils.PageRequest
import id.minion.utils.inject
import id.minion.utils.respondCatching
import id.minion.utils.userId
import id.minion.utils.validation.validate
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.request.*
import io.ktor.server.routing.*

private const val ID = "id"
private const val GET_ALL_USER_LOGS = "GetAllUserLogs"
private const val GET_USER_LOGS_PAGED = "GetUserLogsPaged"
private const val GET_USER_LOG_BY_ID = "GetUserLogById"
private const val CREATE_USER_LOG = "CreateUserLog"
private const val DELETE_USER_LOG = "DeleteUserLog"

/**
 * Defines the routing logic for user log-related API endpoints.
 *
 * This function sets up all the routes for user log management, including
 * fetching, creating, and deleting log entries.
 *
 * @return A Ktor Route object containing the user log routes.
 */
fun Route.userLogRoutes() {
    val getAllUserLogs = inject<GetAllUserLogUseCase>()
    val getUserLogById = inject<GetUserLogByIdUseCase>()
    val createUserLog = inject<CreateUserLogUseCase>()
    val deleteUserLog = inject<DeleteUserLogUseCase>()

    authenticate("auth-jwt") {
        route("/userlogs") {
            /**
             * Handles GET requests to retrieve all user logs.
             *
             * Endpoint: `/api/v1/userlogs`
             *
             * @return A list of all user logs in response format.
             */
            get {
                call.respondCatching(payloadName = GET_ALL_USER_LOGS) {
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    getAllUserLogs(userId).map { it.toResponse() }
                }
            }

            /**
             * Handles GET requests to retrieve a paginated list of user logs.
             *
             * Endpoint: `/api/v1/userlogs/paged?page={page}&limit={limit}`
             *
             * @return A PagedResponse containing the list of user logs and pagination metadata.
             */
            get("/paged") {
                call.respondCatching(payloadName = GET_USER_LOGS_PAGED) {
                    val userId = call.userId ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
                    val page = call.request.queryParameters[AppConstants.Pagination.PAGE_PARAMETER]?.toIntOrNull()
                        ?: AppConstants.Pagination.DEFAULT_PAGE
                    val limit = call.request.queryParameters[AppConstants.Pagination.LIMIT_PARAMETER]?.toIntOrNull()
                        ?: AppConstants.Pagination.DEFAULT_LIMIT
                    getAllUserLogs(userId, PageRequest(page, limit))
                }
            }

            /**
             * Handles GET requests to retrieve a single user log by ID.
             *
             * Endpoint: `/api/v1/userlogs/{id}`
             *
             * @return The requested user log in response format.
             * @throws AppException.BadRequest if the ID is not a valid integer.
             */
            get("/{id}") {
                call.respondCatching(payloadName = GET_USER_LOG_BY_ID) {
                    val id = call.parameters[ID]?.toIntOrNull()
                        ?: throw AppException.BadRequest(AppConstants.Message.MUST_BE_INTEGER.format(ID))
                    getUserLogById(id).toResponse()
                }
            }

            /**
             * Handles POST requests to create a new user log entry.
             *
             * Endpoint: `/api/v1/userlogs`
             *
             * @param request The user log data to be created.
             * @return The newly created user log in response format, with HTTP 201 Created status.
             * @throws AppException.BadRequest if the request payload is invalid.
             */
            post {
                call.respondCatching(
                    payloadName = CREATE_USER_LOG,
                    successStatus = HttpStatusCode.Created
                ) {
                    // Assuming a dedicated DTO for UserLog creation exists, similar to CreateUserRequest
                    val request = call.receive<CreateUserLogRequest>()
                    request.validate()
                    createUserLog(request.toDomain()).toResponse()
                }
            }

            /**
             * Handles DELETE requests to remove a user log by ID.
             *
             * Endpoint: `/api/v1/userlogs/{id}`
             *
             * @param id The ID of the log to delete.
             * @return A successful response (HTTP 200 OK) with no content.
             * @throws AppException.BadRequest if the ID is not a valid integer.
             */
            delete("/{id}") {
                call.respondCatching(payloadName = DELETE_USER_LOG) {
                    val id = call.parameters[ID]?.toIntOrNull()
                        ?: throw AppException.BadRequest(AppConstants.Message.MUST_BE_INTEGER.format(ID))
                    deleteUserLog(id)
                    null                             // 200 OK with data: null
                }
            }
        }
    }
}