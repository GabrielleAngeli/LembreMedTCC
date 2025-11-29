package br.ifsp.lembremed.medicationdetails.data.model

data class MedicationAlarm(
    val id: String = "",
    val medicationId: String = "",
    val userId: String = "",
    val hour: Int = 0,
    val minute: Int = 0,
    val am: Boolean = true,
    val days: String = "",
    val dose: Int = 1,
    val inProgress: Boolean = true
)
