package br.ifsp.lembred.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_alarms")
data class MedicationAlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val medicationId: String,
    val firebaseAlarmId: String? = null,  // ID do alarme no Firebase (nullable para compatibilidade)
    val hour: Int,
    val minute: Int,
    val isAM: Boolean,
    val days: String,
    val dose: Int = 1,
    val isInProgress: Boolean = true
)