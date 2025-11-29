package br.ifsp.lembremed.medicationfrequency.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.medicationfrequency.R

@Composable
fun NextButton(
    navigateToNextScreen: () -> Unit,
    enabled: Boolean = true
) {
    Button(
        onClick = { navigateToNextScreen() },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(8.dp),
        enabled = enabled
    ) {
        Text(stringResource(R.string.medication_frequency_next_button), color = Color.White)
    }
}

@Preview(showBackground = true)
@Composable
fun NextButtonPreview() {
    NextButton(navigateToNextScreen = {}, enabled = true)
}

@Preview(showBackground = true)
@Composable
fun NextButtonDisabledPreview() {
    NextButton(navigateToNextScreen = {}, enabled = false)
}