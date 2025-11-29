package br.ifsp.lembremed.medicationCompartment.data.repository

import br.ifsp.lembred.core.database.daos.MedicationCompartmentDao
import br.ifsp.lembred.core.database.entities.MedicationCompartmentAssignmentEntity
import br.ifsp.lembremed.medicationCompartment.domain.repository.LocalMedicationCompartmentRepository

class LocalMedicationCompartmentRepositoryImpl(
    private val dao: MedicationCompartmentDao
) : LocalMedicationCompartmentRepository {
    override suspend fun saveLocalAssignment(assignment: MedicationCompartmentAssignmentEntity) {
        dao.insertAssignment(assignment)
    }

    override suspend fun getLocalAssignments(): List<MedicationCompartmentAssignmentEntity> {
       return dao.getAllAssignments()
    }

    override suspend fun clearLocalAssignments() {
       // dao.clearAllAssignments()
    }

    override  fun deleteAssignmentByMedicationAndUser(medicationId: String, userId: String) {
        val deletedCount =  dao.deleteAssignmentByMedicationAndUser(medicationId, userId)
        if (deletedCount > 0) {
            println("Compartimento deletado com sucesso.")
        } else {
            println("Nenhum compartimento foi deletado.")
        }
    }
}