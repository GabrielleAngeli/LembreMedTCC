package br.ifsp.lembremed.medicationdetails.di

import br.ifsp.lembremed.medicationdetails.data.datasource.MedicationDetailsRemoteDataSource
import br.ifsp.lembremed.medicationdetails.data.repository.MedicationDetailsRepositoryImpl
import br.ifsp.lembremed.medicationdetails.domain.repository.MedicationDetailsRepository
import br.ifsp.lembremed.medicationdetails.domain.usecase.DeleteMedicationUseCase
import br.ifsp.lembremed.medicationdetails.domain.usecase.GetMedicationAlarmsUseCase
import br.ifsp.lembremed.medicationdetails.domain.usecase.GetMedicationDetailsUseCase
import br.ifsp.lembremed.medicationdetails.domain.usecase.UpdateMedicationAllDataUseCase
import br.ifsp.lembremed.medicationdetails.presentation.viewmodel.MedicationDetailsViewModel
import br.ifsp.lembremed.medicationdetails.presentation.viewmodel.MedicationProgramViewModel
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val medicationDetailsModule = module {
    // DataSource
    single { FirebaseFirestore.getInstance() }
    single { MedicationDetailsRemoteDataSource(get()) }

    // Repository
    single<MedicationDetailsRepository> { MedicationDetailsRepositoryImpl(get()) }

    // Use Cases
    factory { GetMedicationDetailsUseCase(get()) }
    factory { DeleteMedicationUseCase(get()) }
    factory { GetMedicationAlarmsUseCase(get()) }
    factory { UpdateMedicationAllDataUseCase(get()) }

    // ViewModel
    viewModel { MedicationDetailsViewModel(get(), get(),get()) }
    viewModel { MedicationProgramViewModel(
        getMedicationDetailsUseCase = get(),
        getMedicationAlarmsUseCase = get(),
        updateMedicationAllDataUseCase = get()
    ) }
}
