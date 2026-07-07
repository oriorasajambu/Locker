package id.minion.di.module

import id.minion.domain.usecase.*
import org.koin.dsl.module

val useCaseModule = module {
    factory { SignUpUseCase(repository = get(), passwordHasher = get()) }
    factory { LoginUseCase(repository = get(), passwordHasher = get()) }
    factory { LogoutUseCase(repository = get()) }

    factory { GetAllUsersUseCase(repository = get()) }
    factory { GetUserByIdUseCase(repository = get()) }
    factory { UpdateUserUseCase(repository = get(), passwordHasher = get()) }
    factory { DeleteUserUseCase(repository = get()) }

    factory { GetAllUserLogUseCase(repository = get()) }
    factory { GetUserLogByIdUseCase(repository = get()) }
    factory { CreateUserLogUseCase(repository = get()) }
    factory { DeleteUserLogUseCase(repository = get()) }

    factory { StartLockMessagingUseCase(repository = get(), otpRepository = get()) }
    single { SendLockCommandUseCase(repository = get()) }
}