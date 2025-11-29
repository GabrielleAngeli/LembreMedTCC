package br.ifsp.lembremed.medicationCompartment.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ifsp.lembred.core.ui.components.Header
import br.ifsp.lembremed.medicationcompartment.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationCompartmentScreen(
    medicationName: String,
    assistedName: String,
    compartments: List<Compartment>,
    selectedCompartment: Compartment?,
    onCompartmentSelected: (Compartment) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {

    Column(modifier = Modifier.fillMaxSize()) {

        Header(
            title = stringResource(R.string.medication_search_title),
            onBackClick = { onBackClick() }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = medicationName)
            Text(text = "Medicamento para $assistedName")

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Em qual compartimento do dispenser este medicamento será armazenado?",
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            compartments.forEach { compartment ->
                val isSelected = compartment == selectedCompartment

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCompartmentSelected(compartment) }
                        .background(
                            if (isSelected) Color.LightGray else Color.Transparent
                        )
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = compartment.name,
                        color = if (isSelected) Color.Black else Color.DarkGray
                    )
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(
                                color = compartment.color,
                                shape = CircleShape
                            )
                    )
                }
                Divider()
            }


            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
                Button(
                    onClick = onNextClick,
                    enabled = selectedCompartment != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(text = "Próximo")
                }
            }
        }
    }
}

data class Compartment(
    val id: String,
    val name: String,
    val color: Color
)

@Preview(showBackground = true)
@Composable
fun MedicationCompartmentScreenPreview() {
    val compartments = listOf(
        Compartment("1", "Compartimento 1", Color(0xFFFFC0CB)),
        Compartment("2", "Compartimento 2", Color.Blue),
        Compartment("3", "Compartimento 3", Color.Yellow),
        Compartment("4", "Compartimento 5", Color.Green)
    )

    var selected by remember { mutableStateOf<Compartment?>(null) }

    MedicationCompartmentScreen(
        medicationName = "Dorflex comprimidos",
        assistedName = "usuário assistido 1",
        compartments = compartments,
        selectedCompartment = selected,
        onCompartmentSelected = { selected = it },
        onBackClick = {},
        onNextClick = {}
    )
}