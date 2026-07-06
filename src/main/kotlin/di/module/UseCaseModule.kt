package id.minion.di.module

import id.minion.domain.usecase.*
import org.koin.dsl.module

val useCaseModule = module {
    factory { GetAllUsersUseCase(repository = get()) }
    factory { GetUserByIdUseCase(repository = get()) }
    factory { CreateUserUseCase(repository = get()) }
    factory { UpdateUserUseCase(repository = get()) }
    factory { DeleteUserUseCase(repository = get()) }

    factory { GetAllUserLogUseCase(repository = get()) }
    factory { GetUserLogByIdUseCase(repository = get()) }
    factory { CreateUserLogUseCase(repository = get()) }
    factory { DeleteUserLogUseCase(repository = get()) }
}