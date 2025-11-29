package br.ifsp.lembremed.login.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import br.ifsp.lembremed.login.presentation.components.AssistedLoginInputComponent
import br.ifsp.lembremed.login.presentation.components.LoginHeaderComponent
import br.ifsp.lembremed.login.presentation.components.LoginIconComponent
import br.ifsp.lembremed.login.presentation.viewmodel.LoginState
import br.ifsp.lembremed.login.presentation.viewmodel.LoginViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AssistedLoginScreen(
    viewModel: LoginViewModel = koinViewModel(),
    onLoginSuccess: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onWrongUserType: (String) -> Unit = {}
) {
    val loginState by viewModel.loginState.collectAsState()

    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) {
            val successState = loginState as LoginState.Success

            if (!successState.isCaregiver) {
                onLoginSuccess(successState.userId)
            } else {
                onWrongUserType("Esta conta é de um cuidador. Por favor, use a tela de login apropriada.")
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LoginHeaderComponent(
            titleRes = R.string.login_assisted_button,
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 30.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LoginIconComponent()
            AssistedLoginInputComponent(
                enabled = loginState !is LoginState.Loading,
                onClickLogin = { email, password ->
                    viewModel.loginAssisted(email, password)
                }
            )

            if (loginState is LoginState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (loginState is LoginState.Error) {
                Text(
                    text = (loginState as LoginState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun AssistedLoginScreenPreview() {
    AssistedLoginScreen()
}
