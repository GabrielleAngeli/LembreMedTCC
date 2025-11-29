package br.ifsp.lembred.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_stock_reminder")
data class MedicationStockReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val medicationId: String,
    val enabled: Boolean,
    val quantity: Int,
    val threshold: Int,
    val isInProgress: Boolean = true,
    val durationType: String = "sem_data", // "sem_data", "ate_data", "por_x_dias"
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long? = null,
    val durationDays: Int? = null
)