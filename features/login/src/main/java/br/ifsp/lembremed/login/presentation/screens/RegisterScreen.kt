package br.ifsp.lembremed.login.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.login.R
import br.ifsp.lembremed.login.presentation.components.RegisterHeaderComponent
import br.ifsp.lembremed.login.presentation.components.RegisterIconComponent
import br.ifsp.lembremed.login.presentation.components.RegisterInputComponent
import br.ifsp.lembremed.login.presentation.viewmodel.RegisterViewModel
import br.ifsp.lembremed.login.presentation.viewmodel.RegistrationState
import org.koin.androidx.compose.koinViewModel

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel = koinViewModel(),
    onRegistrationComplete: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val registrationState by viewModel.registrationState.collectAsState()

    LaunchedEffect(registrationState) {
        if (registrationState is RegistrationState.Success) {
            onRegistrationComplete()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RegisterHeaderComponent(
            titleAppBar = R.string.register_title,
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 30.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RegisterIconComponent()
            RegisterInputComponent(
                enabled = registrationState !is RegistrationState.Loading,
                onClickRegister = { name, email, password, isCaregiver ->
                    viewModel.register(name, email, password, isCaregiver)
                }
            )

            if (registrationState is RegistrationState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (registrationState is RegistrationState.Error) {
                Text(
                    text = (registrationState as RegistrationState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun RegisterScreenPreview() {
    RegisterScreen()
}
