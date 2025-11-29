package br.ifsp.lembremed.login.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import br.ifsp.lembremed.login.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterHeaderComponent(
    titleAppBar: Int,
    onBackClick: () -> Unit = {}
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xffc8d6c8),
            titleContentColor = Color.Black,
        ),
        navigationIcon = {
            IconButton(onClick = { onBackClick() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar"
                )
            }
        },
        title = {
            Text(stringResource(titleAppBar))
        }
    )
}

@Preview
@Composable
fun RegisterHeaderPreview() {
    RegisterHeaderComponent(titleAppBar = R.string.register_title)
}
