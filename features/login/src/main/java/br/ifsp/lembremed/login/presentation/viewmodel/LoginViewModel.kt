package br.ifsp.lembremed.login.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.core.session.SessionManager
import br.ifsp.lembremed.core.session.UserType
import br.ifsp.lembremed.login.domain.usecase.LoginAssistedUseCase
import br.ifsp.lembremed.login.domain.usecase.LoginUseCase
import br.ifsp.lembremed.login.domain.usecase.ResetPasswordUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val loginAssistedUseCase: LoginAssistedUseCase,
    private val sessionManager: SessionManager,
    private val resetPasswordUseCase: ResetPasswordUseCase
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Initial)
    val loginState = _loginState.asStateFlow()

    private val _resetPasswordState = MutableStateFlow<ResetPasswordState>(ResetPasswordState.Initial)
    val resetPasswordState = _resetPasswordState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            loginUseCase(email, password).fold(
                onSuccess = { userId ->
                    sessionManager.createSession(userId, UserType.CAREGIVER)
                    _loginState.value = LoginState.Success(userId, isCaregiver = true)
                },
                onFailure = { exception ->
                    _loginState.value = LoginState.Error(exception.message ?: "Erro no login")
                }
            )
        }
    }

    fun loginAssisted(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            loginAssistedUseCase(email, password).fold(
                onSuccess = { userId ->
                    sessionManager.createSession(userId, UserType.ASSISTED)
                    _loginState.value = LoginState.Success(userId, isCaregiver = false)
                },
                onFailure = { exception ->
                    _loginState.value = LoginState.Error(exception.message ?: "Erro no login")
                }
            )
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _resetPasswordState.value = ResetPasswordState.Loading

            resetPasswordUseCase(email).fold(
                onSuccess = {
                    _resetPasswordState.value = ResetPasswordState.Success
                },
                onFailure = { exception ->
                    _resetPasswordState.value = ResetPasswordState.Error(
                        exception.message ?: "Erro ao enviar email de recuperação"
                    )
                }
            )
        }
    }

    fun resetResetPasswordState() {
        _resetPasswordState.value = ResetPasswordState.Initial
    }
}

sealed class LoginState {
    object Initial : LoginState()
    object Loading : LoginState()
    data class Success(val userId: String, val isCaregiver: Boolean) : LoginState()
    data class Error(val message: String) : LoginState()
}

sealed class ResetPasswordState {
    object Initial : ResetPasswordState()
    object Loading : ResetPasswordState()
    object Success : ResetPasswordState()
    data class Error(val message: String) : ResetPasswordState()
}
