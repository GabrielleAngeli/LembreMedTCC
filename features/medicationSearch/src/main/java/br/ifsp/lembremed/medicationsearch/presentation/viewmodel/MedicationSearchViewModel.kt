package br.ifsp.lembremed.medicationsearch.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.medicationsearch.data.model.Medication
import br.ifsp.lembremed.medicationsearch.domain.usecase.DeleteIncompleteMedicationDataUseCase
import br.ifsp.lembremed.medicationsearch.domain.usecase.SearchMedicationUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class MedicationSearchViewModel(
    private val searchMedicationUseCase: SearchMedicationUseCase,
    private val deleteIncompleteDataUseCase: DeleteIncompleteMedicationDataUseCase
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    private val _medications = MutableStateFlow<List<Medication>>(emptyList())
    val medications = _medications.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _selectedMedication = MutableStateFlow<Medication?>(null)
    val selectedMedication = _selectedMedication.asStateFlow()


    private val _assistedId = MutableStateFlow<String?>(null)
    val assistedId: StateFlow<String?> = _assistedId

    private val _assistedName = MutableStateFlow<String?>(null)
    val assistedName: StateFlow<String?> = _assistedName


    fun setAssistedIdAndName(assistedId: String, assistedName: String) {
        _assistedId.value = assistedId
        _assistedName.value = assistedName
    }

    init {
        viewModelScope.launch {
            viewModelScope.launch(Dispatchers.IO) {

                deleteIncompleteDataUseCase()
            }

            _query
                .debounce(300)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    if (query.isBlank()) {
                        flowOf(emptyList())
                    } else {
                        flow {
                            _isLoading.value = true
                            val result = searchMedicationUseCase(query)
                            emit(result)
                            _selectedMedication.value = null
                            _isLoading.value = false
                        }
                    }
                }
                .collect { result ->
                    _medications.value = result
                }
        }
    }

    fun onQueryChanged(newQuery: String) {
        _query.value = newQuery
    }

    fun onMedicationSelected(medication: Medication) {
        _selectedMedication.value = medication
    }

    fun onNextClick() {
        // TODO: Implementar navegação ou ação
    }
}