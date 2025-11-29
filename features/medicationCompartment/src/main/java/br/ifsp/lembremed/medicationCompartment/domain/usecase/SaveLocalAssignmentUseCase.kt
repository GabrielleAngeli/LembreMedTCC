package br.ifsp.lembremed.medicationCompartment.domain.usecase

import br.ifsp.lembred.core.database.entities.MedicationCompartmentAssignmentEntity
import br.ifsp.lembremed.medicationCompartment.domain.repository.LocalMedicationCompartmentRepository

class SaveLocalAssignmentUseCase(
    private val repository: LocalMedicationCompartmentRepository
) {
    suspend operator fun invoke(assignment: MedicationCompartmentAssignmentEntity) {
        repository.saveLocalAssignment(assignment)
    }
}

class GetLocalAssignmentsUseCase(
    private val repository: LocalMedicationCompartmentRepository
) {
    suspend operator fun invoke(): List<MedicationCompartmentAssignmentEntity> {
        return repository.getLocalAssignments()
    }
}

class ClearLocalAssignmentsUseCase(
    private val repository: LocalMedicationCompartmentRepository
) {
    suspend operator fun invoke() {
        repository.clearLocalAssignments()
    }
}