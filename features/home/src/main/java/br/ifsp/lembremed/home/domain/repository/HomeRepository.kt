package br.ifsp.lembremed.home.domain.repository

import br.ifsp.lembremed.home.data.model.Assisted
import br.ifsp.lembremed.home.data.model.Medication

interface HomeRepository {
    suspend fun getAssisted(): List<Assisted>
    suspend fun getMedicationsForAssisted(assistedId: String): List<Medication>
}