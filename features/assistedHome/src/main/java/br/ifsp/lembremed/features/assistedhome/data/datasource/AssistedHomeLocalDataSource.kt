package br.ifsp.lembremed.features.assistedhome.data.datasource

import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import kotlinx.coroutines.flow.Flow

interface AssistedHomeLocalDataSource {
    suspend fun getUserName(): Flow<String>
    suspend fun saveMedications(medications: List<Medication>)
    suspend fun getMedicationsFromLocal(): Flow<List<Medication>>
    suspend fun saveMedicationsFromFirebase(
        medicationDocs: List<Map<String, Any>>,
        medicationNames: Map<String, String>,
        historyData: List<Map<String, Any>> = emptyList()
    )
    suspend fun updateMedicationStatusOffline(
        medicationId: String,
        date: String,
        alarmId: String,
        status: String,
        scheduledTime: String,
        takenTime: java.time.LocalDateTime?,
        dose: Int = 1
    )
}
