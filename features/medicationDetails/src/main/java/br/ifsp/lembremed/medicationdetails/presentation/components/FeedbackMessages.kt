package br.ifsp.lembremed.medicationdetails.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Componente para exibir mensagem de sucesso
 * @param message Mensagem a ser exibida
 * @param onClear Callback para limpar a mensagem após o tempo de exibição
 */
@Composable
fun SuccessMessage(
    message: String,
    onClear: () -> Unit
) {
    Spacer(modifier = Modifier.height(Dimens.SmallPadding))
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = AppColors.SuccessText,
        modifier = Modifier
            .fillMaxWidth()
            .padding(Dimens.SmallPadding)
            .background(AppColors.SuccessBackground, RoundedCornerShape(4.dp))
            .padding(Dimens.SmallPadding)
    )

    LaunchedEffect(message) {
        kotlinx.coroutines.delay(3000)
        onClear()
    }
}

/**
 * Componente para exibir mensagem de erro
 * @param message Mensagem a ser exibida
 * @param onClear Callback para limpar a mensagem após o tempo de exibição
 */
@Composable
fun ErrorMessage(
    message: String,
    onClear: () -> Unit
) {
    Spacer(modifier = Modifier.height(Dimens.SmallPadding))
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = AppColors.ErrorText,
        modifier = Modifier
            .fillMaxWidth()
            .padding(Dimens.SmallPadding)
            .background(AppColors.ErrorBackground, RoundedCornerShape(4.dp))
            .padding(Dimens.SmallPadding)
    )

    LaunchedEffect(message) {
        kotlinx.coroutines.delay(3000)
        onClear()
    }
}
