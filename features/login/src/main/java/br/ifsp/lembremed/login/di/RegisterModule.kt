package br.ifsp.lembremed.login.di

import br.ifsp.lembremed.login.data.datasource.RegisterRemoteDataSource
import br.ifsp.lembremed.login.data.repository.RegisterRepositoryImpl
import br.ifsp.lembremed.login.domain.repository.RegisterRepository
import br.ifsp.lembremed.login.domain.usecase.RegisterUserUseCase
import br.ifsp.lembremed.login.presentation.viewmodel.RegisterViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val registerModule = module {
    single { FirebaseFirestore.getInstance() }
    single { FirebaseAuth.getInstance() }

    single { RegisterRemoteDataSource(get(), get()) }

    single<RegisterRepository> { RegisterRepositoryImpl(get()) }

    single { RegisterUserUseCase(get()) }

    viewModel { RegisterViewModel(get()) }
}
