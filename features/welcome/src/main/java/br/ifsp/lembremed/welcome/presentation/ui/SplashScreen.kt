package br.ifsp.lembremed.welcome.presentation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import br.ifsp.lembremed.welcome.presentation.viewmodel.SplashViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToAssistedHome: () -> Unit,
    viewModel: SplashViewModel = koinViewModel()
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val navigationEvent by viewModel.navigationEvent.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator()
        }
    }

    LaunchedEffect(navigationEvent) {
        when (navigationEvent) {
            SplashViewModel.NavigationEvent.NavigateToWelcome -> onNavigateToLogin()
            SplashViewModel.NavigationEvent.NavigateToHome -> onNavigateToHome()
            SplashViewModel.NavigationEvent.NavigateToAssistedHome -> onNavigateToAssistedHome()
            SplashViewModel.NavigationEvent.None -> {} // Não faz nada
        }
    }
}
