package br.ifsp.lembremed.login.domain.repository

import br.ifsp.lembremed.login.data.model.User

interface RegisterRepository {
    suspend fun registerUser(user: User): Result<String>
}
