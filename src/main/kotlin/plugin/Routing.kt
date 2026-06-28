package id.minion.plugin

import id.minion.constant.AppConstants
import id.minion.presentation.routes.userRoutes
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.*

/**
 * Extension function on Ktor's Application to configure the application routing.
 *
 * This function sets up the main routing structure, including health checks,
 * the root endpoint, and delegates API routing to specific modules (like {@link UserRoutes}).
 */
fun Application.configureRouting() {
    routing {
        // DIAGNOSTIC 1: Print Ktor's internal routing tree to the console
        println("=== KTOR ROUTING TREE START ===")
        println(this.toString())
        println("=== KTOR ROUTING TREE END ===")

        get("/") {
            // DIAGNOSTIC 2: See if Ktor even enters this block
            println("=== HIT ROOT ROUTE HANDLER ===")
            call.respond(HttpStatusCode.OK, "Welcome to Minion API")
        }
        get("/health") {
            // DIAGNOSTIC 2: See if Ktor even enters this block
            println("=== HIT HEALTH ROUTE HANDLER ===")
            call.respondText("OK")
        }
        route(AppConstants.Route.API_PREFIX) {
            userRoutes()
        }
    }
}