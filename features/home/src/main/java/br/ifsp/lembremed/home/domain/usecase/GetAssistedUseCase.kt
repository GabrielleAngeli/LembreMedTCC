package br.ifsp.lembremed.home.domain.usecase

import br.ifsp.lembremed.home.data.model.Assisted
import br.ifsp.lembremed.home.domain.repository.HomeRepository

class GetAssistedUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(): List<Assisted> {
        return repository.getAssisted()
    }
}