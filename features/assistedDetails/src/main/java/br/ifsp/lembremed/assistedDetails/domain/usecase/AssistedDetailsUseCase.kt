package br.ifsp.lembremed.assistedDetails.domain.usecase

import br.ifsp.lembremed.assistedDetails.data.model.Assisted
import br.ifsp.lembremed.assistedDetails.domain.repository.AssistedDetailsRepository

class AssistedDetailsUseCase(
    private val repository: AssistedDetailsRepository
) {
    suspend fun getAssistedById(id: String) = repository.getAssistedById(id)
    suspend fun updateAssisted(assisted: Assisted) = repository.updateAssisted(assisted)
    suspend fun deleteAssisted(id: String) = repository.deleteAssisted(id)
}