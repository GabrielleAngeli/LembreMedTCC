package br.ifsp.lembremed.profile.domain.usecase

import br.ifsp.lembremed.profile.domain.repository.ProfileRepository

class UpdateNameUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(userId: String, newName: String): Result<Unit> {
        if (newName.isBlank()) {
            return Result.failure(Exception("Nome não pode estar vazio"))
        }

        if (newName.length < 3) {
            return Result.failure(Exception("Nome deve ter no mínimo 3 caracteres"))
        }

        return repository.updateName(userId, newName.trim())
    }
}

