package br.ifsp.lembremed.features.assistedprogressdetails.di

import br.ifsp.lembred.core.database.AppDatabase
import br.ifsp.lembremed.features.assistedprogressdetails.data.datasource.MedicationHistoryDataSource
import br.ifsp.lembremed.features.assistedprogressdetails.data.repository.MedicationHistoryRepository
import br.ifsp.lembremed.features.assistedprogressdetails.presentation.viewmodel.AssistedProgressDetailsViewModel
import org.koin.dsl.module

val assistedProgressDetailsModule = module {
    single {
        MedicationHistoryDataSource(
            medicationHistoryDao = get<AppDatabase>().medicationHistoryDao(),
            medicationAlarmDao = get<AppDatabase>().medicationAlarmDao(),
            firestore = get(),
            auth = get()
        )
    }

    single {
        MedicationHistoryRepository(
            dataSource = get(),
            database = get(),
            auth = get(),
            firestore = get()
        )
    }

    factory { AssistedProgressDetailsViewModel(get()) }
}
