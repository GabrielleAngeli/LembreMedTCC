package br.ifsp.lembremed.dispenserconfig.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MedicationSchedule(
    val compartmentNumber: Int,
    val medicationName: String,
    val scheduledTimes: List<String>,
    val days: List<String>,
    val dose: String,
    val assistedName: String,
    val assistedId: String,
)

@Serializable
data class DispenserData(
    val medications: List<MedicationSchedule>,
    val timestamp: Long = System.currentTimeMillis(),
    val tzOffsetMinutes: Int = -180
)
