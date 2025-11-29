package br.ifsp.lembremed.medicationdetails.data.model

data class MedicationDetail(
    val id: String = "",
    val name: String = "",
    val recommendations: String = "",
    val stockQuantity: Int = 0,
    val threshold: Int = 0,
    val schedules: List<MedicationSchedule> = emptyList(),
    val alarmsEnabled: Boolean = true,
    val isAm: Boolean = false
)

data class MedicationSchedule(
    val time: String = "",
    val frequency: String = "",
    val duration: String = "",
    val dosage: Int = 1,
    val weekdays: List<Int> = emptyList()
)
