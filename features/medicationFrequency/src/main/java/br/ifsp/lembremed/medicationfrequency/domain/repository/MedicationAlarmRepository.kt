package br.ifsp.lembremed.medicationfrequency.domain.repository

import br.ifsp.lembred.core.database.entities.MedicationAlarmEntity

interface MedicationAlarmRepository {
    suspend fun saveAlarm(alarm: MedicationAlarmEntity): Long
    suspend fun getAlarms(medicationId: String): List<MedicationAlarmEntity>
    suspend fun deleteAlarms(medicationId: String): Int
}