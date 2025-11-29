package br.ifsp.lembremed.welcome.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.core.session.SessionManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SplashViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    sealed class NavigationEvent {
        object NavigateToWelcome : NavigationEvent()
        object NavigateToHome : NavigationEvent()
        object NavigateToAssistedHome : NavigationEvent()
        object None : NavigationEvent()
    }

    private val _navigationEvent = MutableStateFlow<NavigationEvent>(NavigationEvent.None)
    val navigationEvent: StateFlow<NavigationEvent> = _navigationEvent

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        viewModelScope.launch {
            // Simula um pequeno delay para mostrar a splash screen
            kotlinx.coroutines.delay(1500)

            val currentUser = FirebaseAuth.getInstance().currentUser
            _isLoading.value = false

            _navigationEvent.value = when {
                currentUser == null -> NavigationEvent.NavigateToWelcome
                sessionManager.userType.value == br.ifsp.lembremed.core.session.UserType.ASSISTED ->
                    NavigationEvent.NavigateToAssistedHome
                else -> NavigationEvent.NavigateToHome
            }
        }
    }
}
