package br.ifsp.lembremed.medicationsearch.domain.usecase

import br.ifsp.lembremed.medicationsearch.data.datasource.MedicationRemoteDataSource

class CreateMedicationHistoryUseCase(
    private val medicationRemoteDataSource: MedicationRemoteDataSource
) {
    suspend operator fun invoke(
        userId: String,
        medicationId: String,
        alarmId: String,
        scheduledTime: String
    ) {
        medicationRemoteDataSource.createMedicationHistoryForToday(
            userId = userId,
            medicationId = medicationId,
            alarmId = alarmId,
            scheduledTime = scheduledTime
        )
    }
}
