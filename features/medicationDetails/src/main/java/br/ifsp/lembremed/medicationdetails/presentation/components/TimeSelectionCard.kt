package br.ifsp.lembremed.medicationdetails.presentation.components

import androidx.compose.runtime.Composable

@Composable
fun TimeSelectionCard(
    time: String,
    onEditClick: () -> Unit
) {
    CardWithIcon(
        title = "Horário",
        description = time,
        onEditClick = onEditClick
    )
}
