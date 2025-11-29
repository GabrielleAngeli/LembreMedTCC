package br.ifsp.lembremed.home.domain.usecase

import br.ifsp.lembremed.home.data.model.Medication
import br.ifsp.lembremed.home.domain.repository.HomeRepository

class GetMedicationsUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(assistedId: String): List<Medication> {
        return repository.getMedicationsForAssisted(assistedId)
    }
}