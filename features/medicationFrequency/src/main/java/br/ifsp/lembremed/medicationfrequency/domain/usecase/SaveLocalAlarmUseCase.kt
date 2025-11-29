package br.ifsp.lembremed.medicationfrequency.domain.usecase

import br.ifsp.lembred.core.database.entities.MedicationAlarmEntity
import br.ifsp.lembremed.medicationfrequency.domain.repository.MedicationAlarmRepository

class SaveLocalAlarmUseCase(private val repository: MedicationAlarmRepository) {
    suspend operator fun invoke(alarm: MedicationAlarmEntity) {
        repository.saveAlarm(alarm)
    }
}