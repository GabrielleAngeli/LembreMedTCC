package br.ifsp.lembremed.medicationsearch.di

import br.ifsp.lembremed.medicationsearch.data.datasource.MedicationRemoteDataSource
import br.ifsp.lembremed.medicationsearch.data.repository.MedicationStockReminderRepositoryImpl
import br.ifsp.lembremed.medicationsearch.domain.repository.MedicationStockReminderRepository
import br.ifsp.lembremed.medicationsearch.domain.usecase.CreateMedicationHistoryFromStartDateUseCase
import br.ifsp.lembremed.medicationsearch.domain.usecase.CreateMedicationHistoryUseCase
import br.ifsp.lembremed.medicationsearch.domain.usecase.SaveStockReminderUseCase
import br.ifsp.lembremed.medicationsearch.domain.usecase.SyncMedicationDataUseCase
import br.ifsp.lembremed.medicationsearch.presentation.viewmodel.StockReminderViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val stockReminderModule = module {

    viewModel {
        StockReminderViewModel(
            syncMedicationDataUseCase = get(),
            saveStockReminderUseCase = get(),
            createMedicationHistoryUseCase = get(),
            createMedicationHistoryFromStartDateUseCase = get()
        )
    }
    single<MedicationStockReminderRepository> { MedicationStockReminderRepositoryImpl(get()) }

    factory { SyncMedicationDataUseCase(get(), get(), get(), get()) }
    factory { SaveStockReminderUseCase(get())}
    factory { CreateMedicationHistoryUseCase(get()) }
    factory { CreateMedicationHistoryFromStartDateUseCase(get()) }
    single { MedicationRemoteDataSource(get()) }
}
