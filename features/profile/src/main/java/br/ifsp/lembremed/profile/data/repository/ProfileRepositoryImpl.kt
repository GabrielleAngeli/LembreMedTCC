package br.ifsp.lembremed.profile.data.repository

import br.ifsp.lembremed.profile.data.datasource.ProfileDataSource
import br.ifsp.lembremed.profile.domain.repository.ProfileRepository

class ProfileRepositoryImpl(
    private val dataSource: ProfileDataSource
) : ProfileRepository {

    override suspend fun updateName(userId: String, newName: String): Result<Unit> {
        return dataSource.updateName(userId, newName)
    }

    override suspend fun updatePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return dataSource.updatePassword(currentPassword, newPassword)
    }

    override suspend fun getUserData(userId: String): Result<Map<String, Any?>> {
        return dataSource.getUserData(userId)
    }
}
