package br.ifsp.lembremed.assistedDetails.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.assistedDetails.data.model.Assisted
import br.ifsp.lembremed.assistedDetails.domain.usecase.AssistedDetailsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

open class AssistedDetailsViewModel(
    private val useCase: AssistedDetailsUseCase
) : ViewModel() {

    private val _assisted = MutableStateFlow<Assisted?>(null)
    val assisted: StateFlow<Assisted?> = _assisted

    fun loadAssisted(id: String) {
        viewModelScope.launch {
            _assisted.value = useCase.getAssistedById(id)
        }
    }

    fun updateAssisted(assisted: Assisted, onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (useCase.updateAssisted(assisted)) onSuccess()
        }
    }

    fun deleteAssisted(id: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (useCase.deleteAssisted(id)) onSuccess()
        }
    }
}

