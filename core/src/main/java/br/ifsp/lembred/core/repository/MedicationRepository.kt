package br.ifsp.lembred.core.repository

import br.ifsp.lembred.core.database.entities.MedicationEntity
import kotlinx.coroutines.flow.Flow

interface MedicationRepository {
    fun getAllMedications(): Flow<List<MedicationEntity>>
    suspend fun getMedicationById(id: String): MedicationEntity?
    suspend fun saveMedications(medications: List<MedicationEntity>)
    suspend fun saveMedication(medication: MedicationEntity)
    suspend fun deleteMedication(id: String)
    suspend fun deleteAllMedications()
}
