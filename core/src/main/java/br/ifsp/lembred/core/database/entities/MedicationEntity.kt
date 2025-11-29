package br.ifsp.lembred.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val compartmentId: String? = null,
    val compartmentInProgress: Boolean = true,
    val stockEnabled: Boolean = false,
    val stockQuantity: Int = 0,
    val stockThreshold: Int = 0,
    val stockInProgress: Boolean = true,
    val userId: String,
    val lastUpdate: Long = System.currentTimeMillis()
)
