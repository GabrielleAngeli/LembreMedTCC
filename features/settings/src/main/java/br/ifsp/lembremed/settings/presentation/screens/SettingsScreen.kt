package br.ifsp.lembremed.settings.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembred.core.ui.components.Header
import br.ifsp.lembremed.settings.R
import br.ifsp.lembremed.settings.presentation.components.DispenserConfigCard
import br.ifsp.lembremed.settings.presentation.components.LogoutCard
import br.ifsp.lembremed.settings.presentation.components.ProfileCard
import br.ifsp.lembremed.settings.presentation.components.TreatmentsCard
import br.ifsp.lembremed.settings.presentation.viewmodel.SettingsViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onTreatmentsClick: () -> Unit = {},
    onDispenserConfigClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    isAssisted: Boolean = false,
    onBackClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    shouldRefreshUserData: Boolean = false,
    viewModel: SettingsViewModel = koinViewModel()
) {
    // Recarregar dados do usuário APENAS quando shouldRefreshUserData for true
    LaunchedEffect(shouldRefreshUserData) {
        if (shouldRefreshUserData) {
            viewModel.refreshUserData()
        }
    }

    val navigationEvent by viewModel.navigationEvent.collectAsState()
    val userState by viewModel.userState.collectAsState()

    LaunchedEffect(navigationEvent) {
        navigationEvent?.let { event ->
            when (event) {
                is SettingsViewModel.NavigationEvent.NavigateToTreatments -> {
                    onTreatmentsClick()
                    viewModel.onNavigationHandled()
                }
                is SettingsViewModel.NavigationEvent.NavigateToDispenserConfig -> {
                    onDispenserConfigClick()
                    viewModel.onNavigationHandled()
                }
                is SettingsViewModel.NavigationEvent.NavigateToProfile -> {
                    onProfileClick()
                    viewModel.onNavigationHandled()
                }
                is SettingsViewModel.NavigationEvent.NavigateToWelcome -> {
                    onLogout()
                    viewModel.onNavigationHandled()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Header(
            title = stringResource(R.string.settings_title),
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Profile Card
            when (val state = userState) {
                is SettingsViewModel.UserState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(16.dp)
                    )
                }
                is SettingsViewModel.UserState.Success -> {
                    ProfileCard(
                        userName = state.name,
                        email = state.email,
                        onClick = { viewModel.navigateToProfile() }
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
                is SettingsViewModel.UserState.Error -> {
                    // Não exibe nada se houver erro, apenas continua com os outros cards
                }
            }

            if(!isAssisted) {
                TreatmentsCard(
                    onClick = { viewModel.navigateToTreatments() }
                )

                DispenserConfigCard(
                    onClick = { viewModel.navigateToDispenserConfig() }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LogoutCard(
                onClick = { viewModel.logout() }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    SettingsScreen()
}
