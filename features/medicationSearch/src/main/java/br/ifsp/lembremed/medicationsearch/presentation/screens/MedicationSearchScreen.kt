package br.ifsp.lembremed.medicationsearch.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import br.ifsp.lembremed.medicationsearch.data.model.Medication
import br.ifsp.lembremed.medicationsearch.R
import br.ifsp.lembremed.medicationsearch.presentation.viewmodel.MedicationSearchViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationSearchScreen(
    assistedId: String,
    assistedName: String,
    query: String,
    isLoading: Boolean,
    medications: List<Medication>,
    selectedMedication: Medication?,
    onQueryChange: (String) -> Unit,
    onMedicationSelected: (Medication) -> Unit,
    viewModel: MedicationSearchViewModel = koinViewModel(),
    onNextClick: () -> Unit,
    onBackClick: () -> Unit
) {
    LaunchedEffect(assistedId, assistedName) {
        viewModel.setAssistedIdAndName(assistedId, assistedName)
    }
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
            Text(
                text = stringResource(R.string.medication_for_user, assistedName)
            )
            Spacer(modifier = Modifier.height(8.dp))

            TextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.search_medication_label)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                }
            }

            if (!isLoading && query.length >= 3 && medications.isEmpty()) {
                Text(
                    text = stringResource(R.string.custom_medication_prompt),
                    color = Color.Blue,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (selectedMedication == null) {
                LazyColumn(
                    modifier = Modifier
                        .padding(bottom = 80.dp)
                ) {
                    items(medications) { med ->
                        Text(
                            text = med.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable { onMedicationSelected(med) },
                            color = Color.Unspecified
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Selecionado: ${selectedMedication.name}",
                    color = Color.Blue
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
                Button(
                    onClick = onNextClick,
                    enabled = selectedMedication != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Próximo")
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun MedicationSearchScreenPreview() {
    var query by remember { mutableStateOf("Par") }
    var selectedMedication by remember { mutableStateOf<Medication?>(null) }

    val fakeMedications = listOf(
        Medication(id = "1", name = "Paracetamol"),
        Medication(id = "2", name = "Dipirona")
    )

    MedicationSearchScreen(
        assistedId = "01111",
        assistedName = "João da Silva",
        query = query,
        isLoading = false,
        medications = fakeMedications,
        selectedMedication = selectedMedication,
        onQueryChange = { query = it },
        onMedicationSelected = { selectedMedication = it },
        onNextClick = { },
        onBackClick = {}
    )
}
