package br.ifsp.lembremed.medicationsearch.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembred.core.database.entities.MedicationStockReminderEntity
import br.ifsp.lembremed.medicationsearch.domain.usecase.CreateMedicationHistoryFromStartDateUseCase
import br.ifsp.lembremed.medicationsearch.domain.usecase.CreateMedicationHistoryUseCase
import br.ifsp.lembremed.medicationsearch.domain.usecase.SaveStockReminderUseCase
import br.ifsp.lembremed.medicationsearch.domain.usecase.SyncMedicationDataUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StockReminderViewModel(
    private val syncMedicationDataUseCase: SyncMedicationDataUseCase,
    private val saveStockReminderUseCase: SaveStockReminderUseCase,
    private val createMedicationHistoryUseCase: CreateMedicationHistoryUseCase,
    private val createMedicationHistoryFromStartDateUseCase: CreateMedicationHistoryFromStartDateUseCase
) : ViewModel() {

    suspend fun saveStockAndSync(
        userId: String,
        medicationId: String,
        remindersEnabled: Boolean,
        quantity: Int,
        limit: Int,
        durationType: String = "sem_data",
        startDate: Long = System.currentTimeMillis(),
        endDate: Long? = null,
        durationDays: Int? = null
    ): List<String> {
        // 1. Salva no Room
        val entity = MedicationStockReminderEntity(
            userId = userId,
            medicationId = medicationId,
            enabled = remindersEnabled,
            quantity = quantity,
            threshold = limit,
            durationType = durationType,
            startDate = startDate,
            endDate = endDate,
            durationDays = durationDays
        )

        saveStockReminderUseCase(entity)

        // 2. Sincroniza imediatamente e retorna os IDs dos alarmes
        return syncMedicationDataUseCase(userId, medicationId)
    }

    fun createMedicationHistoryForToday(
        userId: String,
        medicationId: String,
        alarmId: String,
        scheduledTime: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            createMedicationHistoryUseCase(
                userId = userId,
                medicationId = medicationId,
                alarmId = alarmId,
                scheduledTime = scheduledTime
            )
        }
    }

    fun createMedicationHistoryFromStartDate(
        userId: String,
        medicationId: String,
        alarmId: String,
        scheduledTime: String,
        startDateMillis: Long,
        daysOfWeek: List<String>
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            createMedicationHistoryFromStartDateUseCase(
                userId = userId,
                medicationId = medicationId,
                alarmId = alarmId,
                scheduledTime = scheduledTime,
                startDateMillis = startDateMillis,
                daysOfWeek = daysOfWeek
            )
        }
    }
}
