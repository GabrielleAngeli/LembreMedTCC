package br.ifsp.lembremed.medicationdetails.presentation.state

/**
 * Estado da UI para a tela de programação de medicamentos
 *
 * Esta classe representa o estado completo da interface de usuário
 * para a tela de programação de medicamentos, incluindo estados de
 * carregamento, erros, e todos os valores de campo configuráveis.
 */
data class MedicationProgramUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val selectedDuration: Int = 2,
    val selectedDose: Int = 1,
    val startTime: String = "05:30",
    val endTime: String = "17:30",
    val isAm: Boolean = true,
    val selectedWeekdays: List<String> = emptyList(),
    val stockQuantity: Int = 0,
    val stockThreshold: Int = 0,
    val hasExistingSchedules: Boolean = false,
    val hasUnsavedChanges: Boolean = false
)
