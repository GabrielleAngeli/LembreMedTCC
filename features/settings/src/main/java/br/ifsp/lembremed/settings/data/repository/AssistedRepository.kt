package br.ifsp.lembremed.settings.data.repository

import br.ifsp.lembremed.settings.data.model.Assisted
import br.ifsp.lembremed.settings.data.model.TreatmentAlarm

interface AssistedRepository {

    suspend fun getAssistedList(): List<Assisted>

    suspend fun getAssistedTreatments(assistedId: String): List<TreatmentAlarm>
}
