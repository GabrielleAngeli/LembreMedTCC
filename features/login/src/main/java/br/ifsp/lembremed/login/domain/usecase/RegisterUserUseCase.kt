package br.ifsp.lembremed.login.domain.usecase

import br.ifsp.lembremed.login.data.model.User
import br.ifsp.lembremed.login.domain.repository.RegisterRepository

class RegisterUserUseCase(
    private val repository: RegisterRepository
) {
    suspend operator fun invoke(user: User): Result<String> {
        return repository.registerUser(user)
    }
}
