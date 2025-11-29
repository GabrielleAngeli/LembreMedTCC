package br.ifsp.lembremed.profile.di

import br.ifsp.lembremed.profile.data.datasource.ProfileDataSource
import br.ifsp.lembremed.profile.data.repository.ProfileRepositoryImpl
import br.ifsp.lembremed.profile.domain.repository.ProfileRepository
import br.ifsp.lembremed.profile.domain.usecase.GetUserDataUseCase
import br.ifsp.lembremed.profile.domain.usecase.UpdateNameUseCase
import br.ifsp.lembremed.profile.domain.usecase.UpdatePasswordUseCase
import br.ifsp.lembremed.profile.presentation.viewmodel.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val profileModule = module {
    // Firebase dependencies
    single { FirebaseFirestore.getInstance() }
    single { FirebaseAuth.getInstance() }

    // Data layer
    single { ProfileDataSource(get(), get()) }
    single<ProfileRepository> { ProfileRepositoryImpl(get()) }

    // Use cases
    single { UpdateNameUseCase(get()) }
    single { UpdatePasswordUseCase(get()) }
    single { GetUserDataUseCase(get()) }

    // ViewModel
    viewModel {
        ProfileViewModel(
            updateNameUseCase = get(),
            updatePasswordUseCase = get(),
            getUserDataUseCase = get()
        )
    }
}
