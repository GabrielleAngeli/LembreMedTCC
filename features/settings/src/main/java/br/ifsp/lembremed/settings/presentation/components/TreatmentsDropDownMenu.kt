package br.ifsp.lembremed.settings.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import br.ifsp.lembremed.settings.data.model.Assisted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentsDropDownMenu(
    assistidos: List<Assisted>,
    onAssistedSelected: (Assisted) -> Unit = {},
    selectedAssisted: Assisted? = null
) {
    val options = assistidos.map { it.name }
    var selectedOption by remember {
        mutableStateOf<String?>(selectedAssisted?.name)
    }
    var expanded by remember { mutableStateOf(false) }

    if (options.isNotEmpty()) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = selectedOption ?: options.firstOrNull() ?: "Selecione um assistido",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(text = option) },
                        onClick = {
                            expanded = false
                            selectedOption = option
                            assistidos.firstOrNull { it.name == option }?.let {
                                onAssistedSelected(it)
                            }
                        }
                    )
                }
            }
        }
    } else {
        OutlinedTextField(
            value = "Nenhum assistido encontrado",
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(0.8f)
        )
    }
}
