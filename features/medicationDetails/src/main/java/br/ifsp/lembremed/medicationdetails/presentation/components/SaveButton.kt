package br.ifsp.lembremed.medicationdetails.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

/**
 * Botão para salvar as alterações
 * @param isNewSchedule Flag indicando se é um novo agendamento ou uma edição
 * @param onClick Callback para quando o botão for clicado
 */
@Composable
fun SaveButton(
    isNewSchedule: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.PrimaryButton
        )
    ) {
        Text(
            text = if (isNewSchedule) "Criar agendamento" else "Salvar alterações",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
