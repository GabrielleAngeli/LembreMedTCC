package br.ifsp.lembremed.features.assistedtreatment.domain.repository

import br.ifsp.lembremed.features.assistedtreatment.domain.model.Treatment
import kotlinx.coroutines.flow.Flow

interface TreatmentRepository {
    fun getTreatments(): Flow<List<Treatment>>
}

