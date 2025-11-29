package br.ifsp.lembremed.login.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.login.data.model.User
import br.ifsp.lembremed.login.domain.usecase.RegisterUserUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val registerUserUseCase: RegisterUserUseCase
) : ViewModel() {

    private val _registrationState = MutableStateFlow<RegistrationState>(RegistrationState.Initial)
    val registrationState = _registrationState.asStateFlow()

    fun register(name: String, email: String, password: String, isCaregiver: Boolean) {
        viewModelScope.launch {
            _registrationState.value = RegistrationState.Loading

            val user = User(
                name = name,
                email = email,
                password = password,
                isCaregiver = isCaregiver
            )

            registerUserUseCase(user).fold(
                onSuccess = { userId ->
                    _registrationState.value = RegistrationState.Success(userId)
                },
                onFailure = { exception ->
                    _registrationState.value = RegistrationState.Error(exception.message ?: "Erro no cadastro")
                }
            )
        }
    }
}

sealed class RegistrationState {
    object Initial : RegistrationState()
    object Loading : RegistrationState()
    data class Success(val userId: String) : RegistrationState()
    data class Error(val message: String) : RegistrationState()
}
