package br.ifsp.lembremed.profile.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.profile.presentation.components.EditNameBottomSheet
import br.ifsp.lembremed.profile.presentation.components.EditPasswordBottomSheet
import br.ifsp.lembremed.profile.presentation.viewmodel.ProfileState
import br.ifsp.lembremed.profile.presentation.viewmodel.ProfileViewModel
import br.ifsp.lembremed.profile.presentation.viewmodel.UpdateState
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userId: String,
    viewModel: ProfileViewModel = koinViewModel(),
    onBackClick: () -> Unit = {},
    onDataChanged: () -> Unit = {}
) {
    val profileState by viewModel.profileState.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    val profileDataChanged by viewModel.profileDataChanged.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showEditNameSheet by remember { mutableStateOf(false) }
    var showEditPasswordSheet by remember { mutableStateOf(false) }

    // Carregar dados do usuário
    LaunchedEffect(userId) {
        viewModel.loadUserData(userId)
    }

    // Notificar quando dados foram alterados
    LaunchedEffect(profileDataChanged) {
        if (profileDataChanged) {
            onDataChanged()
            viewModel.resetProfileDataChanged()
        }
    }

    // Observar estado de atualização
    LaunchedEffect(updateState) {
        when (val state = updateState) {
            is UpdateState.Success -> {
                // Fechar os BottomSheets ANTES de mostrar o snackbar
                showEditNameSheet = false
                showEditPasswordSheet = false

                // Mostrar mensagem de sucesso com Snackbar
                snackbarHostState.showSnackbar(state.message)

                // Resetar o estado
                viewModel.resetUpdateState()
            }
            is UpdateState.Error -> {
                // Mostrar mensagem de erro com Toast (mantém o BottomSheet aberto)
                Toast.makeText(
                    context,
                    state.message,
                    Toast.LENGTH_LONG
                ).show()

                // Resetar o estado
                viewModel.resetUpdateState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (val state = profileState) {
                is ProfileState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is ProfileState.Success -> {
                    // Card Nome
                    ProfileInfoCard(
                        title = "Nome",
                        value = state.name,
                        onClick = { showEditNameSheet = true }
                    )

                    // Card Email (não editável)
                    ProfileInfoCard(
                        title = "Email",
                        value = state.email,
                        onClick = null
                    )

                    // Card Senha
                    ProfileInfoCard(
                        title = "Senha",
                        value = "••••••••",
                        onClick = { showEditPasswordSheet = true }
                    )

                    // Card Tipo de Conta (não editável)
                    ProfileInfoCard(
                        title = "Tipo de conta",
                        value = if (state.isCaregiver) "Cuidador" else "Assistido",
                        onClick = null
                    )

                    // BottomSheets
                    if (showEditNameSheet) {
                        EditNameBottomSheet(
                            currentName = state.name,
                            isLoading = updateState is UpdateState.Loading,
                            onDismiss = {
                                showEditNameSheet = false
                                viewModel.resetUpdateState()
                            },
                            onConfirm = { newName ->
                                viewModel.updateName(userId, newName)
                            }
                        )
                    }

                    if (showEditPasswordSheet) {
                        EditPasswordBottomSheet(
                            isLoading = updateState is UpdateState.Loading,
                            onDismiss = {
                                showEditPasswordSheet = false
                                viewModel.resetUpdateState()
                            },
                            onConfirm = { currentPass, newPass, confirmPass ->
                                viewModel.updatePassword(currentPass, newPass, confirmPass)
                            }
                        )
                    }
                }

                is ProfileState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                ProfileState.Initial -> {}
            }
        }
    }
}

@Composable
fun ProfileInfoCard(
    title: String,
    value: String,
    onClick: (() -> Unit)?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }

            if (onClick != null) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
