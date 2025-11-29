package br.ifsp.lembremed.features.assistedhome.domain.usecase

import kotlinx.coroutines.flow.Flow
import br.ifsp.lembremed.features.assistedhome.domain.repository.AssistedHomeRepository

class GetUserNameUseCase(
    private val repository: AssistedHomeRepository
) {
    suspend operator fun invoke(): Flow<String> {
        return repository.getUserName()
    }
}
