package br.ifsp.lembremed.medicationsearch.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DurationCard(
    durationType: String,
    endDate: Long?,
    durationDays: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Duração", fontWeight = FontWeight.Medium)
                Text(
                    text = when (durationType) {
                        "sem_data" -> "Tratamento contínuo"
                        "ate_data" -> {
                            if (endDate != null) {
                                val sdf = SimpleDateFormat("dd 'de' MMM. 'de' yyyy", Locale("pt", "BR"))
                                "Até ${sdf.format(Date(endDate))}"
                            } else {
                                "Até a data"
                            }
                        }
                        "por_x_dias" -> {
                            if (durationDays.isNotEmpty()) {
                                "Por $durationDays dias"
                            } else {
                                "Por X dias"
                            }
                        }
                        else -> "Selecione"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Abrir opções"
            )
        }
    }
}

