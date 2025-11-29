package br.ifsp.lembremed.features.assistedtreatment.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.features.assistedtreatment.domain.model.Treatment
import br.ifsp.lembremed.features.assistedtreatment.domain.repository.TreatmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AssistedTreatmentViewModel(
    private val treatmentRepository: TreatmentRepository
) : ViewModel() {

    private val _treatments = MutableStateFlow<List<Treatment>>(emptyList())
    val treatments: StateFlow<List<Treatment>> = _treatments.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadTreatments()
    }

    private fun loadTreatments() {
        viewModelScope.launch {
            _isLoading.value = true
            treatmentRepository.getTreatments().collect { treatmentList ->
                _treatments.value = treatmentList
                _isLoading.value = false
            }
        }
    }

    fun refreshTreatments() {
        loadTreatments()
    }
}

