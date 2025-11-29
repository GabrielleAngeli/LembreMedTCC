package br.ifsp.lembremed.assistedregistration.presentation.viewmodel

import br.ifsp.lembremed.assistedregistration.util.ResourceProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.assisted.registration.R
import br.ifsp.lembremed.assistedregistration.data.model.AssistedEntity
import br.ifsp.lembremed.assistedregistration.domain.usecase.RegisterAssistedUseCase
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class AssistedRegistrationViewModel(
    private val registerAssistedUseCase: RegisterAssistedUseCase,
    private val resourceProvider: ResourceProvider
) : ViewModel() {

    private val _registrationState = MutableStateFlow<RegistrationState>(RegistrationState.Idle)
    val registrationState = _registrationState.asStateFlow()

    fun createAssisted(email: String, username: String, password: String) {
        viewModelScope.launch {
            try {
                val currentUser = FirebaseAuth.getInstance().currentUser
                val caregiverId = currentUser?.uid ?: run {
                    _registrationState.value = RegistrationState.Error(
                        resourceProvider.getString(R.string.error_user_not_logged_in)
                    )
                    return@launch
                }
                
                val assistedEntity = AssistedEntity(
                    id = UUID.randomUUID().toString(),
                    email = email,
                    username = username,
                    password = password,
                    caregiverId = caregiverId
                )
                
                val result = withContext(Dispatchers.IO) {
                    registerAssistedUseCase(assistedEntity)
                }
                
                _registrationState.value = result.fold(
                    onSuccess = { RegistrationState.Success },
                    onFailure = { error ->
                        RegistrationState.Error(
                            error.message ?: resourceProvider.getString(R.string.error_register_assisted)
                        )
                    }
                )
            } catch (e: Exception) {
                _registrationState.value = RegistrationState.Error(
                    e.message ?: resourceProvider.getString(R.string.error_unknown)
                )
            }
        }
    }
}

sealed class RegistrationState {
    object Idle : RegistrationState()
    object Success : RegistrationState()
    data class Error(val message: String) : RegistrationState()
}