package br.ifsp.lembremed.features.assistedhome.data.datasource

import br.ifsp.lembred.core.database.AppDatabase
import br.ifsp.lembred.core.database.entities.MedicationEntity
import br.ifsp.lembred.core.database.entities.MedicationHistoryEntity
import br.ifsp.lembred.core.database.entities.MedicationAlarmEntity
import br.ifsp.lembred.core.database.entities.MedicationCompartmentAssignmentEntity
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.threeten.bp.format.DateTimeFormatter

class AssistedHomeLocalDataSourceImpl(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val database: AppDatabase
) : AssistedHomeLocalDataSource {

    override suspend fun getUserName(): Flow<String> = flow {
        val userId = auth.currentUser?.uid ?: ""
        if (userId.isEmpty()) {
            emit("")
            return@flow
        }

        try {
            val document = firestore.collection("users").document(userId).get().await()
            val name = document.getString("name") ?: ""
            emit(name)
        } catch (_: Exception) {
            emit("")
        }
    }

    override suspend fun saveMedications(medications: List<Medication>) {
        withContext(Dispatchers.IO) {
            val userId = auth.currentUser?.uid ?: return@withContext

            try {
                // Salvar medicamentos como entidades
                val medicationEntities = medications.map { medication ->
                    MedicationEntity(
                        id = medication.id,
                        name = medication.name,
                        compartmentId = medication.compartmentId,
                        compartmentInProgress = true,
                        stockEnabled = medication.stockQuantity > 0,
                        stockQuantity = medication.stockQuantity,
                        stockThreshold = 0,
                        stockInProgress = true,
                        userId = userId,
                        lastUpdate = System.currentTimeMillis()
                    )
                }

                database.medicationDao().insertMedications(medicationEntities)

                // Salvar histórico dos medicamentos - apenas se tiver alarmId
                val historyEntities = medications.mapNotNull { medication ->
                    // Não salvar se não tiver alarmId
                    if (medication.alarmId.isNullOrEmpty()) {
                        android.util.Log.w("AssistedHomeLocalDS", "Medicamento ${medication.id} sem alarmId - pulando histórico")
                        return@mapNotNull null
                    }

                    try {
                        MedicationHistoryEntity(
                            medicationId = medication.id,
                            date = medication.date.format(DateTimeFormatter.ISO_DATE),
                            alarmId = medication.alarmId,
                            status = medication.status.name,
                            scheduledTime = medication.time,
                            takenTime = null,
                            createdAt = java.time.LocalDateTime.now(),
                            userId = userId
                        )
                    } catch (e: Exception) {
                        android.util.Log.e("AssistedHomeLocalDS", "Erro ao criar histórico: ${e.message}")
                        null
                    }
                }

                if (historyEntities.isNotEmpty()) {
                    database.medicationHistoryDao().insertAllHistory(historyEntities)
                    android.util.Log.d("AssistedHomeLocalDS", "Salvos ${historyEntities.size} registros de histórico")
                }
            } catch (e: Exception) {
                android.util.Log.e("AssistedHomeLocalDS", "Erro ao salvar medicamentos: ${e.message}")
            }
        }
    }

    override suspend fun getMedicationsFromLocal(): Flow<List<Medication>> = flow {
        val userId = auth.currentUser?.uid ?: ""

        if (userId.isEmpty()) {
            android.util.Log.w("AssistedHomeLocalDS", "UserId vazio - usuário não autenticado")
            emit(emptyList())
            return@flow
        }

        val today = org.threeten.bp.LocalDate.now()
        val tomorrow = today.plusDays(1)
        val todayString = today.format(DateTimeFormatter.ISO_DATE)
        val tomorrowString = tomorrow.format(DateTimeFormatter.ISO_DATE)

        try {
            // Observar mudanças no histórico de hoje e amanhã E na tabela de medicamentos
            val todayHistoryFlow = database.medicationHistoryDao().getMedicationHistoryByDate(todayString)
            val tomorrowHistoryFlow = database.medicationHistoryDao().getMedicationHistoryByDate(tomorrowString)
            val medicationsFlow = database.medicationDao().getMedicationsByUserIdFlow(userId)

            // Combinar os flows para reagir a qualquer mudança (histórico OU estoque)
            kotlinx.coroutines.flow.combine(todayHistoryFlow, tomorrowHistoryFlow, medicationsFlow) { todayHistory, tomorrowHistory, medications ->

                val currentDateTime = org.threeten.bp.LocalDateTime.now()

                if (medications.isEmpty()) {
                    return@combine emptyList()
                }

                val medicationsList = mutableListOf<Medication>()

                for (medicationEntity in medications) {
                    val alarms = database.medicationAlarmDao().getAlarmsByMedication(medicationEntity.id)

                    android.util.Log.d("AssistedHomeLocalDS", "Medicamento ${medicationEntity.name} tem ${alarms.size} alarmes, estoque: ${medicationEntity.stockQuantity}")

                    if (alarms.isEmpty()) continue

                    // Usar um Set para rastrear alarmes já adicionados e evitar duplicações
                    val addedAlarmIds = mutableSetOf<String>()

                    for (alarm in alarms) {
                        val formattedHour = if (alarm.isAM) {
                            if (alarm.hour == 12) 0 else alarm.hour
                        } else {
                            if (alarm.hour == 12) 12 else alarm.hour + 12
                        }
                        val timeString = String.format(java.util.Locale.getDefault(), "%02d:%02d", formattedHour, alarm.minute)

                        // Usar o firebaseAlarmId se disponível, senão gerar um fallback
                        val alarmId = alarm.firebaseAlarmId ?: generateAlarmId(medicationEntity.id, timeString)

                        // VERIFICAR se já adicionamos este alarmId para evitar duplicação
                        if (addedAlarmIds.contains(alarmId)) {
                            android.util.Log.w("AssistedHomeLocalDS", "AlarmId $alarmId duplicado para ${medicationEntity.name} - pulando")
                            continue
                        }
                        addedAlarmIds.add(alarmId)

                        // Verificar se deve tomar hoje
                        if (shouldTakeMedicationToday(alarm.days, today.dayOfWeek.name)) {
                            val medicationTime = org.threeten.bp.LocalDateTime.of(today, org.threeten.bp.LocalTime.of(formattedHour, alarm.minute))

                            // Buscar status do histórico de hoje comparando medicationId, scheduledTime E alarmId
                            val historyStatus = todayHistory
                                .find {
                                    it.medicationId == medicationEntity.id &&
                                    it.alarmId == alarmId
                                }
                                ?.let { history ->
                                    when (history.status.uppercase()) {
                                        "TAKEN" -> br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus.TAKEN
                                        "MISSED" -> br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus.MISSED
                                        else -> br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus.PENDING
                                    }
                                }

                            val status = historyStatus ?: determineStatus(medicationTime, currentDateTime)

                            android.util.Log.d("AssistedHomeLocalDS", "Adicionando medicamento para hoje: ${medicationEntity.name} às $timeString, status=$status, alarmId=$alarmId (firebase: ${alarm.firebaseAlarmId})")

                            medicationsList.add(
                                Medication(
                                    id = "${medicationEntity.id}_${alarm.id}",
                                    name = medicationEntity.name,
                                    time = timeString,
                                    date = today,
                                    dosage = "${alarm.dose} comprimido(s)",
                                    instructions = alarm.days,
                                    takenToday = status == br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus.TAKEN,
                                    alarmId = alarmId,
                                    status = status,
                                    stockQuantity = medicationEntity.stockQuantity,
                                    compartmentId = medicationEntity.compartmentId
                                )
                            )
                        }

                        // Verificar se deve tomar amanhã
                        if (shouldTakeMedicationToday(alarm.days, tomorrow.dayOfWeek.name)) {
                            // Buscar status do histórico de amanhã comparando medicationId, scheduledTime E alarmId
                            val historyStatus = tomorrowHistory
                                .find {
                                    it.medicationId == medicationEntity.id &&
                                    it.alarmId == alarmId
                                }
                                ?.let { history ->
                                    when (history.status.uppercase()) {
                                        "TAKEN" -> br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus.TAKEN
                                        "MISSED" -> br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus.MISSED
                                        else -> br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus.PENDING
                                    }
                                }

                            val status = historyStatus ?: br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus.PENDING

                            android.util.Log.d("AssistedHomeLocalDS", "Adicionando medicamento para amanhã: ${medicationEntity.name} às $timeString")

                            medicationsList.add(
                                Medication(
                                    id = "${medicationEntity.id}_${alarm.id}",
                                    name = medicationEntity.name,
                                    time = timeString,
                                    date = tomorrow,
                                    dosage = "${alarm.dose} comprimido(s)",
                                    instructions = alarm.days,
                                    takenToday = false,
                                    alarmId = alarmId,
                                    status = status,
                                    stockQuantity = medicationEntity.stockQuantity,
                                    compartmentId = medicationEntity.compartmentId
                                )
                            )
                        }
                    }
                }

                android.util.Log.d("AssistedHomeLocalDS", "Emitindo ${medicationsList.size} medicamentos")
                medicationsList.sortedBy { it.time }
            }.collect { medications ->
                emit(medications)
            }
        } catch (e: Exception) {
            android.util.Log.e("AssistedHomeLocalDS", "Erro ao carregar medicamentos locais", e)
            emit(emptyList())
        }
    }.flowOn(Dispatchers.IO)

    private fun determineStatus(
        medicationTime: org.threeten.bp.LocalDateTime,
        currentDateTime: org.threeten.bp.LocalDateTime
    ): br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus {
        return if (medicationTime.isAfter(currentDateTime)) {
            br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus.PENDING
        } else {
            br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus.MISSED
        }
    }

    private fun shouldTakeMedicationToday(daysString: String, currentDay: String): Boolean {
        if (daysString.contains("Todos os dias", ignoreCase = true)) {
            return true
        }

        val normalizedDay = when (currentDay.uppercase()) {
            "MONDAY" -> "segunda"
            "TUESDAY" -> "terça"
            "WEDNESDAY" -> "quarta"
            "THURSDAY" -> "quinta"
            "FRIDAY" -> "sexta"
            "SATURDAY" -> "sábado"
            "SUNDAY" -> "domingo"
            else -> currentDay.lowercase()
        }

        val normalizedDaysString = daysString
            .replace("Todo ", "", ignoreCase = true)
            .replace("Toda ", "", ignoreCase = true)
            .lowercase()

        val days = normalizedDaysString.split(",").map { it.trim() }
        return days.any { day ->
            day.contains(normalizedDay)
        }
    }

    override suspend fun saveMedicationsFromFirebase(
        medicationDocs: List<Map<String, Any>>,
        medicationNames: Map<String, String>,
        historyData: List<Map<String, Any>>
    ) {
        withContext(Dispatchers.IO) {
            val userId = auth.currentUser?.uid ?: return@withContext

            try {
                var savedMedicationsCount = 0

                val historyEntitiesFiltered = mutableListOf<MedicationHistoryEntity>()

                // Primeiro, processar os medicamentos para ter os alarmes disponíveis
                val medicationEntities = mutableListOf<MedicationEntity>()
                val alarmEntities = mutableListOf<MedicationAlarmEntity>()
                val compartmentEntities = mutableListOf<MedicationCompartmentAssignmentEntity>()

                for (medicationDoc in medicationDocs) {
                    val compartment = medicationDoc["compartment"] as? Map<*, *>
                    val medicationId = compartment?.get("medicationId") as? String ?: continue
                    val compartmentId = compartment["compartmentId"] as? String

                    database.medicationAlarmDao().deleteAlarmsForMedication(medicationId)

                    val stockReminder = medicationDoc["stockReminder"] as? Map<*, *>
                    val stockEnabled = (stockReminder?.get("enabled") as? Boolean) ?: false
                    val stockQuantity = ((stockReminder?.get("quantity") as? Number)?.toInt()) ?: 0
                    val stockThreshold = ((stockReminder?.get("threshold") as? Number)?.toInt()) ?: 0

                    val medicationName = medicationNames[medicationId] ?: ""

                    val medicationEntity = MedicationEntity(
                        id = medicationId,
                        name = medicationName,
                        compartmentId = compartmentId,
                        compartmentInProgress = false,
                        stockEnabled = stockEnabled,
                        stockQuantity = stockQuantity,
                        stockThreshold = stockThreshold,
                        stockInProgress = false,
                        userId = userId,
                        lastUpdate = System.currentTimeMillis()
                    )
                    medicationEntities.add(medicationEntity)

                    if (compartmentId != null) {
                        val compartmentEntity = MedicationCompartmentAssignmentEntity(
                            userId = userId,
                            medicationId = medicationId,
                            compartmentId = compartmentId,
                            isInProgress = false
                        )
                        compartmentEntities.add(compartmentEntity)
                    }

                    val alarms = medicationDoc["alarms"] as? List<*>
                    alarms?.forEach { alarmData ->
                        val alarm = alarmData as? Map<*, *> ?: return@forEach
                        val firebaseAlarmId = alarm["id"] as? String
                        val hour = ((alarm["hour"] as? Number)?.toInt()) ?: 0
                        val minute = ((alarm["minute"] as? Number)?.toInt()) ?: 0
                        val isAM = (alarm["am"] as? Boolean) ?: false
                        val days = (alarm["days"] as? String) ?: "Todos os dias"
                        val dose = ((alarm["dose"] as? Number)?.toInt()) ?: 1

                        val alarmEntity = MedicationAlarmEntity(
                            userId = userId,
                            medicationId = medicationId,
                            firebaseAlarmId = firebaseAlarmId,
                            hour = hour,
                            minute = minute,
                            isAM = isAM,
                            days = days,
                            dose = dose,
                            isInProgress = false
                        )
                        alarmEntities.add(alarmEntity)
                    }
                }

                // Salvar medicamentos e alarmes primeiro
                database.runInTransaction {
                    if (medicationEntities.isNotEmpty()) {
                        database.medicationDao().insertMedications(medicationEntities)
                        savedMedicationsCount = medicationEntities.size
                    }

                    if (alarmEntities.isNotEmpty()) {
                        database.medicationAlarmDao().insertAlarms(alarmEntities)
                    }

                    if (compartmentEntities.isNotEmpty()) {
                        compartmentEntities.forEach { entity ->
                            database.medicationCompartmentDao().insertAssignment(entity)
                        }
                    }
                }

                // Agora processar o histórico com os alarmes já salvos
                for (history in historyData) {
                    val medicationId = history["medicationId"] as? String ?: continue
                    val dateRaw = history["date"] as? String ?: continue
                    val date = if (dateRaw.contains("_")) {
                        dateRaw.substringBefore("_")
                    } else {
                        dateRaw
                    }
                    val alarmId = history["alarmId"] as? String
                    val statusFromFirebase = history["status"] as? String ?: "PENDING"

                    if (alarmId.isNullOrEmpty()) {
                        android.util.Log.w("AssistedHomeLocalDS", "Histórico sem alarmId para medicamento $medicationId na data $date - pulando")
                        continue
                    }

                    // Buscar os alarmes salvos para obter o horário correto
                    val alarms = database.medicationAlarmDao().getAlarmsByMedication(medicationId)

                    // Criar mapa de alarmId -> horário correto
                    val alarmIdToTimeMap = alarms.associate { alarm ->
                        val formattedHour = if (alarm.isAM) {
                            if (alarm.hour == 12) 0 else alarm.hour
                        } else {
                            if (alarm.hour == 12) 12 else alarm.hour + 12
                        }
                        val timeString = String.format(java.util.Locale.getDefault(), "%02d:%02d", formattedHour, alarm.minute)
                        val alarmIdKey = alarm.firebaseAlarmId ?: alarm.id.toString()
                        alarmIdKey to timeString
                    }

                    // Buscar o horário correto do alarme
                    val correctScheduledTime = alarmIdToTimeMap[alarmId]

                    if (correctScheduledTime == null) {
                        // AlarmId não encontrado - pode ser um alarme antigo que foi deletado
                        android.util.Log.w("AssistedHomeLocalDS", "AlarmId $alarmId não encontrado nos alarmes atuais do medicamento $medicationId - pulando histórico antigo")
                        continue
                    }

                    val existingHistory = try {
                        database.medicationHistoryDao()
                            .getMedicationHistoryByDate(date)
                            .firstOrNull()
                            ?.find {
                                it.medicationId == medicationId &&
                                it.alarmId == alarmId
                            }
                    } catch (_: Exception) {
                        null
                    }

                    if (existingHistory != null) {
                         continue
                    }

                    val takenTime = try {
                        val takenTimeTimestamp = history["takenTime"] as? com.google.firebase.Timestamp
                        takenTimeTimestamp?.toDate()?.let { dateValue ->
                            java.time.LocalDateTime.ofInstant(
                                dateValue.toInstant(),
                                java.time.ZoneId.systemDefault()
                            )
                        }
                    } catch (_: Exception) {
                        null
                    }

                    val createdAt = try {
                        val createdAtTimestamp = history["createdAt"] as? com.google.firebase.Timestamp
                        createdAtTimestamp?.toDate()?.let { dateValue ->
                            java.time.LocalDateTime.ofInstant(
                                dateValue.toInstant(),
                                java.time.ZoneId.systemDefault()
                            )
                        } ?: java.time.LocalDateTime.now()
                    } catch (_: Exception) {
                        java.time.LocalDateTime.now()
                    }

                    val historyEntity = MedicationHistoryEntity(
                        medicationId = medicationId,
                        date = date,
                        alarmId = alarmId,
                        status = statusFromFirebase,
                        scheduledTime = correctScheduledTime,
                        takenTime = takenTime,
                        createdAt = createdAt,
                        userId = userId
                    )
                    historyEntitiesFiltered.add(historyEntity)
                }

                if (historyEntitiesFiltered.isNotEmpty()) {
                    database.medicationHistoryDao().insertAllHistory(historyEntitiesFiltered)
                    android.util.Log.d("AssistedHomeLocalDS", "Inseridos ${historyEntitiesFiltered.size} novos registros de histórico do Firebase")
                } else {
                    android.util.Log.d("AssistedHomeLocalDS", "Nenhum registro de histórico novo para inserir - todos já existem localmente")
                }

                android.util.Log.d("AssistedHomeLocalDS", "Sincronização completa: $savedMedicationsCount medicamentos salvos")
            } catch (e: Exception) {
                android.util.Log.e("AssistedHomeLocalDS", "Erro ao salvar dados do Firebase", e)
            }
        }
    }

    override suspend fun updateMedicationStatusOffline(
        medicationId: String,
        date: String,
        alarmId: String,
        status: String,
        scheduledTime: String,
        takenTime: java.time.LocalDateTime?,
        dose: Int
    ) {
        withContext(Dispatchers.IO) {
            val userId = auth.currentUser?.uid ?: return@withContext

            try {
                val historyEntity = MedicationHistoryEntity(
                    medicationId = medicationId,
                    date = date,
                    alarmId = alarmId,
                    status = status,
                    scheduledTime = scheduledTime,
                    takenTime = takenTime,
                    createdAt = java.time.LocalDateTime.now(),
                    userId = userId
                )
                database.medicationHistoryDao().insertHistory(historyEntity)

                val pendingSync = br.ifsp.lembred.core.database.entities.PendingSyncEntity(
                    entityType = "MEDICATION_HISTORY",
                    entityId = "$medicationId-$date",
                    action = "UPDATE_STATUS",
                    data = org.json.JSONObject().apply {
                        put("medicationId", medicationId)
                        put("date", date)
                        put("alarmId", alarmId)
                        put("status", status)
                        put("scheduledTime", scheduledTime)
                        put("takenTime", takenTime?.toString())
                        put("dose", dose)
                    }.toString(),
                    createdAt = java.time.LocalDateTime.now(),
                    userId = userId
                )
                database.pendingSyncDao().insert(pendingSync)
            } catch (_: Exception) {
                // Silent fail
            }
        }
    }

    private fun generateAlarmId(medicationId: String, timeString: String): String {
        return "$medicationId-$timeString"
    }
}
