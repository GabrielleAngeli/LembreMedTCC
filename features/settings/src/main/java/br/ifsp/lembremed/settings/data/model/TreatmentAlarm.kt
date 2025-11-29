package br.ifsp.lembremed.settings.data.model

data class TreatmentAlarm(
    val id: String,
    val medicationId: String,
    val userId: String,
    val am: Boolean,
    val days: String,
    val dose: Int,
    val hour: Int,
    val minute: Int,
    val medicationName: String = ""
)
