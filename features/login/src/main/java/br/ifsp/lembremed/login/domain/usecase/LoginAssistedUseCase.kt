package br.ifsp.lembremed.login.domain.usecase

import br.ifsp.lembremed.login.domain.repository.LoginRepository

class LoginAssistedUseCase(
    private val repository: LoginRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<String> {
        return repository.loginAssisted(email, password)
    }
}
