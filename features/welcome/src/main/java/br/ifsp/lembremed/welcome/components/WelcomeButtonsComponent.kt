package br.ifsp.lembremed.welcome.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ifsp.lembremed.welcome.R

@Composable
fun LoginButtonsComponent(buttonTitle: Int, enabled: Boolean, onClick: () -> Unit) {
    Column {
        ElevatedButton(
            onClick = onClick,
            modifier = Modifier.padding(bottom = 16.dp),
            enabled = enabled,
            colors = ButtonColors(
                contentColor = Color(0xff218838),
                containerColor = Color(0xff218838),
                disabledContainerColor = Color(0xffc8d6c8),
                disabledContentColor = Color(0xffc8d6c8)
            )
        ) {
            Text(
                text = stringResource(buttonTitle),
                style = TextStyle(
                    fontSize = 16.sp,
                    color = Color.White
                )
            )
        }

    }
}

@Preview
@Composable
fun LoginButtonsComponentPreview_disabled() {
    LoginButtonsComponent(
        buttonTitle = R.string.welcome_caregiver_button,
        enabled = false,
        onClick = {})
}

@Preview
@Composable
fun LoginButtonsComponentPreview_enabled() {
    LoginButtonsComponent(
        buttonTitle = R.string.welcome_caregiver_button,
        enabled = true,
        onClick = {})
}