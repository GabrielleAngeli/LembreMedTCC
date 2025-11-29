package br.ifsp.lembremed.assistedDetails.domain.repository

import br.ifsp.lembremed.assistedDetails.data.model.Assisted

interface AssistedDetailsRepository {
    suspend fun getAssistedById(id: String): Assisted?
    suspend fun updateAssisted(assisted: Assisted): Boolean
    suspend fun deleteAssisted(id: String): Boolean
}