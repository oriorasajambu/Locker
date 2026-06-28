package id.minion.utils

import io.ktor.server.routing.Route
import io.ktor.server.routing.application
import org.koin.ktor.plugin.koin

/**
 * Extension function on Ktor's {@link Route} to easily inject dependencies.
 *
 * This function leverages Koin to retrieve a dependency of type `T` from the
 * application context, simplifying dependency injection within route handlers.
 *
 * @param T The type of the dependency to be injected.
 * @return An instance of the requested dependency.
 */
inline fun <reified T : Any> Route.inject(): T = application.koin().get()