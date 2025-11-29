package br.ifsp.lembremed.login.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import br.ifsp.lembremed.login.R
import br.ifsp.lembremed.login.presentation.components.LoginHeaderComponent
import br.ifsp.lembremed.login.presentation.components.LoginIconComponent
import br.ifsp.lembremed.login.presentation.components.LoginInputComponent
import br.ifsp.lembremed.login.presentation.components.ResetPasswordDialog
import br.ifsp.lembremed.login.presentation.viewmodel.LoginState
import br.ifsp.lembremed.login.presentation.viewmodel.LoginViewModel
import br.ifsp.lembremed.login.presentation.viewmodel.ResetPasswordState
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = koinViewModel(),
    onLoginSuccess: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onClickRegister: () -> Unit = {},
    onWrongUserType: (String) -> Unit = {}
) {
    val loginState by viewModel.loginState.collectAsState()
    val resetPasswordState by viewModel.resetPasswordState.collectAsState()
    var showResetPasswordDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) {
            val successState = loginState as LoginState.Success

            if (successState.isCaregiver) {
                onLoginSuccess(successState.userId)
            } else {
                onWrongUserType("Esta conta é de um assistido. Por favor, use a tela de login apropriada.")
            }
        }
    }

    LaunchedEffect(resetPasswordState) {
        when (resetPasswordState) {
            is ResetPasswordState.Success -> {
                showResetPasswordDialog = false
                snackbarHostState.showSnackbar(
                    message = "Email de recuperação enviado! Verifique sua caixa de entrada."
                )
                viewModel.resetResetPasswordState()
            }
            is ResetPasswordState.Error -> {
                snackbarHostState.showSnackbar(
                    message = (resetPasswordState as ResetPasswordState.Error).message
                )
                viewModel.resetResetPasswordState()
            }
            else -> {}
        }
    }

    if (showResetPasswordDialog) {
        ResetPasswordDialog(
            isLoading = resetPasswordState is ResetPasswordState.Loading,
            onDismiss = {
                showResetPasswordDialog = false
                viewModel.resetResetPasswordState()
            },
            onConfirm = { email ->
                viewModel.resetPassword(email)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LoginHeaderComponent(
            titleRes = R.string.login_caregiver_button,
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
            LoginInputComponent(
                enabled = loginState !is LoginState.Loading,
                onClickLogin = { email, password ->
                    viewModel.login(email, password)
                },
                onClickRegister = onClickRegister,
                onClickForgotPassword = {
                    showResetPasswordDialog = true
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

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview
@Composable
fun LoginScreenPreview() {
    LoginScreen()
}