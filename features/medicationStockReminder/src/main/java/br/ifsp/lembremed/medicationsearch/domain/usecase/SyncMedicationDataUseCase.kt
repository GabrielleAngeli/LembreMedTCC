package br.ifsp.lembremed.medicationsearch.domain.usecase

import br.ifsp.lembred.core.database.daos.MedicationAlarmDao
import br.ifsp.lembred.core.database.daos.MedicationCompartmentDao
import br.ifsp.lembred.core.database.daos.MedicationStockReminderDao
import br.ifsp.lembremed.medicationsearch.data.datasource.MedicationRemoteDataSource

class SyncMedicationDataUseCase(
    private val alarmDao: MedicationAlarmDao,
    private val compartmentDao: MedicationCompartmentDao,
    private val stockDao: MedicationStockReminderDao,
    private val remote: MedicationRemoteDataSource
) {
    suspend operator fun invoke(userId: String, medicationId: String): List<String> {
        val alarms = alarmDao.getPending()
        val compartment = compartmentDao.getPendingByMedication(medicationId)
        val stock = stockDao.getPendingByMedication(medicationId)

        if (compartment != null && stock != null) {
            val alarmIds = remote.sendMedicationData(
                userId = userId,
                medicationId = medicationId,
                alarms = alarms,
                compartment = compartment,
                stockReminder = stock
            )

            alarmDao.deleteAlarmsByMedication(medicationId)
            compartmentDao.deleteAssignmentByMedicationAndUser(medicationId, userId)
            stockDao.deleteStockReminderByMedicationAndUser(medicationId, userId)

            return alarmIds
        }

        return emptyList()
    }
}
