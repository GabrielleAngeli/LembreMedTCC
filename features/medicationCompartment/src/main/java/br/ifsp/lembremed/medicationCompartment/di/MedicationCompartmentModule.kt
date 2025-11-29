package br.ifsp.lembremed.medicationCompartment.di

import br.ifsp.lembremed.medicationCompartment.data.datasource.CompartmentRemoteDataSource
import br.ifsp.lembremed.medicationCompartment.data.repository.LocalMedicationCompartmentRepositoryImpl
import br.ifsp.lembremed.medicationCompartment.domain.repository.LocalMedicationCompartmentRepository
import br.ifsp.lembremed.medicationCompartment.domain.usecase.ClearLocalAssignmentsUseCase
import br.ifsp.lembremed.medicationCompartment.domain.usecase.DeleteAssignmentUseCase
import br.ifsp.lembremed.medicationCompartment.domain.usecase.GetLocalAssignmentsUseCase
import br.ifsp.lembremed.medicationCompartment.domain.usecase.SaveLocalAssignmentUseCase
import br.ifsp.lembremed.medicationCompartment.presentation.viewmodel.MedicationCompartmentViewModel
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


val medicationCompartmentModule = module {

    single { CompartmentRemoteDataSource(FirebaseFirestore.getInstance()) }

    single<LocalMedicationCompartmentRepository> {
        LocalMedicationCompartmentRepositoryImpl(get())
    }

    single { SaveLocalAssignmentUseCase(get()) }
    single { GetLocalAssignmentsUseCase(get()) }
    single { ClearLocalAssignmentsUseCase(get()) }
    single { DeleteAssignmentUseCase(get()) }

    viewModel {
        MedicationCompartmentViewModel(
            saveLocalUseCase = get(),
            getLocalUseCase = get(),
            clearLocalUseCase = get(),
            deleteAssignmentUseCase = get(),
            remoteDataSource = get()
        )
    }
}
