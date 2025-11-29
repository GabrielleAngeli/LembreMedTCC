package br.ifsp.lembred.core.data

import br.ifsp.lembred.core.database.entities.MedicationAlarmEntity
import br.ifsp.lembred.core.database.entities.MedicationCompartmentAssignmentEntity
import br.ifsp.lembred.core.database.entities.MedicationStockReminderEntity
import br.ifsp.lembred.core.remote.model.MedicationAlarmRemote
import br.ifsp.lembred.core.remote.model.MedicationCompartmentAssignmentRemote
import br.ifsp.lembred.core.remote.model.MedicationStockReminderRemote

fun MedicationAlarmEntity.toRemote() = MedicationAlarmRemote(
    hour = hour,
    minute = minute,
    isAM = isAM,
    days = days
)

fun MedicationCompartmentAssignmentEntity.toRemote() = MedicationCompartmentAssignmentRemote(
    compartmentId = compartmentId
)

fun MedicationStockReminderEntity.toRemote() = MedicationStockReminderRemote(
    enabled = enabled,
    quantity = quantity,
    threshold = threshold,
    durationType = durationType,
    startDate = startDate,
    endDate = endDate,
    durationDays = durationDays
)
