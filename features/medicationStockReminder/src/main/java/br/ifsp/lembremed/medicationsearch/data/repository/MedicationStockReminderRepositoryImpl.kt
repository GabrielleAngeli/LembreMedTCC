package br.ifsp.lembremed.medicationsearch.data.repository

import br.ifsp.lembred.core.database.daos.MedicationStockReminderDao
import br.ifsp.lembred.core.database.entities.MedicationStockReminderEntity
import br.ifsp.lembremed.medicationsearch.domain.repository.MedicationStockReminderRepository

class MedicationStockReminderRepositoryImpl(
    private val dao: MedicationStockReminderDao
) : MedicationStockReminderRepository {
    override suspend fun saveStockReminder(
        stockReminder: MedicationStockReminderEntity
    ) {
        dao.insert(stockReminder)
    }
}