package br.ifsp.lembremed.features.assistedhome.di

import br.ifsp.lembremed.features.assistedhome.data.datasource.AssistedHomeLocalDataSource
import br.ifsp.lembremed.features.assistedhome.data.datasource.AssistedHomeLocalDataSourceImpl
import br.ifsp.lembremed.features.assistedhome.data.datasource.AssistedHomeRemoteDataSource
import br.ifsp.lembremed.features.assistedhome.data.datasource.AssistedHomeRemoteDataSourceImpl
import br.ifsp.lembremed.features.assistedhome.data.repository.AssistedHomeRepositoryImpl
import br.ifsp.lembremed.features.assistedhome.data.repository.MedicationHistoryRepository
import br.ifsp.lembremed.features.assistedhome.domain.repository.AssistedHomeRepository
import br.ifsp.lembremed.features.assistedhome.domain.usecase.GetAssistedMedicationsUseCase
import br.ifsp.lembremed.features.assistedhome.domain.usecase.GetUserNameUseCase
import br.ifsp.lembremed.features.assistedhome.domain.usecase.UpdateMedicationStatusUseCase
import br.ifsp.lembremed.features.assistedhome.presentation.viewmodel.AssistedHomeViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val assistedHomeModule = module {
    // DataSources
    single<AssistedHomeRemoteDataSource> {
        AssistedHomeRemoteDataSourceImpl(
            firestore = get(),
            auth = get()
        )
    }

    single<AssistedHomeLocalDataSource> {
        AssistedHomeLocalDataSourceImpl(
            firestore = get(),
            auth = get(),
            database = get()
        )
    }

    // Repositories
    single<AssistedHomeRepository> {
        AssistedHomeRepositoryImpl(
            remoteDataSource = get(),
            localDataSource = get(),
            database = get(),
            firestore = get(),
            auth = get()
        )
    }

    single {
        MedicationHistoryRepository(
            firestore = get(),
            auth = get()
        )
    }

    // UseCases
    factory {
        GetAssistedMedicationsUseCase(
            repository = get()
        )
    }

    factory {
        GetUserNameUseCase(
            repository = get()
        )
    }

    factory {
        UpdateMedicationStatusUseCase(
            repository = get()
        )
    }

    // ViewModel
    viewModel {
        AssistedHomeViewModel(
            getUserNameUseCase = get(),
            getAssistedMedicationsUseCase = get(),
            medicationHistoryRepository = get(),
            updateMedicationStatusUseCase = get()
        )
    }
}
