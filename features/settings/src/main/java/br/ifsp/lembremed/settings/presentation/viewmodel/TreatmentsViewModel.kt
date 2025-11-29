package br.ifsp.lembremed.settings.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.settings.data.model.Assisted
import br.ifsp.lembremed.settings.data.model.TreatmentAlarm
import br.ifsp.lembremed.settings.data.repository.AssistedRepository
import br.ifsp.lembremed.settings.presentation.state.TreatmentsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TreatmentsViewModel(
    private val assistedRepository: AssistedRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TreatmentsUiState())
    val uiState: StateFlow<TreatmentsUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableStateFlow<NavigationEvent?>(null)
    val navigationEvent: StateFlow<NavigationEvent?> = _navigationEvent.asStateFlow()

    init {
        loadAssistidos()
    }

    fun loadAssistidos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val assistedList = assistedRepository.getAssistedList()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        assistedList = assistedList,
                        // Se a lista não estiver vazia, seleciona o primeiro assistido
                        selectedAssisted = if (assistedList.isNotEmpty()) assistedList[0] else null
                    )
                }

                // Se houver um assistido selecionado, carrega seus tratamentos
                uiState.value.selectedAssisted?.let { selected ->
                    loadTreatmentsForAssisted(selected.id)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Erro ao carregar a lista de assistidos"
                    )
                }
            }
        }
    }

    fun selectAssisted(assisted: Assisted) {
        _uiState.update { it.copy(selectedAssisted = assisted) }

        // Carrega os tratamentos do assistido selecionado
        loadTreatmentsForAssisted(assisted.id)
    }

    private fun loadTreatmentsForAssisted(assistedId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isTreatmentsLoading = true, treatmentsError = null) }

            try {
                val treatments = assistedRepository.getAssistedTreatments(assistedId)
                _uiState.update {
                    it.copy(
                        isTreatmentsLoading = false,
                        treatmentList = treatments
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isTreatmentsLoading = false,
                        treatmentsError = e.message ?: "Erro ao carregar os tratamentos"
                    )
                }
            }
        }
    }

    fun navigateToMedicationDetails(treatment: TreatmentAlarm) {
        _navigationEvent.value = NavigationEvent.NavigateToMedicationDetails(
            userId = treatment.userId,
            medicationId = treatment.medicationId
        )
    }

    fun onNavigationHandled() {
        _navigationEvent.value = null
    }

    sealed class NavigationEvent {
        data class NavigateToMedicationDetails(val userId: String, val medicationId: String) : NavigationEvent()
    }
}
