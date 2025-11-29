package br.ifsp.lembremed.medicationCompartment.domain.repository

import br.ifsp.lembred.core.database.entities.MedicationCompartmentAssignmentEntity

interface LocalMedicationCompartmentRepository {
    suspend fun saveLocalAssignment(assignment: MedicationCompartmentAssignmentEntity)
    suspend fun getLocalAssignments(): List<MedicationCompartmentAssignmentEntity>
    suspend fun clearLocalAssignments()
    fun deleteAssignmentByMedicationAndUser(medicationId: String, userId: String)

}