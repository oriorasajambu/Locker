package id.minion.plugin

import id.minion.constant.AppConstants
import id.minion.presentation.routes.authRoutes
import id.minion.presentation.routes.deviceRoutes
import id.minion.presentation.routes.lockCommandRoutes
import id.minion.presentation.routes.userRoutes
import io.ktor.http.*
import io.ktor.openapi.OpenApiInfo
import io.ktor.server.application.*
import io.ktor.server.plugins.openapi.openAPI
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Extension function on Ktor's Application to configure the application routing.
 *
 * This function sets up the main routing structure, including health checks,
 * the root endpoint, and delegates API routing to specific modules (like {@link UserRoutes}).
 */
fun Application.configureRouting() {
    routing {
        get("/") {
            call.respond(HttpStatusCode.OK, "Welcome to Minion API")
        }
        get("/health") {
            call.respondText("OK")
        }
        openAPI(path = "openapi.json") {
            info = OpenApiInfo("My API", "1.0")
        }

        swaggerUI(path = "swagger", swaggerFile = "openapi.json")
    }
    routing {
        route(AppConstants.Route.API_PREFIX) {
            install(JsonHeaderValidator)
            authRoutes()
            userRoutes()
            lockCommandRoutes()
            deviceRoutes()
        }
    }
}