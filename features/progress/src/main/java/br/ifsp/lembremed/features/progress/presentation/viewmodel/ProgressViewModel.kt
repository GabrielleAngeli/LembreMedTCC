package br.ifsp.lembremed.features.progress.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.features.progress.data.repository.ProgressRepository
import br.ifsp.lembremed.features.progress.domain.model.MedicationProgress
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
class ProgressViewModel(
    private val repository: ProgressRepository
) : ViewModel() {

    private val _medications = MutableStateFlow<List<MedicationProgress>>(emptyList())
    val medications: StateFlow<List<MedicationProgress>> = _medications.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var loadJob: Job? = null
    private var currentAssistedId: String? = null

    init {
        startObservingMedications(null)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadMedicationsForAssisted(assistedId: String?) {
        currentAssistedId = assistedId
        startObservingMedications(assistedId)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun startObservingMedications(assistedId: String?) {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _isLoading.value = true
            try {
                if (assistedId != null) {
                    repository.getMedicationsForAssisted(assistedId).collect { medications ->
                        _medications.value = medications
                        _isLoading.value = false
                    }
                } else {
                    repository.getMedicationsWithAlarms().collect { medications ->
                        _medications.value = medications
                        _isLoading.value = false
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("ProgressViewModel", "Erro ao carregar medicamentos", e)
                _medications.value = emptyList()
                _isLoading.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        loadJob?.cancel()
    }
}
