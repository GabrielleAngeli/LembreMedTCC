package br.ifsp.lembremed.medicationCompartment.domain.usecase

import br.ifsp.lembremed.medicationCompartment.domain.repository.LocalMedicationCompartmentRepository

class DeleteAssignmentUseCase(
    private val repository: LocalMedicationCompartmentRepository
) {
    suspend operator fun invoke(medicationId: String, userId: String) {
        repository.deleteAssignmentByMedicationAndUser(medicationId, userId)
    }
}