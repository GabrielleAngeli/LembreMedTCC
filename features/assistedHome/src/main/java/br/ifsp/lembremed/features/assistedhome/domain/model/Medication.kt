package br.ifsp.lembremed.features.assistedhome.domain.model

import org.threeten.bp.LocalDate

data class Medication(
    val id: String,
    val name: String,
    val time: String,
    val date: LocalDate,
    val dosage: String,
    val instructions: String,
    val takenToday: Boolean = false,
    val alarmId: String = "",
    val status: MedicationStatus = MedicationStatus.PENDING,
    val stockQuantity: Int = 0,
    val compartmentId: String? = null
)

enum class MedicationStatus {
    PENDING,
    MISSED,
    TAKEN
}
