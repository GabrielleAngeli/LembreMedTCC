package br.ifsp.lembremed.medicationdetails.data.repository

import br.ifsp.lembremed.medicationdetails.data.datasource.MedicationDetailsRemoteDataSource
import br.ifsp.lembremed.medicationdetails.data.model.MedicationAlarm
import br.ifsp.lembremed.medicationdetails.data.model.MedicationDetail
import br.ifsp.lembremed.medicationdetails.domain.repository.MedicationDetailsRepository

class MedicationDetailsRepositoryImpl(
    private val remoteDataSource: MedicationDetailsRemoteDataSource
) : MedicationDetailsRepository {

    override suspend fun getMedicationDetails(userId: String, medicationId: String): MedicationDetail {
        return remoteDataSource.getMedicationDetails(userId, medicationId)
    }

    override suspend fun deleteMedication(userId: String, medicationId: String): Boolean {
        return remoteDataSource.deleteMedication(userId, medicationId)
    }

    override suspend fun getMedicationAlarms(userId: String, medicationId: String): List<MedicationAlarm> {
        return remoteDataSource.getMedicationAlarms(userId, medicationId)
    }

    override suspend fun updateMedicationAllData(
        userId: String,
        medicationId: String,
        hour: Int?,
        minute: Int?,
        isAm: Boolean?,
        dose: Int?,
        weekdays: List<String>?,
        stockQuantity: Int?,
        stockThreshold: Int?
    ): Boolean {
        return remoteDataSource.updateMedicationAllData(
            userId = userId,
            medicationId = medicationId,
            hour = hour,
            minute = minute,
            isAm = isAm,
            dose = dose,
            weekdays = weekdays,
            stockQuantity = stockQuantity,
            stockThreshold = stockThreshold
        )
    }
}
