package br.ifsp.lembred.core.database.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.ifsp.lembred.core.database.entities.MedicationAlarmEntity
import kotlinx.coroutines.flow.Flow

@Dao
@JvmSuppressWildcards
interface MedicationAlarmDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alarm: MedicationAlarmEntity): Long

    @Query("SELECT * FROM medication_alarms WHERE medicationId = :medicationId")
    suspend fun getAlarmsByMedication(medicationId: String): List<MedicationAlarmEntity>

    @Query("DELETE FROM medication_alarms WHERE medicationId = :medicationId")
    suspend fun deleteAlarmsByMedication(medicationId: String): Int

    @Query("DELETE FROM medication_alarms")
    suspend fun clearAll(): Int

    @Query("DELETE FROM medication_alarms WHERE isInProgress = 1")
    suspend fun deleteInProgress(): Int

    @Query("UPDATE medication_alarms SET isInProgress = 0 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>): Int

    @Query("SELECT * FROM medication_alarms WHERE isInProgress = 1")
    suspend fun getPending(): List<MedicationAlarmEntity>

    @Query("UPDATE medication_alarms SET isInProgress = 0 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>): Int

    @Query("SELECT * FROM medication_alarms WHERE medicationId = :medicationId")
    fun getAlarmsForMedication(medicationId: String): Flow<List<MedicationAlarmEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
     fun insertAlarms(alarms: List<MedicationAlarmEntity>)

    @Delete
     fun deleteAlarm(alarm: MedicationAlarmEntity)

    @Query("DELETE FROM medication_alarms WHERE medicationId = :medicationId")
     fun deleteAlarmsForMedication(medicationId: String)

    @Query("SELECT * FROM medication_alarms")
    fun getAllAlarms(): Flow<List<MedicationAlarmEntity>>
}