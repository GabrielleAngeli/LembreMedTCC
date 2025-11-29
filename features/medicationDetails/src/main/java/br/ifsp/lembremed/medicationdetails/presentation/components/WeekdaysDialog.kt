package br.ifsp.lembremed.medicationdetails.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Item de dia da semana para o diálogo de seleção
 * @param day Nome do dia da semana
 * @param isSelected Flag indicando se o dia está selecionado
 * @param onSelectionChanged Callback para quando a seleção do dia for alterada
 */
@Composable
fun WeekdayItem(
    day: String,
    isSelected: Boolean,
    onSelectionChanged: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                shape = RoundedCornerShape(Dimens.BorderRadius)
            )
            .clickable { onSelectionChanged(!isSelected) }
            .padding(Dimens.DefaultPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(day)
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(Dimens.CheckmarkSize)
                    .background(
                        MaterialTheme.colorScheme.primary,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", color = Color.White)
            }
        }
    }
}

/**
 * Diálogo para seleção de dias da semana
 * @param daysOfWeek Lista com os nomes dos dias da semana
 * @param selectedWeekdays Lista com os dias da semana já selecionados
 * @param onWeekdaysSelected Callback para quando os dias da semana forem selecionados
 * @param onDismiss Callback para quando o diálogo for fechado
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekdaysDialog(
    daysOfWeek: List<String>,
    selectedWeekdays: List<String>,
    onWeekdaysSelected: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    // Usamos uma cópia local para gerenciar o estado durante a edição
    // Apenas quando o usuário clicar em Confirmar que enviamos para a tela principal
    var dialogWeekdays by remember { mutableStateOf<List<String>>(emptyList()) }

    // Inicializar dias já selecionados sempre que o diálogo é aberto
    // Isso garante que mostramos sempre os dias salvos no Firebase e não as alterações temporárias
    LaunchedEffect(selectedWeekdays) {
        dialogWeekdays = Utils.processWeekdaysList(selectedWeekdays)
    }
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.DefaultPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Selecione os dias da semana:",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(Dimens.SmallPadding))

                daysOfWeek.forEach { day ->
                    val isSelected = dialogWeekdays.contains(day)
                    WeekdayItem(
                        day = day,
                        isSelected = isSelected,
                        onSelectionChanged = { selected ->
                            dialogWeekdays = if (selected) {
                                dialogWeekdays + day
                            } else {
                                dialogWeekdays.filter { it != day }
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.DefaultPadding))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = {
                            // Cancelar significa descartar todas as alterações feitas no diálogo
                            onDismiss()
                        }
                    ) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = {
                            // Só atualizamos o estado no ViewModel quando o usuário confirmar
                            onWeekdaysSelected(dialogWeekdays)
                            onDismiss()
                        }
                    ) {
                        Text("Confirmar")
                    }
                }
            }
        }
}
