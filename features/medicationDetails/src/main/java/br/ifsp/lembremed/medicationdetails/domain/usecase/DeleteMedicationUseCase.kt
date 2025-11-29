package br.ifsp.lembremed.medicationdetails.domain.usecase

import br.ifsp.lembremed.medicationdetails.domain.repository.MedicationDetailsRepository

class DeleteMedicationUseCase(private val repository: MedicationDetailsRepository) {
    suspend operator fun invoke(userId: String, medicationId: String): Boolean {
        return repository.deleteMedication(userId, medicationId)
    }
}
