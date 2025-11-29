package br.ifsp.lembremed.features.progress.domain.model

data class MedicationProgress(
    val medicationId: String,
    val medicationName: String,
    val medicationTimes: List<String>,
    val compartmentId: String?,
    val dailyHistory: Map<String, List<DayStatus>> = emptyMap() // Data como chave (yyyy-MM-dd) e lista de status para cada horário
)

data class DayStatus(
    val time: String,
    val status: String, // "Taken", "Missed", "Pending"
    val alarmId: String
)
