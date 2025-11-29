package br.ifsp.lembremed.assistedDetails.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembred.core.ui.components.Header
import br.ifsp.lembremed.assistedDetails.R
import br.ifsp.lembremed.assistedDetails.presentation.components.CustomTextField
import br.ifsp.lembremed.assistedDetails.presentation.viewmodel.AssistedDetailsViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistedDetailsScreen(
    assistedId: String,
    viewModel: AssistedDetailsViewModel = koinViewModel(),
    onFinish: () -> Unit = {}
) {
    LaunchedEffect(assistedId) {
        viewModel.loadAssisted(assistedId)
    }

    val assisted by viewModel.assisted.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        Header(
            title = stringResource(R.string.medication_registration_details_title),
            onBackClick = {}
        )
        assisted?.let { data ->
            var name by remember { mutableStateOf(data.name) }
            var email by remember { mutableStateOf(data.email) }

            Column(modifier = Modifier.padding(16.dp)) {
                CustomTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Nome"
                )
                Spacer(modifier = Modifier.height(8.dp))
                CustomTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email"
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    Button(onClick = {
                        viewModel.updateAssisted(data.copy(name = name, email = email)) {
                            onFinish()
                        }
                    }) {
                        Text("Salvar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            viewModel.deleteAssisted(data.id) {
                                onFinish()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Excluir")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AssistedDetailsScreenPreview() {
    AssistedDetailsScreenPreviewContent()
}

@Composable
fun AssistedDetailsScreenPreviewContent() {
    AssistedDetailsScreen(
        assistedId = "123",
        onFinish = { println("Finished") }
    )
}
