package br.ifsp.lembremed.medicationdetails.domain.repository

import br.ifsp.lembremed.medicationdetails.data.model.MedicationAlarm
import br.ifsp.lembremed.medicationdetails.data.model.MedicationDetail

interface MedicationDetailsRepository {
    suspend fun getMedicationDetails(userId: String, medicationId: String): MedicationDetail

    suspend fun deleteMedication(userId: String, medicationId: String): Boolean

    suspend fun getMedicationAlarms(userId: String, medicationId: String): List<MedicationAlarm>

    suspend fun updateMedicationAllData(
        userId: String,
        medicationId: String,
        hour: Int?,
        minute: Int?,
        isAm: Boolean?,
        dose: Int?,
        weekdays: List<String>?,
        stockQuantity: Int? = null,
        stockThreshold: Int? = null
    ): Boolean
}
