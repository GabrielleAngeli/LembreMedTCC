package br.ifsp.lembred.core.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DatabaseManager(
    private val database: AppDatabase
) {
    suspend fun clearAllData() {
        withContext(Dispatchers.IO) {
            try {
                // Limpar cada tabela explicitamente
                database.medicationDao().deleteAllMedications()
                database.medicationAlarmDao().clearAll()
                database.medicationCompartmentDao().clearAllAssignments()
                database.medicationStockReminderDao().deleteAllStockReminders()
                database.medicationHistoryDao().deleteAllHistory()
                database.pendingSyncDao().deleteAll()

                database.clearAllTables()
            } catch (e: Exception) {
                database.clearAllTables()
            }
        }
    }
}
