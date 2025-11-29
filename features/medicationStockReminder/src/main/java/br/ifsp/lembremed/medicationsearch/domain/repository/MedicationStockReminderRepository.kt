package br.ifsp.lembremed.medicationsearch.domain.repository

import br.ifsp.lembred.core.database.entities.MedicationStockReminderEntity

interface MedicationStockReminderRepository {
    suspend fun saveStockReminder(stockReminder: MedicationStockReminderEntity )
}