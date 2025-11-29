package br.ifsp.lembred.core.repository

import br.ifsp.lembred.core.database.daos.MedicationDao
import br.ifsp.lembred.core.database.entities.MedicationEntity
import kotlinx.coroutines.flow.Flow

class MedicationRepositoryImpl(
    private val medicationDao: MedicationDao
) : MedicationRepository {
    override fun getAllMedications(): Flow<List<MedicationEntity>> {
        return medicationDao.getAllMedications()
    }

    override suspend fun getMedicationById(id: String): MedicationEntity? {
        return medicationDao.getMedicationById(id)
    }

    override suspend fun saveMedications(medications: List<MedicationEntity>) {
        medicationDao.insertMedications(medications)
    }

    override suspend fun saveMedication(medication: MedicationEntity) {
        medicationDao.insertMedication(medication)
    }

    override suspend fun deleteMedication(id: String) {
        medicationDao.deleteMedication(id)
    }

    override suspend fun deleteAllMedications() {
        medicationDao.deleteAllMedications()
    }
}
