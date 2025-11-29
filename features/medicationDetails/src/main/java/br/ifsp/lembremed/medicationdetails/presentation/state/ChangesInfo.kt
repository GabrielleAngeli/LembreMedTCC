package br.ifsp.lembremed.medicationdetails.presentation.state

/**
 * Classe que representa as mudanças detectadas nos dados de programação de medicamentos
 * Usada para determinar quais campos foram alterados e precisam ser atualizados
 */
data class ChangesInfo(
    val hasChanges: Boolean,
    val hour: Int?,
    val minute: Int?,
    val isAm: Boolean?,
    val dose: Int?,
    val weekdays: List<String>?,
    val stockQuantity: Int? = null,
    val stockThreshold: Int? = null
)
