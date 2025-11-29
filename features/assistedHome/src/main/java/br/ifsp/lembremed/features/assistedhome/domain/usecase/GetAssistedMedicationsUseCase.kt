package br.ifsp.lembremed.features.assistedhome.domain.usecase

import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import br.ifsp.lembremed.features.assistedhome.domain.repository.AssistedHomeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class GetAssistedMedicationsUseCase(
    private val repository: AssistedHomeRepository
) {
    suspend operator fun invoke(): Flow<List<Medication>> {
        return withContext(Dispatchers.IO) {
            repository.getMedicationsForAssisted()
        }
    }
}
