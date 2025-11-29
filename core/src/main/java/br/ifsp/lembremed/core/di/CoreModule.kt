package br.ifsp.lembremed.core.di

import br.ifsp.lembremed.core.session.SessionManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val coreModule = module {
    single { SessionManager(androidContext()) }
}
