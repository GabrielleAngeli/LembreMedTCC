package br.ifsp.lembremed.medicationsearch.domain.usecase

import br.ifsp.lembred.core.database.daos.MedicationAlarmDao
import br.ifsp.lembremed.medicationsearch.data.model.Medication
import br.ifsp.lembremed.medicationsearch.domain.repository.MedicationRepository

class SearchMedicationUseCase(
    private val repository: MedicationRepository
) {
    suspend operator fun invoke(query: String): List<Medication> {
        return repository.searchMedication(query)
    }
}
