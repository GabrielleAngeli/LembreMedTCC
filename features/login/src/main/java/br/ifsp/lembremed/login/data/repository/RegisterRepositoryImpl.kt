package br.ifsp.lembremed.login.data.repository

import br.ifsp.lembremed.login.data.datasource.RegisterRemoteDataSource
import br.ifsp.lembremed.login.data.model.User
import br.ifsp.lembremed.login.domain.repository.RegisterRepository

class RegisterRepositoryImpl(
    private val remoteDataSource: RegisterRemoteDataSource
) : RegisterRepository {
    override suspend fun registerUser(user: User): Result<String> {
        return remoteDataSource.registerUser(user)
    }
}
