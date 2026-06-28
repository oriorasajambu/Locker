package id.minion.presentation.routes

import id.minion.data.dto.CreateUserRequest
import id.minion.data.dto.UpdateUserRequest
import id.minion.data.dto.toResponse
import id.minion.domain.usecase.*
import id.minion.exception.AppException
import id.minion.utils.inject
import id.minion.utils.respondCatching
import id.minion.utils.validation.validate
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.*
import io.ktor.server.routing.*

fun Route.userRoutes() {
    // Resolve at route-setup time — once per server start, not per request
    val getAllUsers = inject<GetAllUsersUseCase>()
    val getUserById = inject<GetUserByIdUseCase>()
    val createUser = inject<CreateUserUseCase>()
    val updateUser = inject<UpdateUserUseCase>()
    val deleteUser = inject<DeleteUserUseCase>()

    route("/users") {

        // GET /api/v1/users
        get {
            call.respondCatching(payloadName = "GetAllUsers") {
                getAllUsers().map { it.toResponse() }
            }
        }

        // GET /api/v1/users?page=1&limit=20
        get("/paged") {
            call.respondCatching(payloadName = "GetUsersPaged") {
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
                val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 20
                getAllUsers(page, limit)
            }
        }

        // GET /api/v1/users/{id}
        get("/{id}") {
            call.respondCatching(payloadName = "GetUserById") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw AppException.BadRequest("'id' must be an integer")
                getUserById(id).toResponse()
            }
        }

        // POST /api/v1/users
        post {
            call.respondCatching(
                payloadName = "CreateUser",
                successStatus = HttpStatusCode.Created
            ) {
                val request = call.receive<CreateUserRequest>()
                request.validate()
                createUser(request.toDomain()).toResponse()
            }
        }

        // PUT /api/v1/users/{id}
        put("/{id}") {
            call.respondCatching(payloadName = "UpdateUser") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw AppException.BadRequest("'id' must be an integer")
                val request = call.receive<UpdateUserRequest>()
                request.validate()
                updateUser(id, request.toDomain(id)).toResponse()
            }
        }

        // DELETE /api/v1/users/{id}
        delete("/{id}") {
            call.respondCatching(payloadName = "DeleteUser") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw AppException.BadRequest("'id' must be an integer")
                deleteUser(id)
                null                             // 200 OK with data: null
            }
        }
    }
}