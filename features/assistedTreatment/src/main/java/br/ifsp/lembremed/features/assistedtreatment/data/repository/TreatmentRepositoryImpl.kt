package br.ifsp.lembremed.features.assistedtreatment.data.repository

import br.ifsp.lembremed.features.assistedtreatment.domain.model.Treatment
import br.ifsp.lembremed.features.assistedtreatment.domain.repository.TreatmentRepository
import br.ifsp.lembred.core.database.daos.MedicationAlarmDao
import br.ifsp.lembred.core.database.daos.MedicationDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class TreatmentRepositoryImpl(
    private val medicationAlarmDao: MedicationAlarmDao,
    private val medicationDao: MedicationDao
) : TreatmentRepository {

    override fun getTreatments(): Flow<List<Treatment>> {
        // Combina os dados de alarmes com os dados de medicamentos
        return combine(
            medicationAlarmDao.getAllAlarms(),
            medicationDao.getAllMedications()
        ) { alarms, medications ->
            // Cria um mapa de medicamentos para acesso rápido
            val medicationMap = medications.associateBy { it.id }

            // Mapeia os alarmes para Treatment, buscando o nome do medicamento
            alarms.mapNotNull { alarm ->
                val medication = medicationMap[alarm.medicationId]
                if (medication != null) {
                    Treatment(
                        id = alarm.id.toString(),
                        medicationId = alarm.medicationId,
                        medicationName = medication.name,
                        userId = alarm.userId,
                        days = alarm.days,
                        hour = alarm.hour,
                        minute = alarm.minute,
                        am = alarm.isAM,
                        dose = alarm.dose
                    )
                } else {
                    null
                }
            }
        }
    }
}
