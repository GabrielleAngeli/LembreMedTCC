package br.ifsp.lembremed.features.assistedtreatment.di

import br.ifsp.lembremed.features.assistedtreatment.data.repository.TreatmentRepositoryImpl
import br.ifsp.lembremed.features.assistedtreatment.domain.repository.TreatmentRepository
import br.ifsp.lembremed.features.assistedtreatment.presentation.viewmodel.AssistedTreatmentViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val assistedTreatmentModule = module {
    single<TreatmentRepository> { TreatmentRepositoryImpl(get(), get()) }
    viewModel { AssistedTreatmentViewModel(get()) }
}

