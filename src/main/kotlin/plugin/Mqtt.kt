package id.minion.plugin

import id.minion.domain.usecase.StartLockMessagingUseCase
import io.ktor.server.application.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.ktor.ext.inject

/**
 * Configures the MQTT messaging system integration.
 *
 * This function initializes the {@link StartLockMessagingUseCase} and launches
 * its execution within the application's coroutine scope. This use case is responsible
 * for listening to all real-time events (logs, state updates, OTP requests, pairing completions)
 * and orchestrating the corresponding business logic.
 */
fun Application.configureMqtt() {
    val startLockMessaging: StartLockMessagingUseCase by inject()
    val appScope: CoroutineScope by inject()
    appScope.launch {
        startLockMessaging.execute()
    }
}