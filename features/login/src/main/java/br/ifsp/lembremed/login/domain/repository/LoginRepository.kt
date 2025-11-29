package br.ifsp.lembremed.login.domain.repository

interface LoginRepository {
    suspend fun login(email: String, password: String): Result<String>
    suspend fun loginAssisted(email: String, password: String): Result<String>
    suspend fun resetPassword(email: String): Result<Unit>
}
