package br.ifsp.lembred.core.database.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "medication_compartment_assignments",
    indices = [
        Index(value = ["userId", "compartmentId"], unique = true),
        Index(value = ["userId", "medicationId"], unique = true)
    ]
)
data class MedicationCompartmentAssignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val medicationId: String,
    val compartmentId: String,
    val isInProgress: Boolean = true
)