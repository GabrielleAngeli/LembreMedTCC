package br.ifsp.lembremed.medicationsearch.domain.usecase

import br.ifsp.lembred.core.database.daos.MedicationAlarmDao
import br.ifsp.lembred.core.database.daos.MedicationCompartmentDao
import br.ifsp.lembremed.medicationsearch.domain.repository.MedicationRepository

class DeleteIncompleteMedicationDataUseCase(
    private val repository: MedicationRepository

) {
    suspend operator fun invoke() {
        repository.deleteAlarms()
    }
}