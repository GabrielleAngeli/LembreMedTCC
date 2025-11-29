package br.ifsp.lembred.core.database.entities

import androidx.room.Entity
import java.time.LocalDateTime

@Entity(tableName = "medication_history", primaryKeys = ["medicationId", "date", "alarmId"])
data class MedicationHistoryEntity(
    val medicationId: String,
    val date: String,
    val alarmId: String, // Não pode ser nullable pois faz parte da chave primária
    val status: String,
    val scheduledTime: String,
    val takenTime: LocalDateTime?,
    val createdAt: LocalDateTime,
    val userId: String
)
