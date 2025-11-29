package br.ifsp.lembremed.medicationfrequency.domain.usecase

import br.ifsp.lembred.core.database.entities.MedicationAlarmEntity
import br.ifsp.lembremed.medicationfrequency.domain.repository.MedicationAlarmRepository

class GetLocalAlarmsUseCase(private val repository: MedicationAlarmRepository) {
    suspend operator fun invoke(medicationId: String): List<MedicationAlarmEntity> {
        return repository.getAlarms(medicationId)
    }
}