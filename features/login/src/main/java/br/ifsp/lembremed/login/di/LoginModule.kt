package br.ifsp.lembremed.login.di

import br.ifsp.lembremed.login.data.datasource.LoginDataSource
import br.ifsp.lembremed.login.data.repository.LoginRepositoryImpl
import br.ifsp.lembremed.login.domain.repository.LoginRepository
import br.ifsp.lembremed.login.domain.usecase.LoginAssistedUseCase
import br.ifsp.lembremed.login.domain.usecase.LoginUseCase
import br.ifsp.lembremed.login.domain.usecase.ResetPasswordUseCase
import br.ifsp.lembremed.login.presentation.viewmodel.LoginViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val loginModule = module {
    // Firebase dependencies
    single { FirebaseFirestore.getInstance() }
    single { FirebaseAuth.getInstance() }

    // Data layer
    single { LoginDataSource(get(), get()) }
    single<LoginRepository> { LoginRepositoryImpl(get()) }

    // Use cases
    single { LoginUseCase(get()) }
    single { LoginAssistedUseCase(get()) }
    single { ResetPasswordUseCase(get()) }

    // ViewModel
    viewModel { LoginViewModel(
        loginUseCase = get(),
        loginAssistedUseCase = get(),
        sessionManager = get(),
        resetPasswordUseCase = get()
    ) }
}
