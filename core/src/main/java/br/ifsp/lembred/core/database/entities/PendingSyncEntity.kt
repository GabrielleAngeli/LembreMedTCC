package br.ifsp.lembred.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "pending_sync")
data class PendingSyncEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val entityType: String,
    val entityId: String,
    val action: String,
    val data: String,
    val createdAt: LocalDateTime,
    val userId: String,
    val retryCount: Int = 0
)

