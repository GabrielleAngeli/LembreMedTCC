package br.ifsp.lembremed.features.assistedhome.domain.usecase

import br.ifsp.lembremed.features.assistedhome.domain.repository.AssistedHomeRepository

class UpdateMedicationStatusUseCase(
    private val repository: AssistedHomeRepository
) {
    suspend operator fun invoke(
        medicationId: String,
        date: String,
        alarmId: String,
        status: String,
        scheduledTime: String,
        takenTime: java.time.LocalDateTime? = null,
        dose: Int = 1
    ) {
        repository.updateMedicationStatus(
            medicationId = medicationId,
            date = date,
            alarmId = alarmId,
            status = status,
            scheduledTime = scheduledTime,
            takenTime = takenTime,
            dose = dose
        )
    }
}
