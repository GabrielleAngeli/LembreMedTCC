package br.ifsp.lembremed.features.progress.presentation.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.features.progress.domain.model.DayStatus
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DayColumn(
    date: LocalDate,
    isToday: Boolean,
    medicationTimes: List<String>,
    dayStatuses: List<DayStatus>
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Text(
            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("pt", "BR"))
                .lowercase()
                .replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.bodySmall,
            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        // Para cada horário do medicamento, verificar se existe um status correspondente
        medicationTimes.forEach { time ->
            Spacer(modifier = Modifier.height(8.dp))

            // Buscar o status para este horário específico
            val statusForTime = dayStatuses.find { it.time == time }
            val status = statusForTime?.status ?: "Pending"

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        when (status) {
                            "Taken" -> MaterialTheme.colorScheme.primary
                            "Missed" -> Color(0xFFE57373) // Vermelho para perdido
                            else -> Color.Gray.copy(alpha = 0.2f) // Cinza para pendente
                        }
                    )
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                when (status) {
                    "Taken" -> {
                        Text(
                            text = "✓",
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    "Missed" -> {
                        Text(
                            text = "✗",
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    else -> {
                        Text(
                            text = "?",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
