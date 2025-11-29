package br.ifsp.lembremed.settings.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembred.core.database.DatabaseManager
import br.ifsp.lembremed.core.session.SessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SettingsViewModel(
    private val sessionManager: SessionManager,
    private val databaseManager: DatabaseManager
) : ViewModel() {

    private val _navigationEvent = MutableStateFlow<NavigationEvent?>(null)
    val navigationEvent: StateFlow<NavigationEvent?> = _navigationEvent.asStateFlow()

    private val _userState = MutableStateFlow<UserState>(UserState.Loading)
    val userState: StateFlow<UserState> = _userState.asStateFlow()

    init {
        loadUserInfo()
    }

    private fun loadUserInfo() {
        viewModelScope.launch {
            try {
                val userId = sessionManager.getUserId()
                if (userId != null) {
                    val userDoc = FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(userId)
                        .get()
                        .await()

                    val name = userDoc.getString("name") ?: ""
                    val email = userDoc.getString("email") ?: ""

                    _userState.value = UserState.Success(name, email)
                } else {
                    _userState.value = UserState.Error("Usuário não encontrado")
                }
            } catch (e: Exception) {
                _userState.value = UserState.Error(e.message ?: "Erro ao carregar dados")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                databaseManager.clearAllData()
                FirebaseAuth.getInstance().signOut()
                sessionManager.clearSession()
                _navigationEvent.value = NavigationEvent.NavigateToWelcome
            } catch (e: Exception) {
                FirebaseAuth.getInstance().signOut()
                sessionManager.clearSession()
                _navigationEvent.value = NavigationEvent.NavigateToWelcome
            }
        }
    }

    fun navigateToTreatments() {
        _navigationEvent.value = NavigationEvent.NavigateToTreatments
    }

    fun navigateToDispenserConfig() {
        _navigationEvent.value = NavigationEvent.NavigateToDispenserConfig
    }

    fun navigateToProfile() {
        _navigationEvent.value = NavigationEvent.NavigateToProfile
    }

    fun onNavigationHandled() {
        _navigationEvent.value = null
    }

    fun refreshUserData() {
        loadUserInfo()
    }

    sealed class NavigationEvent {
        object NavigateToTreatments : NavigationEvent()
        object NavigateToDispenserConfig : NavigationEvent()
        object NavigateToProfile : NavigationEvent()
        object NavigateToWelcome : NavigationEvent()
    }

    sealed class UserState {
        object Loading : UserState()
        data class Success(val name: String, val email: String) : UserState()
        data class Error(val message: String) : UserState()
    }
}
