package br.ifsp.lembremed.assistedregistration.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ifsp.lembremed.assisted.registration.R
import br.ifsp.lembremed.assistedregistration.presentation.components.AssistedTextField
import br.ifsp.lembremed.assistedregistration.presentation.viewmodel.AssistedRegistrationViewModel
import br.ifsp.lembremed.assistedregistration.presentation.viewmodel.RegistrationState
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistedRegistrationScreen(
    onBackClick: () -> Unit = {},
    onRegistrationSuccess: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }


    val viewModel: AssistedRegistrationViewModel = koinViewModel()
    val context = LocalContext.current
    val registrationState by viewModel.registrationState.collectAsState()
    val successMessage = stringResource(R.string.success_assisted_registered)

    LaunchedEffect(registrationState) {
        when (registrationState) {
            is RegistrationState.Success -> {
                Toast.makeText(context, successMessage, Toast.LENGTH_LONG).show()
                onRegistrationSuccess()
            }
            is RegistrationState.Error -> {
                Toast.makeText(context, (registrationState as RegistrationState.Error).message, Toast.LENGTH_LONG).show()
            }
            RegistrationState.Idle -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.screen_title_assisted_registration)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack, 
                            contentDescription = stringResource(R.string.button_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF99C199))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.instruction_fill_data), fontSize = 16.sp)
            
            AssistedTextField(
                label = stringResource(R.string.label_assisted_name),
                value = username,
                onValueChange = { username = it }
            )
            AssistedTextField(
                label = stringResource(R.string.label_email),
                value = email,
                onValueChange = { email = it }
            )
            AssistedTextField(
                label = stringResource(R.string.label_create_password),
                value = password,
                onValueChange = { password = it },
                isPassword = true
            )
            AssistedTextField(
                label = stringResource(R.string.label_confirm_password),
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                isPassword = true
            )

            val errorPasswordsDontMatch = stringResource(R.string.error_passwords_dont_match)
            val errorFillAllFields = stringResource(R.string.error_fill_all_fields)
            val buttonLabel = stringResource(R.string.button_register_assisted)

            Button(
                onClick = {
                    if (password != confirmPassword) {
                        Toast.makeText(context, errorPasswordsDontMatch, Toast.LENGTH_LONG).show()
                        return@Button
                    }
                    if (email.isBlank() || username.isBlank() || password.isBlank()) {
                        Toast.makeText(context, errorFillAllFields, Toast.LENGTH_LONG).show()
                        return@Button
                    }
                    
                    viewModel.createAssisted(email, username, password)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Text(buttonLabel, color = Color.White)
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewAssistedRegistrationScreen() {
    AssistedRegistrationScreen(onBackClick = {})
}