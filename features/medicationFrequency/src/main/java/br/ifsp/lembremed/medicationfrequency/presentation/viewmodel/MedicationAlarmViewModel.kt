package br.ifsp.lembremed.medicationfrequency.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembred.core.database.entities.MedicationAlarmEntity
import br.ifsp.lembremed.medicationfrequency.domain.usecase.GetLocalAlarmsUseCase
import br.ifsp.lembremed.medicationfrequency.domain.usecase.SaveLocalAlarmUseCase
import kotlinx.coroutines.launch

// 📌 Modelo de dados
data class Alarm(
    val hour: Int,
    val minute: Int,
    val isAM: Boolean,
    val days: List<String>,
    val dose: Int = 1
)

// 📌 Estado da tela
sealed class MedicationAlarmUiState {
    object ShowAlarmList : MedicationAlarmUiState()
    object ShowAddAlarm : MedicationAlarmUiState()
}

// 📌 ViewModel
class MedicationAlarmViewModel(
    private val saveLocalAlarmUseCase: SaveLocalAlarmUseCase,
    private val getLocalAlarmsUseCase: GetLocalAlarmsUseCase
) : ViewModel() {
    var alarms by mutableStateOf(listOf<Alarm>())
        private set

    var uiState by mutableStateOf<MedicationAlarmUiState>(MedicationAlarmUiState.ShowAlarmList)
        private set

    var draftHour by mutableStateOf(6)
    var draftMinute by mutableStateOf(0)
    var draftIsAM by mutableStateOf(true)
    var draftDays by mutableStateOf(listOf<String>())
    var draftDose by mutableStateOf(1)

    private var medicationId: String = ""
    private var userId: String = ""

    fun setMedicationAndUser(medicationId: String, userId: String) {
        this.medicationId = medicationId
        this.userId = userId
        loadAlarms()
    }

    fun loadAlarms() {
        viewModelScope.launch {
            val entities = getLocalAlarmsUseCase(medicationId)
            alarms = entities.map {
                Alarm(
                    hour = it.hour,
                    minute = it.minute,
                    isAM = it.isAM,
                    days = it.days.split(",").map(String::trim),
                    dose = it.dose
                )
            }
        }
    }

    fun onAddAlarmClick() {
        uiState = MedicationAlarmUiState.ShowAddAlarm
    }

    fun onCancelAddAlarm() {
        resetDraft()
        uiState = MedicationAlarmUiState.ShowAlarmList
    }

    fun onSaveAlarm() {
        val alarm = Alarm(draftHour, draftMinute, draftIsAM, draftDays, draftDose)
        alarms = alarms + alarm

        viewModelScope.launch {
            val entity = MedicationAlarmEntity(
                userId = userId,
                medicationId = medicationId,
                hour = draftHour,
                minute = draftMinute,
                isAM = draftIsAM,
                days = draftDays.joinToString(","),
                dose = draftDose
            )
            saveLocalAlarmUseCase(entity)
        }

        resetDraft()
        uiState = MedicationAlarmUiState.ShowAlarmList
    }

    fun toggleDay(day: String) {
        draftDays = if (draftDays.contains(day)) {
            draftDays - day
        } else {
            draftDays + day
        }
    }

    fun setHour(hour: Int) {
        draftHour = hour
    }

    fun setMinute(minute: Int) {
        draftMinute = minute
    }

    fun setIsAM(isAM: Boolean) {
        draftIsAM = isAM
    }

    fun setDose(dose: Int) {
        draftDose = dose
    }

    private fun resetDraft() {
        draftHour = 6
        draftMinute = 0
        draftIsAM = true
        draftDays = listOf()
        draftDose = 1
    }
}