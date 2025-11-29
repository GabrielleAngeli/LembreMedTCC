package br.ifsp.lembremed.medicationsearch.domain.usecase

import br.ifsp.lembremed.medicationsearch.data.datasource.MedicationRemoteDataSource

class CreateMedicationHistoryFromStartDateUseCase(
    private val medicationRemoteDataSource: MedicationRemoteDataSource
) {
    suspend operator fun invoke(
        userId: String,
        medicationId: String,
        alarmId: String,
        scheduledTime: String,
        startDateMillis: Long,
        daysOfWeek: List<String>
    ) {
        medicationRemoteDataSource.createMedicationHistoryFromStartDate(
            userId = userId,
            medicationId = medicationId,
            alarmId = alarmId,
            scheduledTime = scheduledTime,
            startDateMillis = startDateMillis,
            daysOfWeek = daysOfWeek
        )
    }
}

