package br.ifsp.lembremed.profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.profile.domain.usecase.GetUserDataUseCase
import br.ifsp.lembremed.profile.domain.usecase.UpdateNameUseCase
import br.ifsp.lembremed.profile.domain.usecase.UpdatePasswordUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val updateNameUseCase: UpdateNameUseCase,
    private val updatePasswordUseCase: UpdatePasswordUseCase,
    private val getUserDataUseCase: GetUserDataUseCase
) : ViewModel() {

    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Initial)
    val profileState = _profileState.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Initial)
    val updateState = _updateState.asStateFlow()

    private val _profileDataChanged = MutableStateFlow<Boolean>(false)
    val profileDataChanged = _profileDataChanged.asStateFlow()

    fun loadUserData(userId: String) {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading

            getUserDataUseCase(userId).fold(
                onSuccess = { data ->
                    _profileState.value = ProfileState.Success(
                        name = data["name"] as? String ?: "",
                        email = data["email"] as? String ?: "",
                        isCaregiver = data["isCaregiver"] as? Boolean ?: true
                    )
                },
                onFailure = { exception ->
                    _profileState.value = ProfileState.Error(
                        exception.message ?: "Erro ao carregar dados"
                    )
                }
            )
        }
    }

    fun updateName(userId: String, newName: String) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Loading

            updateNameUseCase(userId, newName).fold(
                onSuccess = {
                    _updateState.value = UpdateState.Success("Nome atualizado com sucesso")
                    _profileDataChanged.value = true // Marca que houve alteração
                    loadUserData(userId) // Recarrega os dados
                },
                onFailure = { exception ->
                    _updateState.value = UpdateState.Error(
                        exception.message ?: "Erro ao atualizar nome"
                    )
                }
            )
        }
    }

    fun updatePassword(currentPassword: String, newPassword: String, confirmPassword: String) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Loading

            updatePasswordUseCase(currentPassword, newPassword, confirmPassword).fold(
                onSuccess = {
                    _updateState.value = UpdateState.Success("Senha atualizada com sucesso")
                },
                onFailure = { exception ->
                    _updateState.value = UpdateState.Error(
                        exception.message ?: "Erro ao atualizar senha"
                    )
                }
            )
        }
    }

    fun resetUpdateState() {
        _updateState.value = UpdateState.Initial
    }

    fun resetProfileDataChanged() {
        _profileDataChanged.value = false
    }
}

sealed class ProfileState {
    object Initial : ProfileState()
    object Loading : ProfileState()
    data class Success(
        val name: String,
        val email: String,
        val isCaregiver: Boolean
    ) : ProfileState()
    data class Error(val message: String) : ProfileState()
}

sealed class UpdateState {
    object Initial : UpdateState()
    object Loading : UpdateState()
    data class Success(val message: String) : UpdateState()
    data class Error(val message: String) : UpdateState()
}
