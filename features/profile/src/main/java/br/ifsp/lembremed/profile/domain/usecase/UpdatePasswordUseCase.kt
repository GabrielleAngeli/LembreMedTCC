package br.ifsp.lembremed.profile.domain.usecase

import br.ifsp.lembremed.profile.domain.repository.ProfileRepository

class UpdatePasswordUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Result<Unit> {
        if (currentPassword.isBlank()) {
            return Result.failure(Exception("Senha atual não pode estar vazia"))
        }

        if (newPassword.isBlank()) {
            return Result.failure(Exception("Nova senha não pode estar vazia"))
        }

        if (newPassword.length < 6) {
            return Result.failure(Exception("A senha deve ter no mínimo 6 caracteres"))
        }

        if (newPassword != confirmPassword) {
            return Result.failure(Exception("As senhas não coincidem"))
        }

        if (currentPassword == newPassword) {
            return Result.failure(Exception("A nova senha deve ser diferente da atual"))
        }

        return repository.updatePassword(currentPassword, newPassword)
    }
}

