package br.ifsp.lembremed.welcome.di

import br.ifsp.lembremed.welcome.presentation.viewmodel.SplashViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val welcomeModule = module {
    viewModel { SplashViewModel(get()) }
}
