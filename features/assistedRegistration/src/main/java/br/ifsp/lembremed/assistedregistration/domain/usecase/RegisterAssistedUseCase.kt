package br.ifsp.lembremed.assistedregistration.domain.usecase

import br.ifsp.lembremed.assistedregistration.data.model.AssistedEntity
import br.ifsp.lembremed.assistedregistration.domain.repository.AssistedRegistrationRepository

class RegisterAssistedUseCase(
    private val repository: AssistedRegistrationRepository
) {
    suspend operator fun invoke(assistedEntity: AssistedEntity): Result<String> {
        return repository.registerAssisted(assistedEntity)
    }
}