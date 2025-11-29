package br.ifsp.lembremed.features.assistedtreatment.presentation.components

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.features.assistedtreatment.domain.model.Treatment
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.outlined.MedicalInformation
import androidx.compose.material3.Icon

@SuppressLint("DefaultLocale")
@Composable
fun AssistedTreatmentCard(
    treatment: Treatment,
    onTreatmentClick: (Treatment) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable { onTreatmentClick(treatment) }
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Outlined.MedicalInformation,
                contentDescription = "Medicamento",
                modifier = Modifier.padding(end = 8.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = treatment.medicationName.ifEmpty { "Medicamento não identificado" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Alarm,
                contentDescription = "Horário",
                modifier = Modifier
                    .padding(end = 8.dp)
                    .width(20.dp)
                    .height(20.dp),
                tint = MaterialTheme.colorScheme.secondary
            )

            val period = if (treatment.am) "AM" else "PM"
            val hourDisplay = if (treatment.hour == 0 || treatment.hour == 12) 12 else treatment.hour % 12
            val minuteDisplay = String.format("%02d", treatment.minute)

            Text(
                text = "$hourDisplay:$minuteDisplay $period",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Dias da semana
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.CalendarToday,
                contentDescription = "Dias",
                modifier = Modifier
                    .padding(end = 8.dp)
                    .width(20.dp)
                    .height(20.dp),
                tint = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = treatment.days,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Dose
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Dose: ${treatment.dose} comprimido(s)",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                modifier = Modifier.padding(start = 28.dp)
            )
        }
    }
}

