package br.ifsp.lembremed.dispenserconfig.di

import br.ifsp.lembremed.dispenserconfig.data.repository.BluetoothManager
import br.ifsp.lembremed.dispenserconfig.domain.repository.MedicationRepository
import br.ifsp.lembremed.dispenserconfig.presentation.viewmodel.DispenserConfigViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val dispenserConfigModule = module {
    single { BluetoothManager(androidContext()) }
    single { MedicationRepository() }
    viewModel { DispenserConfigViewModel(get<BluetoothManager>(), get<MedicationRepository>()) }
}
