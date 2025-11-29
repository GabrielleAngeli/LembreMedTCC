package br.ifsp.lembremed.medicationsearch.domain.repository

import br.ifsp.lembremed.medicationsearch.data.model.Medication

interface MedicationRepository {
    suspend fun searchMedication(query: String): List<Medication>
    suspend fun deleteAlarms()

}