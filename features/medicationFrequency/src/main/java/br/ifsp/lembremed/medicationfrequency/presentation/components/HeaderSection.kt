package br.ifsp.lembremed.medicationfrequency.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

@Composable
fun HeaderSection(
    medicationName: String,
    assistedName: String
) {
    Column {
        Text(medicationName, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Medicamento para $assistedName", fontSize = 14.sp, color = Color.Gray)
    }
}

@Preview(showBackground = true)
@Composable
fun HeaderSectionPreview() {
    HeaderSection( medicationName = "Dorflex comprimidos", assistedName = "Usuário Assistido 1")
}