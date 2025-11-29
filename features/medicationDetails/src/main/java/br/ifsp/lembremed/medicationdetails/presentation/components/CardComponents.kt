package br.ifsp.lembremed.medicationdetails.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

/**
 * Componente de card com ícone de edição
 * @param title Título do card
 * @param description Descrição do card
 * @param onEditClick Callback para quando o ícone de edição for clicado
 */
@Composable
fun CardWithIcon(
    title: String,
    description: String,
    onEditClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEditClick)
            .clip(RoundedCornerShape(Dimens.BorderRadius))
            .background(AppColors.CardBackground)
            .padding(Dimens.DefaultPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

/**
 * Card para exibir os dias da semana selecionados
 * @param selectedWeekdays Lista de dias da semana selecionados
 * @param onEditClick Callback para quando o ícone de edição for clicado
 */
@Composable
fun WeekdaysCard(
    selectedWeekdays: List<String>,
    onEditClick: () -> Unit
) {
    CardWithIcon(
        title = "Selecione os dias",
        description = if (selectedWeekdays.isEmpty()) {
            "Nenhum dia selecionado"
        } else {
            selectedWeekdays.sorted().joinToString(", ")
        },
        onEditClick = onEditClick
    )
}
