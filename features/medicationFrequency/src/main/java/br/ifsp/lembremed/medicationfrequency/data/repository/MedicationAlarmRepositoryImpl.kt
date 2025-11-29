package br.ifsp.lembremed.medicationfrequency.data.repository

import br.ifsp.lembred.core.database.daos.MedicationAlarmDao
import br.ifsp.lembred.core.database.entities.MedicationAlarmEntity
import br.ifsp.lembremed.medicationfrequency.domain.repository.MedicationAlarmRepository

class MedicationAlarmRepositoryImpl(
    private val dao: MedicationAlarmDao
) : MedicationAlarmRepository {
    override suspend fun saveAlarm(alarm: MedicationAlarmEntity): Long = dao.insert(alarm)
    override suspend fun getAlarms(medicationId: String) = dao.getAlarmsByMedication(medicationId)
    override suspend fun deleteAlarms(medicationId: String): Int = dao.deleteAlarmsByMedication(medicationId)
}