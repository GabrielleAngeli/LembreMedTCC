package br.ifsp.lembremed.features.assistedhome.presentation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.features.assistedhome.data.repository.AssistedHomeMedicationRepository
import br.ifsp.lembremed.features.assistedhome.data.repository.MedicationHistoryRepository
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import br.ifsp.lembremed.features.assistedhome.domain.usecase.GetMedicationsForDateUseCase
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import javax.inject.Inject

class AssistedHomeViewModel @Inject constructor(
    private val medicationRepository: AssistedHomeMedicationRepository,
    private val historyRepository: MedicationHistoryRepository,
    private val getMedicationsForDate: GetMedicationsForDateUseCase,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _medications = MutableStateFlow<List<Medication>>(emptyList())
    val medications: StateFlow<List<Medication>> = _medications

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadMedications(date: LocalDate) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Primeiro, sincroniza os dados do Firebase com o banco local
                auth.currentUser?.uid?.let { userId ->
                    medicationRepository.fetchAndSaveMedications(userId)
                }

                // Então, observa os medicamentos filtrados para a data específica
                getMedicationsForDate(date)
                    .catch { e ->
                        _error.value = e.message
                    }
                    .collect { medications ->
                        _medications.value = medications
                    }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun updateMedicationStatus(
        medicationId: String,
        date: LocalDate,
        status: String,
        takenTime: LocalDateTime? = null,
        alarmId: String? = null,
        dose: Int = 1
    ) {
        viewModelScope.launch {
            try {
                historyRepository.updateMedicationStatus(
                    medicationId = medicationId,
                    date = date,
                    status = status,
                    takenTime = takenTime,
                    alarmId = alarmId,
                    dose = dose
                )
                // Recarrega os medicamentos após atualizar o status
                loadMedications(date)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
