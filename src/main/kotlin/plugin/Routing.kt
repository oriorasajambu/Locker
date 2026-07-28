package id.minion.plugin

import id.minion.constant.AppConstants
import id.minion.i18n.Msg
import id.minion.presentation.routes.authRoutes
import id.minion.presentation.routes.deviceRoutes
import id.minion.presentation.routes.lockCommandRoutes
import id.minion.presentation.routes.lockLogRoutes
import id.minion.presentation.routes.userRoutes
import id.minion.utils.t
import io.ktor.http.*
import io.ktor.openapi.*
import io.ktor.server.application.*
import io.ktor.server.plugins.openapi.*
import io.ktor.server.plugins.swagger.*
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
            call.respond(HttpStatusCode.OK, call.t(Msg.Welcome))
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
            lockLogRoutes()
        }
    }
}