package br.ifsp.lembremed.features.assistedhome.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.features.assistedhome.data.repository.MedicationHistoryRepository
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import br.ifsp.lembremed.features.assistedhome.domain.usecase.GetAssistedMedicationsUseCase
import br.ifsp.lembremed.features.assistedhome.domain.usecase.GetUserNameUseCase
import br.ifsp.lembremed.features.assistedhome.domain.usecase.UpdateMedicationStatusUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import org.threeten.bp.LocalDate

class AssistedHomeViewModel(
    private val getUserNameUseCase: GetUserNameUseCase,
    private val getAssistedMedicationsUseCase: GetAssistedMedicationsUseCase,
    private val medicationHistoryRepository: MedicationHistoryRepository,
    private val updateMedicationStatusUseCase: UpdateMedicationStatusUseCase
) : ViewModel() {

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _isLoadingMedications = MutableStateFlow(true)
    val isLoadingMedications: StateFlow<Boolean> = _isLoadingMedications.asStateFlow()

    private val _medicationsToday = MutableStateFlow<List<Medication>>(emptyList())
    val medicationsToday: StateFlow<List<Medication>> = _medicationsToday.asStateFlow()

    private val _medicationsTomorrow = MutableStateFlow<List<Medication>>(emptyList())
    val medicationsTomorrow: StateFlow<List<Medication>> = _medicationsTomorrow.asStateFlow()

    private val _isSavingMedicationStatus = MutableStateFlow(false)
    val isSavingMedicationStatus: StateFlow<Boolean> = _isSavingMedicationStatus.asStateFlow()

    private var lastLoadedDate: LocalDate = LocalDate.now()
    private var medicationsJob: kotlinx.coroutines.Job? = null
    private var isInitialized = false

    init {
        loadUserName()
        loadMedications()
        startDateChangeMonitor()
    }

    private fun startDateChangeMonitor() {
        viewModelScope.launch {
            while (true) {
                delay(60000)
                val currentDate = LocalDate.now()
                if (currentDate != lastLoadedDate) {
                    lastLoadedDate = currentDate
                    loadMedications()
                }
            }
        }
    }

    private fun loadUserName() {
        viewModelScope.launch {
            try {
                getUserNameUseCase().collect { name ->
                    _userName.value = name
                }
            } catch (e: Exception) {
                Log.e("AssistedHomeViewModel", "Erro ao carregar nome do usuário", e)
            }
        }
    }

    fun refreshUserName() {
        loadUserName()
    }

    private fun loadMedications() {
        medicationsJob?.cancel()

        medicationsJob = viewModelScope.launch {
            _isLoadingMedications.value = true
            try {
                getAssistedMedicationsUseCase().collect { medications ->
                    val today = LocalDate.now()
                    val tomorrow = today.plusDays(1)

                    val todayMeds = medications.filter { it.date == today }
                    val tomorrowMeds = medications.filter { it.date == tomorrow }

                    _medicationsToday.value = todayMeds
                    _medicationsTomorrow.value = tomorrowMeds

                    if (!isInitialized) {
                        isInitialized = true
                    }

                    _isLoadingMedications.value = false
                }
            } catch (e: Exception) {
                _isLoadingMedications.value = false
            }
        }
    }

    fun markMedicationAsTakenOffline(
        medication: Medication
    ) {
        viewModelScope.launch {
            _isSavingMedicationStatus.value = true
            try {
                val dateString = medication.date.format(org.threeten.bp.format.DateTimeFormatter.ISO_DATE)
                val takenTime = java.time.LocalDateTime.now()

                // Extrair a dose do campo dosage (ex: "2 comprimido(s)" -> 2)
                val dose = medication.dosage.split(" ").firstOrNull()?.toIntOrNull() ?: 1

                // Extrair o medicationId real do ID composto (medicationId_alarmId)
                val realMedicationId = if (medication.id.contains("_")) {
                    medication.id.substringBefore("_")
                } else {
                    medication.id
                }

                updateMedicationStatusUseCase(
                    medicationId = realMedicationId,
                    date = dateString,
                    alarmId = medication.alarmId,
                    status = "Taken",
                    scheduledTime = medication.time,
                    takenTime = takenTime,
                    dose = dose
                )

                loadMedications()
            } catch (e: Exception) {
                Log.e("AssistedHomeViewModel", "Erro ao marcar medicamento como tomado", e)
            } finally {
                _isSavingMedicationStatus.value = false
            }
        }
    }

    fun markMedicationAsMissed(medication: Medication) {
        viewModelScope.launch {
            _isSavingMedicationStatus.value = true
            try {
                val dateString = medication.date.format(org.threeten.bp.format.DateTimeFormatter.ISO_DATE)

                // Extrair o medicationId real do ID composto (medicationId_alarmId)
                val realMedicationId = if (medication.id.contains("_")) {
                    medication.id.substringBefore("_")
                } else {
                    medication.id
                }

                updateMedicationStatusUseCase(
                    medicationId = realMedicationId,
                    date = dateString,
                    alarmId = medication.alarmId,
                    status = "Missed",
                    scheduledTime = medication.time,
                    takenTime = null
                )

                loadMedications()
            } catch (e: Exception) {
                Log.e("AssistedHomeViewModel", "Erro ao marcar medicamento como perdido", e)
            } finally {
                _isSavingMedicationStatus.value = false
            }
        }
    }

    fun refreshMedications() {
        Log.d("AssistedHomeViewModel", "Atualizando lista de medicamentos")
        lastLoadedDate = LocalDate.now()

        // Só recarrega se já foi inicializado para evitar múltiplas chamadas
        if (isInitialized) {
            loadMedications()
        }
    }

    override fun onCleared() {
        super.onCleared()
        medicationsJob?.cancel()
    }
}
