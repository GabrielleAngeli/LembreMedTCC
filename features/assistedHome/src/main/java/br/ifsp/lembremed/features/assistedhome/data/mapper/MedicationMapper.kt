package br.ifsp.lembremed.features.assistedhome.data.mapper

import br.ifsp.lembred.core.database.entities.MedicationEntity
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus
import org.threeten.bp.LocalDate

fun Medication.toEntity() = MedicationEntity(
    id = id,
    name = name,
    compartmentId = compartmentId,
    compartmentInProgress = true,
    stockEnabled = stockQuantity > 0,
    stockQuantity = stockQuantity,
    stockThreshold = 0,
    stockInProgress = true,
    userId = "",
    lastUpdate = System.currentTimeMillis()
)

fun MedicationEntity.toDomain(
    time: String = "",
    date: LocalDate = LocalDate.now(),
    dosage: String = "1 comprimido(s)",
    instructions: String = "",
    takenToday: Boolean = false,
    alarmId: String = "",
    status: MedicationStatus = MedicationStatus.PENDING
) = Medication(
    id = id,
    name = name,
    time = time,
    date = date,
    dosage = dosage,
    instructions = instructions,
    takenToday = takenToday,
    alarmId = alarmId,
    status = status,
    stockQuantity = this.stockQuantity,
    compartmentId = this.compartmentId
)
