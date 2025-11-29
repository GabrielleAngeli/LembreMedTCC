package br.ifsp.lembremed.assistedregistration.data.repository

import br.ifsp.lembremed.assistedregistration.data.datasource.AssistedAuthDataSource
import br.ifsp.lembremed.assistedregistration.data.model.AssistedEntity
import br.ifsp.lembremed.assistedregistration.domain.repository.AssistedRegistrationRepository

class AssistedFirebaseAuthRepositoryImpl(
    private val assistedAuthDataSource: AssistedAuthDataSource
) : AssistedRegistrationRepository {

    override suspend fun registerAssisted(assistedEntity: AssistedEntity): Result<String> {
        return assistedAuthDataSource.registerAssisted(assistedEntity)
    }
}
