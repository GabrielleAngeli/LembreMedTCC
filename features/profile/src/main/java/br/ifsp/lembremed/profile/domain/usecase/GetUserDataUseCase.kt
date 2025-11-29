package br.ifsp.lembremed.profile.domain.usecase

import br.ifsp.lembremed.profile.domain.repository.ProfileRepository

class GetUserDataUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(userId: String): Result<Map<String, Any?>> {
        return repository.getUserData(userId)
    }
}

