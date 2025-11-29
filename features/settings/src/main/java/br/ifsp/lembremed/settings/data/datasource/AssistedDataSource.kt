package br.ifsp.lembremed.settings.data.datasource

import br.ifsp.lembremed.settings.data.model.Assisted
import br.ifsp.lembremed.settings.data.model.TreatmentAlarm


interface AssistedDataSource {

    suspend fun getAssistedList(): List<Assisted>

    suspend fun getAssistedTreatments(assistedId: String): List<TreatmentAlarm>
}
