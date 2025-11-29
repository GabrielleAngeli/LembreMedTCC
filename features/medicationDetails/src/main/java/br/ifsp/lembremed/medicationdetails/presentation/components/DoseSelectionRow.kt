package br.ifsp.lembremed.medicationdetails.presentation.components

import androidx.compose.runtime.Composable

/**
 * Componente para seleção de dose
 * @param selectedDose Dose selecionada
 * @param onEditClick Callback para quando o ícone de edição for clicado
 */
@Composable
fun DoseSelectionRow(
    selectedDose: Int,
    onEditClick: () -> Unit
) {
    CardWithIcon(
        title = "Dose",
        description = "$selectedDose comprimido(s)",
        onEditClick = onEditClick
    )
}
