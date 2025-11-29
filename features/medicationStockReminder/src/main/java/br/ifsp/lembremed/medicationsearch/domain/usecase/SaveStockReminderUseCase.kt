package br.ifsp.lembremed.medicationsearch.domain.usecase

import br.ifsp.lembred.core.database.entities.MedicationStockReminderEntity
import br.ifsp.lembremed.medicationsearch.domain.repository.MedicationStockReminderRepository

class SaveStockReminderUseCase(
    private val repository: MedicationStockReminderRepository
) {
    suspend operator fun invoke(
        stockReminder: MedicationStockReminderEntity
    ) {
        repository.saveStockReminder(stockReminder)
    }
}