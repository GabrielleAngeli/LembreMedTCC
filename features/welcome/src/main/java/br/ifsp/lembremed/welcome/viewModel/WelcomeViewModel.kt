package br.ifsp.lembremed.welcome.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _navigationEvent = MutableStateFlow<String?>(null)
    val navigationEvent: StateFlow<String?> get() = _navigationEvent

    // Função que dispara a navegação para a próxima tela (Home)
    fun navigateToHome() {
        _navigationEvent.value = "home"
    }

    // Função para resetar o evento de navegação após ser tratado
    fun onNavigationHandled() {
        _navigationEvent.value = null
    }
}