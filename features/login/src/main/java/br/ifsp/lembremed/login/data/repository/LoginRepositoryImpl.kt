package br.ifsp.lembremed.login.data.repository

import br.ifsp.lembremed.login.data.datasource.LoginDataSource
import br.ifsp.lembremed.login.domain.repository.LoginRepository

class LoginRepositoryImpl(
    private val dataSource: LoginDataSource
) : LoginRepository {
    override suspend fun login(email: String, password: String): Result<String> {
        return dataSource.login(email, password)
    }

    override suspend fun loginAssisted(email: String, password: String): Result<String> {
        return dataSource.loginAssisted(email, password)
    }

    override suspend fun resetPassword(email: String): Result<Unit> {
        return dataSource.resetPassword(email)
    }
}
