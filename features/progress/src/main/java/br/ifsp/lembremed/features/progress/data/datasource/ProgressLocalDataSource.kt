package br.ifsp.lembremed.features.progress.data.datasource

import br.ifsp.lembremed.features.progress.domain.model.MedicationProgress
import kotlinx.coroutines.flow.Flow

interface ProgressLocalDataSource {
    suspend fun getProgressFromLocal(): Flow<List<MedicationProgress>>
    suspend fun saveProgressDataFromFirebase(
        medicationDocs: List<Map<String, Any>>,
        medicationNames: Map<String, String>,
        historyDataByMedication: Map<String, List<Map<String, Any>>>
    )
}
