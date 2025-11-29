package br.ifsp.lembremed.features.progress.presentation.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeekProgressCard(
    medicationName: String,
    medicationTimes: List<String>,
    dailyHistory: Map<String, List<br.ifsp.lembremed.features.progress.domain.model.DayStatus>>,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Text(
                text = medicationName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val today = LocalDate.now()
                val days = generateLastSevenDays(today)

                days.forEach { date ->
                    val dateString = date.format(DateTimeFormatter.ISO_DATE)
                    val dayStatuses = dailyHistory[dateString] ?: emptyList()

                    DayColumn(
                        date = date,
                        isToday = date.isEqual(today),
                        medicationTimes = medicationTimes,
                        dayStatuses = dayStatuses
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun generateLastSevenDays(today: LocalDate): List<LocalDate> {
    return (6 downTo 0).map { daysAgo ->
        today.minusDays(daysAgo.toLong())
    }
}
