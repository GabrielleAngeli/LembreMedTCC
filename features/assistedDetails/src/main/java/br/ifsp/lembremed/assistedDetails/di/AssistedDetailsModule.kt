package br.ifsp.lembremed.assistedDetails.di

import br.ifsp.lembremed.assistedDetails.data.datasource.AssistedDetailsRemoteDataSource
import br.ifsp.lembremed.assistedDetails.data.repository.AssistedDetailsRepositoryImpl
import br.ifsp.lembremed.assistedDetails.domain.repository.AssistedDetailsRepository
import br.ifsp.lembremed.assistedDetails.domain.usecase.AssistedDetailsUseCase
import br.ifsp.lembremed.assistedDetails.presentation.viewmodel.AssistedDetailsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val assistedDetailsModule = module {
    single { AssistedDetailsRemoteDataSource(get()) }
    single<AssistedDetailsRepository> { AssistedDetailsRepositoryImpl(get()) }
    single { AssistedDetailsUseCase(get()) }

    viewModel { AssistedDetailsViewModel(get()) }
}