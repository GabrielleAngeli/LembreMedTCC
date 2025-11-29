package br.ifsp.lembremed.features.assistedhome.data.datasource

import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import kotlinx.coroutines.flow.Flow

interface AssistedHomeRemoteDataSource {
    suspend fun getMedicationsForAssisted(): Flow<List<Medication>>
    suspend fun getMedicationsRawData(): Pair<List<Map<String, Any>>, Map<String, String>>
    suspend fun getMedicationHistory(userId: String, medicationIds: List<String>, dates: List<String>): List<Map<String, Any>>
    suspend fun getAllMedicationHistory(userId: String, medicationIds: List<String>): List<Map<String, Any>>
}
