package fr.solutions.sodalite.stickerprinter.di

import fr.solutions.sodalite.stickerprinter.data.datasource.local.AuthLocalDataSource
import fr.solutions.sodalite.stickerprinter.data.datasource.nfc.NfcDataSource
import fr.solutions.sodalite.stickerprinter.data.datasource.remote.WebSocketDataSource
import fr.solutions.sodalite.stickerprinter.data.repository.AuthRepositoryImpl
import fr.solutions.sodalite.stickerprinter.data.repository.NfcRepositoryImpl
import fr.solutions.sodalite.stickerprinter.data.repository.TagDataRepositoryImpl
import fr.solutions.sodalite.stickerprinter.domain.repository.AuthRepository
import fr.solutions.sodalite.stickerprinter.domain.repository.NfcRepository
import fr.solutions.sodalite.stickerprinter.domain.repository.TagDataRepository
import fr.solutions.sodalite.stickerprinter.domain.usecase.FetchTagDataUseCase
import fr.solutions.sodalite.stickerprinter.domain.usecase.LoginUseCase
import fr.solutions.sodalite.stickerprinter.domain.usecase.ReadNfcTagUseCase
import fr.solutions.sodalite.stickerprinter.presentation.viewmodel.AuthViewModel
import fr.solutions.sodalite.stickerprinter.presentation.viewmodel.NfcViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

/** Provides all data-layer singletons. */
val dataModule: Module = module {
    single { createHttpClient() }
    single { NfcDataSource() }
    single { WebSocketDataSource(httpClient = get()) }
    single { AuthLocalDataSource() }
    single { NfcRepositoryImpl(nfcDataSource = get()) } bind NfcRepository::class
    single { TagDataRepositoryImpl(webSocketDataSource = get()) } bind TagDataRepository::class
    single { AuthRepositoryImpl(localDataSource = get()) } bind AuthRepository::class
}

/** Provides all domain-layer use cases. */
val domainModule: Module = module {
    factory { LoginUseCase(authRepository = get()) }
    factory { ReadNfcTagUseCase(nfcRepository = get()) }
    factory { FetchTagDataUseCase(tagDataRepository = get()) }
}

/** Provides all presentation-layer ViewModels. */
val presentationModule: Module = module {
    viewModelOf(::AuthViewModel)
    viewModelOf(::NfcViewModel)
}

/** Aggregated list of all Koin modules for the application. */
val appModules: List<Module> = listOf(dataModule, domainModule, presentationModule)
