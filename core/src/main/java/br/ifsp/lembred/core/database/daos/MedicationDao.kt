package br.ifsp.lembred.core.database.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.ifsp.lembred.core.database.entities.MedicationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {
    @Query("SELECT * FROM medications")
    fun getAllMedications(): Flow<List<MedicationEntity>>

    @Query("SELECT * FROM medications WHERE id = :id")
    fun getMedicationById(id: String): MedicationEntity?

    @Query("SELECT * FROM medications WHERE userId = :userId")
    fun getMedicationsByUserId(userId: String): List<MedicationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMedications(medications: List<MedicationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMedication(medication: MedicationEntity)

    @Query("DELETE FROM medications WHERE id = :id")
    fun deleteMedication(id: String)

    @Query("DELETE FROM medications")
    fun deleteAllMedications()

    @Query("SELECT * FROM medications WHERE userId = :userId")
    fun getAllMedicationsSync(userId: String): List<MedicationEntity>

    @Query("SELECT * FROM medications WHERE userId = :userId")
    fun getMedicationsByUserIdFlow(userId: String): Flow<List<MedicationEntity>>

    @Query("UPDATE medications SET stockQuantity = :newQuantity WHERE id = :medicationId")
    fun updateStockQuantity(medicationId: String, newQuantity: Int)
}
