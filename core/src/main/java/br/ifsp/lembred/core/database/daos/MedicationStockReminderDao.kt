package br.ifsp.lembred.core.database.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.ifsp.lembred.core.database.entities.MedicationStockReminderEntity

@Dao
interface MedicationStockReminderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(stockReminder: MedicationStockReminderEntity): Long

    @Query("SELECT * FROM medication_stock_reminder WHERE isInProgress = 1")
    fun getPending(): List<MedicationStockReminderEntity>

    @Query("""
        SELECT * FROM medication_stock_reminder
        WHERE isInProgress = 1 AND medicationId = :medicationId
        LIMIT 1
    """)
    fun getPendingByMedication(medicationId: String): MedicationStockReminderEntity?

    @Query("UPDATE medication_stock_reminder SET isInProgress = 0 WHERE id IN (:ids)")
    fun markAsSynced(ids: List<Int>): Int

    @Query("DELETE FROM medication_stock_reminder WHERE medicationId = :medicationId AND userId = :userId")
    fun deleteStockReminderByMedicationAndUser(medicationId: String, userId: String): Int

    @Query("DELETE FROM medication_stock_reminder")
    fun deleteAllStockReminders(): Int
}