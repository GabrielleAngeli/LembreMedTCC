package br.ifsp.lembremed.medicationfrequency.di

import br.ifsp.lembremed.medicationfrequency.data.repository.MedicationAlarmRepositoryImpl
import br.ifsp.lembremed.medicationfrequency.domain.repository.MedicationAlarmRepository
import br.ifsp.lembremed.medicationfrequency.domain.usecase.GetLocalAlarmsUseCase
import br.ifsp.lembremed.medicationfrequency.domain.usecase.SaveLocalAlarmUseCase
import br.ifsp.lembremed.medicationfrequency.presentation.viewmodel.MedicationAlarmViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val medicationAlarmModule = module {
    single<MedicationAlarmRepository> { MedicationAlarmRepositoryImpl(get()) }

    factory { SaveLocalAlarmUseCase(get()) }
    factory { GetLocalAlarmsUseCase(get()) }

    viewModel { MedicationAlarmViewModel(get(), get()) }

}
