package br.ifsp.lembremed.welcome.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WelcomeTextComponent() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Bem vindo ao LembreMed!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 30.dp)
        )
        Text(
            text = "Entre como um dos dois tipos de usuário abaixo e tenha acesso as nossas funcionalidades",
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 20.dp)
        )
    }

}

@Composable
@Preview
fun WelcomeTextComponentPreview() {
    WelcomeTextComponent()
}