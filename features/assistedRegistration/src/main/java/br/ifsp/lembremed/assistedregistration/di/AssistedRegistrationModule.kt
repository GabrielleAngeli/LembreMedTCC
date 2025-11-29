package br.ifsp.lembremed.assistedregistration.di

import br.ifsp.lembremed.assistedregistration.data.datasource.AssistedAuthDataSource
import br.ifsp.lembremed.assistedregistration.data.datasource.AssistedDataSource
import br.ifsp.lembremed.assistedregistration.data.repository.AssistedFirebaseAuthRepositoryImpl
import br.ifsp.lembremed.assistedregistration.util.ResourceProvider
import br.ifsp.lembremed.assistedregistration.util.ResourceProviderImpl
import br.ifsp.lembremed.assistedregistration.domain.repository.AssistedRegistrationRepository
import br.ifsp.lembremed.assistedregistration.domain.usecase.RegisterAssistedUseCase
import br.ifsp.lembremed.assistedregistration.presentation.viewmodel.AssistedRegistrationViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val assistedRegistrationModule = module {
    // Utils
    single<ResourceProvider> { ResourceProviderImpl(get()) }

    // Firebase
    single { FirebaseFirestore.getInstance() }
    single { FirebaseAuth.getInstance() }

    // Data Source
    single { AssistedDataSource() }
    single { AssistedAuthDataSource(get(), get()) }

    // Repository
    single<AssistedRegistrationRepository> { AssistedFirebaseAuthRepositoryImpl(get()) }

    // Use Case
    factory { RegisterAssistedUseCase(get()) }

    // ViewModel
    viewModel { AssistedRegistrationViewModel(get(), get()) }
}