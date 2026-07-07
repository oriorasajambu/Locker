package id.minion.plugin

import id.minion.domain.usecase.StartLockMessagingUseCase
import io.ktor.server.application.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.ktor.ext.inject

fun Application.configureMqtt() {
    val startLockMessaging: StartLockMessagingUseCase by inject()
    val appScope: CoroutineScope by inject()
    appScope.launch {
        startLockMessaging.execute()
    }
}