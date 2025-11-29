package br.ifsp.lembremed.features.assistedprogressdetails.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.features.assistedprogressdetails.data.repository.MedicationHistoryRepository
import br.ifsp.lembremed.features.assistedprogressdetails.domain.model.MedicationDetail
import br.ifsp.lembremed.features.assistedprogressdetails.domain.model.MedicationHistoryByMonth
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AssistedProgressDetailsViewModel(
    private val historyRepository: MedicationHistoryRepository
) : ViewModel() {

    private val _medications = MutableStateFlow<List<MedicationDetail>>(emptyList())
    val medications: StateFlow<List<MedicationDetail>> = _medications.asStateFlow()

    private val _historyByMonth = MutableStateFlow<List<MedicationHistoryByMonth>>(emptyList())
    val historyByMonth: StateFlow<List<MedicationHistoryByMonth>> = _historyByMonth.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _medicationName = MutableStateFlow("")
    val medicationName: StateFlow<String> = _medicationName.asStateFlow()

    private val _currentMedicationId = MutableStateFlow("")
    private val _currentAssistedId = MutableStateFlow<String?>(null)

    private val _isCurrentUserAssisted = MutableStateFlow(false)
    val isCurrentUserAssisted: StateFlow<Boolean> = _isCurrentUserAssisted.asStateFlow()

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadHistory(medicationId: String, medicationName: String, assistedId: String? = null) {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

        // Se assistedId é null, significa que o usuário está vendo seu próprio histórico
        // Se assistedId não é null, verifica se é o mesmo que o usuário atual
        _isCurrentUserAssisted.value = assistedId == null || currentUserId == assistedId

        android.util.Log.d("AssistedProgressVM", "currentUserId: $currentUserId, assistedId: $assistedId, isCurrentUserAssisted: ${_isCurrentUserAssisted.value}")

        // Cancelar se já estamos carregando os mesmos dados
        if (_isLoading.value && _currentMedicationId.value == medicationId && _currentAssistedId.value == assistedId) {
            android.util.Log.d("AssistedProgressVM", "Já carregando os mesmos dados, ignorando")
            return
        }

        _medicationName.value = medicationName
        _currentMedicationId.value = medicationId
        _currentAssistedId.value = assistedId

        viewModelScope.launch {
            _isLoading.value = true
            android.util.Log.d("AssistedProgressVM", "Loading iniciado - medicationId: $medicationId, assistedId: $assistedId")

            try {
                val history = historyRepository.getMedicationHistory(medicationId, assistedId)
                android.util.Log.d("AssistedProgressVM", "Histórico carregado: ${history.size} meses")
                _historyByMonth.value = history
            } catch (e: Exception) {
                android.util.Log.e("AssistedProgressVM", "Erro ao carregar histórico", e)
                e.printStackTrace()
                _historyByMonth.value = emptyList()
            } finally {
                _isLoading.value = false
                android.util.Log.d("AssistedProgressVM", "Loading finalizado")
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun updateMedicationStatus(
        date: String,
        alarmId: String,
        status: String,
        scheduledTime: String,
        takenTime: java.time.LocalDateTime?
    ) {
        viewModelScope.launch {
            try {
                historyRepository.updateMedicationStatus(
                    medicationId = _currentMedicationId.value,
                    date = date,
                    alarmId = alarmId,
                    status = status,
                    scheduledTime = scheduledTime,
                    takenTime = takenTime
                )

                // Recarregar o histórico após atualizar
                loadHistory(_currentMedicationId.value, _medicationName.value, _currentAssistedId.value)
            } catch (e: Exception) {
                android.util.Log.e("AssistedProgressVM", "Erro ao atualizar status", e)
                e.printStackTrace()
            }
        }
    }

    fun clearHistory() {
        android.util.Log.d("AssistedProgressVM", "Limpando histórico")
        _historyByMonth.value = emptyList()
        _currentMedicationId.value = ""
        _currentAssistedId.value = null
        _isLoading.value = false
    }
}
