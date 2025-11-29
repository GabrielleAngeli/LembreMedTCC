package br.ifsp.lembremed.login.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.login.R

@Composable
fun LoginInputComponent(
    enabled: Boolean = true,
    onClickLogin: (String, String) -> Unit = { _, _ -> },
    onClickRegister: () -> Unit = {},
    onClickForgotPassword: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = stringResource(R.string.login_button),
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.align(Alignment.Start)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(text = stringResource(R.string.login_username_hint)) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(text = stringResource(R.string.login_password_hint)) },
            enabled = enabled,
            visualTransformation = PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { onClickForgotPassword() }) {
                    Text(text = stringResource(R.string.login_forgot_password))
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { onClickLogin(email, password) },
            enabled = enabled && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(Color(0xFF4CAF50))
        ) {
            Text(text = stringResource(R.string.login_button), color = Color.White)
        }

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Não tem uma conta? ")
            Text(
                text = "Cadastrar",
                color = Color(0xFF4CAF50),
                modifier = Modifier.clickable { onClickRegister() }
            )
        }
    }
}

@Preview
@Composable
fun LoginInputComponentPreview() {
    LoginInputComponent()
}