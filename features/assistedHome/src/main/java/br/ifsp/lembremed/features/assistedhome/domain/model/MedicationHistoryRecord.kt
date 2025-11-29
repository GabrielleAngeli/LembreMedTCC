package br.ifsp.lembremed.features.assistedhome.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Modelo para representar um registro no histórico de medicamentos
 */
data class MedicationHistoryRecord(
    val id: String,
    val medicationId: String,
    val medicationName: String,
    val scheduledDate: LocalDate,
    val scheduledTime: String,
    val dosage: String,
    val status: String,
    val takenAt: LocalDateTime?,
    val instructions: String,
    val dayOfWeek: DayOfWeek,
    val recurrenceRule: String,
    val alarmId: String
)
