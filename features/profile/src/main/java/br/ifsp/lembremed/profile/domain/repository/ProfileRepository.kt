package br.ifsp.lembremed.profile.domain.repository

interface ProfileRepository {
    suspend fun updateName(userId: String, newName: String): Result<Unit>
    suspend fun updatePassword(currentPassword: String, newPassword: String): Result<Unit>
    suspend fun getUserData(userId: String): Result<Map<String, Any?>>
}
