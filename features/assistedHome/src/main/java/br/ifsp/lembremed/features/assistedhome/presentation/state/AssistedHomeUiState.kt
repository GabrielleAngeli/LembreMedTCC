package br.ifsp.lembremed.features.assistedhome.presentation.state

data class AssistedHomeUiState(
    val isLoading: Boolean = false,
    val assistedName: String = "",
    val error: String? = null
)
