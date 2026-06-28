package id.minion.plugin

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import org.slf4j.event.Level

fun Application.configureCallLogging() {
    install(CallLogging) {
        level = Level.INFO
        format { call ->
            val method  = call.request.httpMethod.value
            val path    = call.request.path()
            val status  = call.response.status()
            "$method $path → $status"
        }
    }
}