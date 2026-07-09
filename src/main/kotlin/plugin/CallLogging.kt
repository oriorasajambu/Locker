package id.minion.plugin

import io.ktor.server.application.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.request.*
import org.slf4j.event.Level

/**
 * Extension function on Ktor's Application to configure Call Logging.
 *
 * This function installs the CallLogging plugin to log details about incoming
 * requests and outgoing responses. It is configured to log at the INFO level
 * and formats the log message to include the HTTP method, request path, and
 * response status code.
 */
fun Application.configureCallLogging() {
    install(CallLogging) {
        level = Level.INFO
        format { call ->
            val method = call.request.httpMethod.value
            val path = call.request.path()
            val status = call.response.status()
            "$method $path → $status"
        }
    }
}