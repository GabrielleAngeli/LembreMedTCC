package br.ifsp.lembremed.home.data.repository

import br.ifsp.lembremed.home.data.datasource.HomeDataSource
import br.ifsp.lembremed.home.data.model.Assisted
import br.ifsp.lembremed.home.data.model.Medication
import br.ifsp.lembremed.home.domain.repository.HomeRepository

class HomeRepositoryImpl(
    private val dataSource: HomeDataSource
) : HomeRepository {
    override suspend fun getAssisted(): List<Assisted> {
        return dataSource.fetchAssisteds()
    }

    override suspend fun getMedicationsForAssisted(assistedId: String): List<Medication> {
        return dataSource.fetchMedicationsForAssisted(assistedId)
    }
}