package br.ifsp.lembremed.assistedregistration.domain.repository

import br.ifsp.lembremed.assistedregistration.data.model.AssistedEntity

interface AssistedRegistrationRepository {
    suspend fun registerAssisted(assistedEntity: AssistedEntity): Result<String>
}