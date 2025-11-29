package br.ifsp.lembremed.login.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.login.R

@Composable
fun RegisterIconComponent() {
    Image(
        painter = painterResource(id = R.drawable.pilulas),
        contentDescription = "Logo cápsulas",
        modifier = Modifier
            .size(120.dp)
            .padding(bottom = 16.dp)
    )
}

@Preview
@Composable
fun RegisterIconComponentPreview() {
    RegisterIconComponent()
}
