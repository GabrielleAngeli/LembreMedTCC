package br.ifsp.lembremed.features.assistedhome.domain.repository

import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import kotlinx.coroutines.flow.Flow

interface AssistedHomeRepository {
    suspend fun getMedicationsForAssisted(): Flow<List<Medication>>
    suspend fun getUserName(): Flow<String>
    suspend fun updateMedicationStatus(
        medicationId: String,
        date: String,
        alarmId: String,
        status: String,
        scheduledTime: String,
        takenTime: java.time.LocalDateTime?,
        dose: Int = 1
    )
    suspend fun syncPendingChanges(): Boolean
}
