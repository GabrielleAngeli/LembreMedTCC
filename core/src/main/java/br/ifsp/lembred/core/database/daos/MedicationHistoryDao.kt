package br.ifsp.lembred.core.database.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.ifsp.lembred.core.database.entities.MedicationHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationHistoryDao {
    @Query("SELECT * FROM medication_history WHERE medicationId = :medicationId AND date = :date")
    fun getMedicationHistory(medicationId: String, date: String): Flow<List<MedicationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertHistory(history: MedicationHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAllHistory(histories: List<MedicationHistoryEntity>)

    // Busca todos os históricos de uma data específica (múltiplos alarmes)
    @Query("SELECT * FROM medication_history WHERE date = :date")
    fun getMedicationHistoryByDate(date: String): Flow<List<MedicationHistoryEntity>>

    // Busca histórico específico por medicamento, data e alarmId
    @Query("SELECT * FROM medication_history WHERE medicationId = :medicationId AND date = :date AND alarmId = :alarmId")
    fun getMedicationHistoryByAlarm(medicationId: String, date: String, alarmId: String): Flow<MedicationHistoryEntity?>

    @Query("DELETE FROM medication_history WHERE medicationId = :medicationId AND date = :date")
    fun deleteHistory(medicationId: String, date: String)

    // Deleta histórico específico por alarmId
    @Query("DELETE FROM medication_history WHERE medicationId = :medicationId AND date = :date AND alarmId = :alarmId")
    fun deleteHistoryByAlarm(medicationId: String, date: String, alarmId: String)

    @Query("SELECT * FROM medication_history WHERE medicationId = :medicationId ORDER BY date DESC, scheduledTime DESC")
    fun getHistoryByMedicationId(medicationId: String): List<MedicationHistoryEntity>

    @Query("DELETE FROM medication_history")
    fun deleteAllHistory(): Int
}
