package br.ifsp.lembremed.welcome.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.welcome.R
import br.ifsp.lembremed.welcome.components.LoginButtonsComponent
import br.ifsp.lembremed.welcome.components.WelcomeTextComponent

@Composable
fun WelcomeScreen(onClickCaregiver: () -> Unit = {}, onClickPatient: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.pilulas),
                contentDescription = "Logo cápsulas",
                modifier = Modifier
                    .size(150.dp)
                    .padding(bottom = 30.dp)
            )

            WelcomeTextComponent()
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            LoginButtonsComponent(
                buttonTitle = R.string.welcome_caregiver_button,
                enabled = true,
                onClick = { onClickCaregiver() }
            )
            LoginButtonsComponent(
                buttonTitle = R.string.welcome_assisted_button,
                enabled = true,
                onClick = { onClickPatient() }
            )
        }
    }
}

@Preview
@Composable
fun WelcomeScreenPreview() {
    WelcomeScreen()
}