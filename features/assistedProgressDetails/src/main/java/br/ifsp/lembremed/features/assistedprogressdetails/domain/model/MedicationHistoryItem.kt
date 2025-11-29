package br.ifsp.lembremed.features.assistedprogressdetails.domain.model

data class MedicationHistoryItem(
    val date: String,
    val dayOfWeek: String,
    val scheduledTime: String,
    val status: String,
    val dose: Int,
    val alarmId: String,
    val takenTime: String? = null
)

data class MedicationHistoryByMonth(
    val month: String,
    val year: String,
    val items: List<MedicationHistoryItem>
)

