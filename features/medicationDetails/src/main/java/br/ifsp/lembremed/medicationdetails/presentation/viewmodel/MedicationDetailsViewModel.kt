package br.ifsp.lembremed.medicationdetails.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.medicationdetails.data.model.MedicationAlarm
import br.ifsp.lembremed.medicationdetails.data.model.MedicationDetail
import br.ifsp.lembremed.medicationdetails.domain.usecase.DeleteMedicationUseCase
import br.ifsp.lembremed.medicationdetails.domain.usecase.GetMedicationDetailsUseCase
import br.ifsp.lembremed.medicationdetails.domain.usecase.UpdateMedicationAllDataUseCase
import kotlinx.coroutines.launch

class MedicationDetailsViewModel(
    private val getMedicationDetailsUseCase: GetMedicationDetailsUseCase,
    private val deleteMedicationUseCase: DeleteMedicationUseCase,
    private val updateMedicationAllDataUseCase: UpdateMedicationAllDataUseCase
) : ViewModel() {

    var medicationDetails by mutableStateOf<MedicationDetail?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var operationSuccessful by mutableStateOf<String?>(null)
        private set

    // Lista de alarmes do medicamento
    var medicationAlarms by mutableStateOf<List<MedicationAlarm>>(emptyList())
        private set

    // Estado para armazenar os dias da semana selecionados
    var selectedWeekdays by mutableStateOf<List<String>>(emptyList())
        private set

    fun loadMedicationDetails(userId: String, medicationId: String) {
        isLoading = true
        error = null

        viewModelScope.launch {
            try {
                medicationDetails = getMedicationDetailsUseCase(userId, medicationId)
                isLoading = false
            } catch (e: Exception) {
                error = e.message
                isLoading = false
            }
        }
    }

    fun deleteMedication(userId: String, medicationId: String, onSuccess: () -> Unit) {
        isLoading = true
        error = null
        operationSuccessful = null

        viewModelScope.launch {
            try {
                val result = deleteMedicationUseCase(userId, medicationId)
                if (result) {
                    operationSuccessful = "Medicamento excluído com sucesso"
                    onSuccess()
                } else {
                    error = "Não foi possível excluir o medicamento"
                }
                isLoading = false
            } catch (e: Exception) {
                error = e.message
                isLoading = false
            }
        }
    }

    // Função para atualizar o estoque do medicamento
    fun updateStock(userId: String, medicationId: String, newQuantity: Int, newThreshold: Int) {
        isLoading = true
        error = null
        operationSuccessful = null

        viewModelScope.launch {
            try {
                // Chamar o caso de uso para atualizar apenas o estoque
                val result = updateMedicationAllDataUseCase(
                    userId = userId,
                    medicationId = medicationId,
                    stockQuantity = newQuantity,
                    stockThreshold = newThreshold
                )

                if (result) {
                    // Atualiza os dados locais
                    medicationDetails = medicationDetails?.copy(
                        stockQuantity = newQuantity,
                        threshold = newThreshold
                    )

                    operationSuccessful = "Estoque atualizado com sucesso"
                } else {
                    error = "Não foi possível atualizar o estoque"
                }

                isLoading = false
            } catch (e: Exception) {
                error = "Erro ao atualizar estoque: ${e.message}"
                isLoading = false
            }
        }
    }

    // Função para limpar as mensagens de sucesso e erro
    fun clearMessages() {
        error = null
        operationSuccessful = null
    }
}
