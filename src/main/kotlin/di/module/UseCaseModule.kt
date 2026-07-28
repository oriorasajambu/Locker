package id.minion.di.module

import id.minion.domain.usecase.*
import org.koin.dsl.module

/**
 * Koin module for providing all application use cases.
 *
 * This module defines the factory and singleton scopes for business logic components,
 * depending on various repositories and services.
 */
val useCaseModule = module {
    factory { SignUpUseCase(repository = get(), passwordHasher = get()) }
    factory { LoginUseCase(repository = get(), passwordHasher = get()) }
    factory { LogoutUseCase(repository = get()) }

    factory { GetAllUsersUseCase(repository = get()) }
    factory { GetUserByIdUseCase(repository = get()) }
    factory { UpdateUserUseCase(repository = get(), passwordHasher = get()) }
    factory { DeleteUserUseCase(repository = get()) }

    factory { InitiateDevicePairingUseCase(
        pairingRepository = get(),
        requestRepository = get(),
        messagingRepository = get()
    ) }
    factory { GetAllPairedDeviceUseCase(repository = get()) }
    factory {
        PairDeviceUseCase(
            pairingRepository = get(),
            requestRepository = get(),
            logRepository = get()
        )
    }
    factory {
        StartLockMessagingUseCase(
            repository = get(),
            devicePairRepository = get(),
            otpRepository = get(),
            logRepository = get(),
            devicePairingMessagingRepository = get(),
            pairDevice = get()
        )
    }
    single { SendLockCommandUseCase(devicePairRepository = get(), repository = get()) }
    factory { CreateOtpUseCase(repository = get(), devicePairRepository = get()) }
    factory { UpdatePinUseCase(devicePairRepository = get(), messagingRepository = get()) }
    factory { GetLockEventLogsUseCase(logRepository = get(), devicePairRepository = get()) }
}