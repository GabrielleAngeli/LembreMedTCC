package br.ifsp.lembremed.settings.data.repository

import br.ifsp.lembremed.settings.data.datasource.AssistedDataSource
import br.ifsp.lembremed.settings.data.model.Assisted
import br.ifsp.lembremed.settings.data.model.TreatmentAlarm

class AssistedRepositoryImpl(
    private val dataSource: AssistedDataSource
) : AssistedRepository {

    override suspend fun getAssistedList(): List<Assisted> {
        return dataSource.getAssistedList()
    }

    override suspend fun getAssistedTreatments(assistedId: String): List<TreatmentAlarm> {
        return dataSource.getAssistedTreatments(assistedId)
    }
}
