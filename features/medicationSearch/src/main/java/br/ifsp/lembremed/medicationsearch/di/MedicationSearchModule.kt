package br.ifsp.lembremed.medicationsearch.di

import br.ifsp.lembred.core.database.daos.MedicationAlarmDao
import br.ifsp.lembred.core.database.daos.MedicationCompartmentDao
import br.ifsp.lembremed.medicationsearch.data.datasource.MedicationSearchRemoteDataSource
import br.ifsp.lembremed.medicationsearch.data.repository.MedicationRepositoryImpl
import br.ifsp.lembremed.medicationsearch.domain.repository.MedicationRepository
import br.ifsp.lembremed.medicationsearch.domain.usecase.DeleteIncompleteMedicationDataUseCase
import br.ifsp.lembremed.medicationsearch.domain.usecase.SearchMedicationUseCase
import br.ifsp.lembremed.medicationsearch.presentation.viewmodel.MedicationSearchViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val medicationSearchModule = module {

    single<MedicationRepository> { MedicationRepositoryImpl(get(), get(), get()) }

    single { SearchMedicationUseCase(get()) }

    single { MedicationSearchRemoteDataSource(get()) }

    viewModel { MedicationSearchViewModel(get(), get()) }

    single {
        DeleteIncompleteMedicationDataUseCase(get() )
    }
}

