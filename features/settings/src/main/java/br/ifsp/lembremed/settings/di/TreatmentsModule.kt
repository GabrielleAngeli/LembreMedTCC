package br.ifsp.lembremed.settings.di

import br.ifsp.lembremed.settings.presentation.viewmodel.TreatmentsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val treatmentsModule = module {
    viewModel { TreatmentsViewModel(get()) }
}
