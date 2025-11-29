package br.ifsp.lembred.core.database.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.ifsp.lembred.core.database.entities.PendingSyncEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingSyncDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
     fun insert(entity: PendingSyncEntity): Long

    @Query("SELECT * FROM pending_sync WHERE userId = :userId ORDER BY createdAt ASC")
     fun getAllPending(userId: String): List<PendingSyncEntity>

    @Query("SELECT * FROM pending_sync WHERE userId = :userId ORDER BY createdAt ASC")
    fun getAllPendingFlow(userId: String): Flow<List<PendingSyncEntity>>

    @Query("DELETE FROM pending_sync WHERE id = :id")
     fun delete(id: Long)

    @Query("UPDATE pending_sync SET retryCount = :retryCount WHERE id = :id")
     fun updateRetryCount(id: Long, retryCount: Int)

    @Query("DELETE FROM pending_sync WHERE userId = :userId")
     fun deleteAllForUser(userId: String)

    @Query("DELETE FROM pending_sync")
    fun deleteAll(): Int
}
