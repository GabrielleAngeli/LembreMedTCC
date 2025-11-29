package br.ifsp.lembremed.login.domain.usecase

import br.ifsp.lembremed.login.domain.repository.LoginRepository

class ResetPasswordUseCase(
    private val repository: LoginRepository
) {
    suspend operator fun invoke(email: String): Result<Unit> {
        if (email.isBlank()) {
            return Result.failure(Exception("Email não pode estar vazio"))
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Result.failure(Exception("Email inválido"))
        }

        return repository.resetPassword(email)
    }
}

