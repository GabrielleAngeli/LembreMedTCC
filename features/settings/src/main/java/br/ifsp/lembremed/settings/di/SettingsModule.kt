package br.ifsp.lembremed.settings.di

import br.ifsp.lembremed.settings.data.datasource.AssistedDataSource
import br.ifsp.lembremed.settings.data.datasource.AssistedFirestoreDataSource
import br.ifsp.lembremed.settings.data.repository.AssistedRepository
import br.ifsp.lembremed.settings.data.repository.AssistedRepositoryImpl
import br.ifsp.lembremed.settings.presentation.viewmodel.SettingsViewModel
import br.ifsp.lembremed.settings.presentation.viewmodel.TreatmentsViewModel
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val settingsModule = module {
    single { FirebaseFirestore.getInstance() }

    // Data sources
    single<AssistedDataSource> { AssistedFirestoreDataSource(get()) }

    // Repositories
    single<AssistedRepository> { AssistedRepositoryImpl(get()) }

    // ViewModels
    viewModel { SettingsViewModel(get(), get()) }
    viewModel { TreatmentsViewModel(get()) }
}
