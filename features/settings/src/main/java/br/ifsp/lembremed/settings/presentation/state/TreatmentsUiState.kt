package br.ifsp.lembremed.settings.presentation.state

import br.ifsp.lembremed.settings.data.model.Assisted
import br.ifsp.lembremed.settings.data.model.TreatmentAlarm

data class TreatmentsUiState(
    val isLoading: Boolean = true,
    val assistedList: List<Assisted> = emptyList(),
    val selectedAssisted: Assisted? = null,
    val treatmentList: List<TreatmentAlarm> = emptyList(),
    val isTreatmentsLoading: Boolean = false,
    val treatmentsError: String? = null,
    val error: String? = null
)
