package br.ifsp.lembremed.features.assistedhome.data.repository

import br.ifsp.lembred.core.database.daos.MedicationAlarmDao
import br.ifsp.lembred.core.database.daos.MedicationHistoryDao
import br.ifsp.lembred.core.database.entities.MedicationAlarmEntity
import br.ifsp.lembred.core.database.entities.MedicationEntity
import br.ifsp.lembred.core.database.entities.MedicationHistoryEntity
import br.ifsp.lembred.core.repository.MedicationRepository
import br.ifsp.lembremed.features.assistedhome.data.mapper.toDomain
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.threeten.bp.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject

class AssistedHomeMedicationRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val localRepository: MedicationRepository,
    private val medicationHistoryDao: MedicationHistoryDao,
    private val medicationAlarmDao: MedicationAlarmDao
) {
    suspend fun fetchAndSaveMedications(userId: String) {
        try {
            val medicationsRef = firestore.collection("users")
                .document(userId)
                .collection("medications")

            val snapshot = medicationsRef.get().await()

            for (document in snapshot.documents) {
                val medicationId = document.id

                // Busca informações do compartimento
                val compartment = document.get("compartment") as? Map<*, *>
                val compartmentId = compartment?.get("compartmentId") as? String
                val compartmentInProgress = compartment?.get("inProgress") as? Boolean ?: true

                // Busca informações do stock reminder
                val stockReminder = document.get("stockReminder") as? Map<*, *>
                val stockEnabled = stockReminder?.get("enabled") as? Boolean ?: false
                val stockQuantity = (stockReminder?.get("quantity") as? Number)?.toInt() ?: 0
                val stockThreshold = (stockReminder?.get("threshold") as? Number)?.toInt() ?: 0
                val stockInProgress = stockReminder?.get("inProgress") as? Boolean ?: true

                // Busca os alarmes
                val alarmsSnapshot = document.reference.collection("alarms").get().await()
                val alarms = alarmsSnapshot.mapNotNull { alarmDoc ->
                    val data = alarmDoc.data
                    MedicationAlarmEntity(
                        id = 0,
                        userId = userId,
                        medicationId = medicationId,
                        hour = (data["hour"] as? Number)?.toInt() ?: return@mapNotNull null,
                        minute = (data["minute"] as? Number)?.toInt() ?: return@mapNotNull null,
                        isAM = data["am"] as? Boolean ?: false,
                        days = data["days"] as? String ?: "",
                        dose = (data["dose"] as? Number)?.toInt() ?: 1,
                        isInProgress = data["inProgress"] as? Boolean ?: true
                    )
                }

                // Salva os alarmes
                medicationAlarmDao.insertAlarms(alarms)

                // Busca o histórico
                val historySnapshot = document.reference.collection("history").get().await()
                val histories = historySnapshot.mapNotNull { historyDoc ->
                    val data = historyDoc.data
                    val createdAt = (data["createdAt"] as? Timestamp)?.toLocalDateTime()
                    val takenTime = (data["takenTime"] as? Timestamp)?.toLocalDateTime()
                    val alarmId = data["alarmId"] as? String

                    // Não salvar histórico sem alarmId
                    if (alarmId.isNullOrEmpty()) {
                        android.util.Log.w("AssistedHomeMedicationRepo", "Histórico sem alarmId - pulando")
                        return@mapNotNull null
                    }

                    // Extrair apenas a data (remover sufixo _alarmId se existir)
                    val dateRaw = data["date"] as? String ?: return@mapNotNull null
                    val dateOnly = if (dateRaw.contains("_")) {
                        dateRaw.substringBefore("_")  // "2025-11-16_A8btNeX7n89s1GvaQGNU" → "2025-11-16"
                    } else {
                        dateRaw
                    }

                    MedicationHistoryEntity(
                        medicationId = medicationId,
                        date = dateOnly,
                        alarmId = alarmId,
                        status = data["status"] as? String ?: return@mapNotNull null,
                        scheduledTime = data["scheduledTime"] as? String ?: "",
                        takenTime = takenTime,
                        createdAt = createdAt ?: LocalDateTime.now(),
                        userId = userId
                    )
                }

                // Salva o histórico
                if (histories.isNotEmpty()) {
                    medicationHistoryDao.insertAllHistory(histories)
                }

                // Cria e salva a entidade do medicamento
                val medicationEntity = MedicationEntity(
                    id = medicationId,
                    name = "", // Preencher com dados reais do medicamento
                    compartmentId = compartmentId,
                    compartmentInProgress = compartmentInProgress,
                    stockEnabled = stockEnabled,
                    stockQuantity = stockQuantity,
                    stockThreshold = stockThreshold,
                    stockInProgress = stockInProgress,
                    userId = userId,
                    lastUpdate = System.currentTimeMillis()
                )

                localRepository.saveMedication(medicationEntity)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    fun getMedicationsForDate(date: LocalDate): Flow<List<Medication>> {
        return localRepository.getAllMedications().map { entities ->
            entities.map { entity ->
                entity.toDomain(
                    date = date,
                    time = "", // Será preenchido pelo UseCase
                    instructions = "", // Será preenchido pelo UseCase
                    alarmId = "" // Será preenchido pelo UseCase
                )
            }
        }
    }

    suspend fun getMedicationById(medicationId: String): Medication? {
        return localRepository.getMedicationById(medicationId)?.toDomain()
    }

    private fun Timestamp.toLocalDateTime(): LocalDateTime {
        return LocalDateTime.ofInstant(toDate().toInstant(), ZoneId.systemDefault())
    }
}
