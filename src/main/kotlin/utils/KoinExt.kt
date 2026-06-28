package id.minion.utils

import io.ktor.server.routing.Route
import io.ktor.server.routing.application
import org.koin.ktor.plugin.koin

inline fun <reified T : Any> Route.inject(): T = application.koin().get()