package br.ifsp.lembremed.medicationdetails.domain.usecase

import br.ifsp.lembremed.medicationdetails.data.model.MedicationDetail
import br.ifsp.lembremed.medicationdetails.domain.repository.MedicationDetailsRepository

class GetMedicationDetailsUseCase(private val repository: MedicationDetailsRepository) {
    suspend operator fun invoke(userId: String, medicationId: String): MedicationDetail {
        return repository.getMedicationDetails(userId, medicationId)
    }
}
