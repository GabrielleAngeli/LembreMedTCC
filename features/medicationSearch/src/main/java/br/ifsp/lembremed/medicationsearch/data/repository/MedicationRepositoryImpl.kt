package br.ifsp.lembremed.medicationsearch.data.repository

import br.ifsp.lembred.core.database.daos.MedicationAlarmDao
import br.ifsp.lembred.core.database.daos.MedicationCompartmentDao
import br.ifsp.lembremed.medicationsearch.data.datasource.MedicationSearchRemoteDataSource
import br.ifsp.lembremed.medicationsearch.data.model.Medication
import br.ifsp.lembremed.medicationsearch.domain.repository.MedicationRepository

class MedicationRepositoryImpl(
    private val remoteDataSource: MedicationSearchRemoteDataSource,
    private val alarmDao: MedicationAlarmDao,
    private val compartmentDao: MedicationCompartmentDao
) : MedicationRepository {
    override suspend fun searchMedication(query: String): List<Medication> {
        return remoteDataSource.searchMedication(query)
    }

    override suspend fun deleteAlarms() {
        alarmDao.deleteInProgress()
        compartmentDao.deleteInProgress()
    }

}

