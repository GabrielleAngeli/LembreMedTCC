package br.ifsp.lembremed.features.assistedhome.presentation.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AssistedMedicationList(
    today: List<Medication>,
    tomorrow: List<Medication>,
    modifier: Modifier = Modifier,
    onMedicationClick: (String) -> Unit = {}
) {
    LazyColumn(modifier = modifier) {
        if (today.isNotEmpty()) {
            item {
                Text(
                    "Hoje",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                HorizontalDivider(thickness = 1.dp, modifier = Modifier.padding(bottom = 8.dp))
            }
            // seção HOJE, agrupada por horário
            daySectionGroupedByTime(items = today, onMedicationClick = onMedicationClick)
        }

        if (tomorrow.isNotEmpty()) {
            item {
                Text(
                    "Amanhã",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                HorizontalDivider(thickness = 1.dp, modifier = Modifier.padding(bottom = 8.dp))
            }
            // seção AMANHÃ, agrupada por horário
            daySectionGroupedByTime(items = tomorrow, onMedicationClick = onMedicationClick, isForTomorrow = true)
        }
    }
}

/**
 * Cria blocos por horário:
 *  08:00
 *    - Card A
 *    - Card B
 *  12:00
 *    - Card C
 */
@RequiresApi(Build.VERSION_CODES.O)
private fun androidx.compose.foundation.lazy.LazyListScope.daySectionGroupedByTime(
    items: List<Medication>,
    onMedicationClick: (String) -> Unit = {},
    isForTomorrow: Boolean = false
) {
    val groupedKeysSorted = items.groupBy { it.time }
        .keys
        .sortedWith(compareBy { parseTimeSafe(it) ?: LocalTime.MAX })

    groupedKeysSorted.forEach { timeKey ->
        item(key = "time_${if (isForTomorrow) "tomorrow" else "today"}_$timeKey") {
            Text(
                text = normalizeTimeDisplay(timeKey),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
            )
        }
        val medsAtTime = items.filter { it.time == timeKey }
        items(
            items = medsAtTime,
            key = { med -> "${if (isForTomorrow) "TOMORROW_" else ""}${med.id}" }
        ) { med ->
            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                if (isForTomorrow) {
                    AssistedMedicationCard(
                        medication = med,
                        onCardClick = { medicationId ->
                            onMedicationClick("TOMORROW_${medicationId}")
                        }
                    )
                } else {
                    AssistedMedicationCard(
                        medication = med,
                        onCardClick = onMedicationClick
                    )
                }
            }
        }
    }
}

/** Tenta parsear "8:00" ou "08:00" para LocalTime. */
@RequiresApi(Build.VERSION_CODES.O)
private fun parseTimeSafe(timeStr: String): LocalTime? {
    return try {
        val formattedTime = if (timeStr.length == 4 && timeStr[1] == ':') {
            "0$timeStr"
        } else {
            timeStr
        }

        LocalTime.parse(formattedTime, DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e: Exception) {
        null
    }
}

/** Normaliza o formato de exibição de hora: "8:00" -> "08:00" */
private fun normalizeTimeDisplay(timeStr: String): String {
    return if (timeStr.length == 4 && timeStr[1] == ':') {
        "0$timeStr"
    } else {
        timeStr
    }
}
