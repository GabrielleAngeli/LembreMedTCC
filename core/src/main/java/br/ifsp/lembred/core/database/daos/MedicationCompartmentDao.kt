package br.ifsp.lembred.core.database.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.ifsp.lembred.core.database.entities.MedicationCompartmentAssignmentEntity


@Dao
interface MedicationCompartmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAssignment(assignment: MedicationCompartmentAssignmentEntity): Long

    @Query("SELECT * FROM medication_compartment_assignments")
    @JvmSuppressWildcards
    fun getAllAssignments(): List<MedicationCompartmentAssignmentEntity>

    @Query("DELETE FROM medication_compartment_assignments")
    fun clearAllAssignments(): Int

    @Query("DELETE FROM medication_compartment_assignments WHERE medicationId = :medicationId AND userId = :userId")
    fun deleteAssignmentByMedicationAndUser(medicationId: String, userId: String): Int

    @Query("DELETE FROM medication_compartment_assignments WHERE isInProgress = 1")
    fun deleteInProgress():  kotlin.Int

    @Query("UPDATE medication_compartment_assignments SET isInProgress = 0 WHERE id IN (:ids)")
    fun markSynced(ids: List<Int>): Int

    @Query("""
        SELECT * FROM medication_compartment_assignments
        WHERE isInProgress = 1 AND medicationId = :medicationId
        LIMIT 1
    """)
    fun getPendingByMedication(medicationId: String): MedicationCompartmentAssignmentEntity?

}