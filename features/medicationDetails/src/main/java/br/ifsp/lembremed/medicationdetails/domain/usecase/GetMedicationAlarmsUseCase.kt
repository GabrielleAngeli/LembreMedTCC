package br.ifsp.lembremed.medicationdetails.domain.usecase

import br.ifsp.lembremed.medicationdetails.data.model.MedicationAlarm
import br.ifsp.lembremed.medicationdetails.domain.repository.MedicationDetailsRepository

/**
 * Caso de uso para obter os alarmes de um medicamento específico
 */
class GetMedicationAlarmsUseCase(
    private val repository: MedicationDetailsRepository
) {
    suspend operator fun invoke(userId: String, medicationId: String): List<MedicationAlarm> {
        return repository.getMedicationAlarms(userId, medicationId)
    }
}
