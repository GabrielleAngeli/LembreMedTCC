package br.ifsp.lembred.core.remote.model


data class MedicationStockReminderRemote(
    val enabled: Boolean = false,
    val quantity: Int = 0,
    val threshold: Int = 0,
    // Duration fields
    val durationType: String = "sem_data", // "sem_data", "ate_data", "por_x_dias"
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long? = null,
    val durationDays: Int? = null
)