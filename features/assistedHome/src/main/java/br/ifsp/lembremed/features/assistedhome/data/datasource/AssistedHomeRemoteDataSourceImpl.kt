package br.ifsp.lembremed.features.assistedhome.data.datasource

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import br.ifsp.lembremed.features.assistedhome.domain.model.MedicationStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

class AssistedHomeRemoteDataSourceImpl(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : AssistedHomeRemoteDataSource {

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getMedicationsForAssisted(): Flow<List<Medication>> = flow {
        val userId = auth.currentUser?.uid ?: ""

        if (userId.isEmpty()) {
            emit(emptyList())
            return@flow
        }

        try {
            val today = LocalDate.now()
            val tomorrow = today.plusDays(1)
            val todayString = today.format(DateTimeFormatter.ISO_DATE)
            val tomorrowString = tomorrow.format(DateTimeFormatter.ISO_DATE)
            val currentDateTime = LocalDateTime.now()

            val medicationsResult = firestore.collection("users")
                .document(userId)
                .collection("medications")
                .get()
                .await()

            if (medicationsResult.isEmpty) {
                emit(emptyList())
                return@flow
            }

            val medicationIds = medicationsResult.documents
                .mapNotNull { doc ->
                    val compartment = doc.get("compartment") as? Map<*, *>
                    compartment?.get("medicationId") as? String
                }
                .distinct()

            if (medicationIds.isEmpty()) {
                emit(emptyList())
                return@flow
            }

            val nameById = fetchMedicationNames(medicationIds)
            val historyMap = fetchMedicationHistory(userId, medicationsResult.documents, todayString, tomorrowString)

            val medicationsList = createMedicationsListWithAlarms(
                userId = userId,
                medicationDocs = medicationsResult.documents,
                nameById = nameById,
                historyMap = historyMap,
                today = today,
                tomorrow = tomorrow,
                todayString = todayString,
                tomorrowString = tomorrowString,
                currentDateTime = currentDateTime
            )

            emit(medicationsList)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun fetchMedicationNames(medicationIds: List<String>): Map<String, String> {
        val medicationsSnap = firestore.collection("medications")
            .whereIn(com.google.firebase.firestore.FieldPath.documentId(), medicationIds)
            .get()
            .await()

        return medicationsSnap.documents.associate { doc ->
            val name = doc.getString("name") ?: doc.getString("displayName") ?: ""
            doc.id to name
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun fetchMedicationHistory(
        userId: String,
        medicationDocs: List<com.google.firebase.firestore.DocumentSnapshot>,
        todayString: String,
        tomorrowString: String
    ): Map<String, Map<String, Map<String, Any>>> {
        val historyMap = mutableMapOf<String, MutableMap<String, Map<String, Any>>>()
        historyMap[todayString] = mutableMapOf()
        historyMap[tomorrowString] = mutableMapOf()

        for (medicationDoc in medicationDocs) {
            val medicationId = medicationDoc.id

            loadHistoryForDate(userId, medicationId, todayString, historyMap)

            loadHistoryForDate(userId, medicationId, tomorrowString, historyMap)
        }

        return historyMap
    }

    private suspend fun loadHistoryForDate(
        userId: String,
        medicationId: String,
        dateString: String,
        historyMap: MutableMap<String, MutableMap<String, Map<String, Any>>>
    ) {
        val historyDoc = firestore.collection("users")
            .document(userId)
            .collection("medications")
            .document(medicationId)
            .collection("history")
            .document(dateString)
            .get()
            .await()

        if (historyDoc.exists()) {
            val data = historyDoc.data
            if (data != null) {
                val scheduledTime = data["scheduledTime"] as? String ?: ""
                if (scheduledTime.isNotEmpty()) {
                    historyMap[dateString]?.put(scheduledTime, data)
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun createMedicationsList(
        medicationDocs: List<com.google.firebase.firestore.DocumentSnapshot>,
        nameById: Map<String, String>,
        historyMap: Map<String, Map<String, Map<String, Any>>>,
        today: LocalDate,
        tomorrow: LocalDate,
        todayString: String,
        tomorrowString: String,
        currentDateTime: LocalDateTime
    ): List<Medication> {
        val medicationsList = mutableListOf<Medication>()
        val todayString = today.toString()
        val tomorrowString = tomorrow.toString()

        for (medicationDoc in medicationDocs) {
            val compartment = medicationDoc.get("compartment") as? Map<*, *> ?: continue
            val medicationId = compartment["medicationId"] as? String ?: continue
            val medicationName = nameById[medicationId] ?: continue

            val stockQuantity = run {
                val stockReminder = medicationDoc.get("stockReminder") as? Map<*, *>
                (stockReminder?.get("quantity") as? Number)?.toInt() ?: 0
            }

            processAlarmsForMedication(
                userId = auth.currentUser?.uid ?: "",
                medicationDoc = medicationDoc,
                medicationId = medicationId,
                medicationName = medicationName,
                stockQuantity = stockQuantity,
                historyMap = historyMap,
                today = today,
                tomorrow = tomorrow,
                todayString = todayString,
                tomorrowString = tomorrowString,
                currentDateTime = currentDateTime,
                medicationsList = medicationsList
            )
        }

        return medicationsList
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun processAlarmsForMedication(
        userId: String,
        medicationDoc: com.google.firebase.firestore.DocumentSnapshot,
        medicationId: String,
        medicationName: String,
        stockQuantity: Int,
        historyMap: Map<String, Map<String, Map<String, Any>>>,
        today: LocalDate,
        tomorrow: LocalDate,
        todayString: String,
        tomorrowString: String,
        currentDateTime: LocalDateTime,
        medicationsList: MutableList<Medication>
    ) {
        val compartment = medicationDoc.get("compartment") as? Map<*, *>
        val compartmentId = compartment?.get("compartmentId")?.toString()

        val alarmsResult = firestore.collection("users")
            .document(userId)
            .collection("medications")
            .document(medicationDoc.id)
            .collection("alarms")
            .get()
            .await()

        if (alarmsResult.isEmpty) return

        for (alarmDoc in alarmsResult.documents) {
            val hour = (alarmDoc.getLong("hour") ?: 0).toInt()
            val minute = (alarmDoc.getLong("minute") ?: 0).toInt()
            val dose = alarmDoc.getLong("dose")?.toString() ?: "1"
            val daysStr = alarmDoc.getString("days") ?: "Todos os dias"
            val isAM = alarmDoc.getBoolean("am") ?: false
            val alarmId = alarmDoc.id

            val formattedHour = if (isAM) hour else hour + 12
            val timeString = String.format(Locale.getDefault(), "%02d:%02d", formattedHour, minute)
            val medicationTime = LocalDateTime.of(today, LocalTime.of(formattedHour, minute))

            if (shouldTakeMedicationToday(daysStr, today.dayOfWeek.name)) {
                processMedicationForDate(
                    medicationId = medicationId,
                    medicationName = medicationName,
                    timeString = timeString,
                    date = today,
                    dose = dose,
                    daysStr = daysStr,
                    alarmId = alarmId,
                    stockQuantity = stockQuantity,
                    compartmentId = compartmentId,
                    historyMap = historyMap,
                    dateString = todayString,
                    medicationTime = medicationTime,
                    currentDateTime = currentDateTime,
                    medicationsList = medicationsList
                )
            }

            if (shouldTakeMedicationToday(daysStr, tomorrow.dayOfWeek.name)) {
                processMedicationForDate(
                    medicationId = medicationId,
                    medicationName = medicationName,
                    timeString = timeString,
                    date = tomorrow,
                    dose = dose,
                    daysStr = daysStr,
                    alarmId = alarmId,
                    stockQuantity = stockQuantity,
                    compartmentId = compartmentId,
                    historyMap = historyMap,
                    dateString = tomorrowString,
                    medicationTime = medicationTime,
                    currentDateTime = currentDateTime,
                    medicationsList = medicationsList,
                    useAlarmIdAsId = true
                )
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun processMedicationForDate(
        medicationId: String,
        medicationName: String,
        timeString: String,
        date: LocalDate,
        dose: String,
        daysStr: String,
        alarmId: String,
        stockQuantity: Int,
        compartmentId: String? = null,
        historyMap: Map<String, Map<String, Map<String, Any>>>,
        dateString: String,
        medicationTime: LocalDateTime,
        currentDateTime: LocalDateTime,
        medicationsList: MutableList<Medication>,
        useAlarmIdAsId: Boolean = false
    ) {
        val historyData = historyMap[dateString]?.get(timeString)

        val alternativeHistoryData = if (historyData == null) {
            historyMap[dateString]?.values?.firstOrNull { data ->
                val historyAlarmId = data["alarmId"] as? String ?: ""
                historyAlarmId == alarmId || historyAlarmId == medicationId
            }
        } else null

        val finalHistoryData = historyData ?: alternativeHistoryData

        val status = determineStatusFromMap(
            historyData = finalHistoryData,
            date = date,
            time = medicationTime.toLocalTime(),
            currentDateTime = currentDateTime
        )

        val wasTaken = finalHistoryData?.get("status")?.toString()?.equals("Taken", ignoreCase = true) ?: false

        val medication = Medication(
            id = if (useAlarmIdAsId) alarmId else medicationId,
            name = medicationName,
            time = timeString,
            date = date,
            dosage = "$dose comprimido(s)",
            instructions = daysStr,
            takenToday = wasTaken,
            alarmId = alarmId,
            status = status,
            stockQuantity = stockQuantity,
            compartmentId = compartmentId
        )
        medicationsList.add(medication)
    }

    /**
     * Determina o status de um medicamento com base nos dados de histórico pré-carregados
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun determineStatusFromMap(
        historyData: Map<String, Any>?,
        date: LocalDate,
        time: LocalTime,
        currentDateTime: LocalDateTime
    ): MedicationStatus {
        if (historyData == null) {
            val medicationDateTime = LocalDateTime.of(date, time)
            return if (medicationDateTime.isAfter(currentDateTime)) {
                MedicationStatus.PENDING
            } else {
                MedicationStatus.MISSED
            }
        }

        val status = historyData["status"]?.toString() ?: ""
        return when {
            status.equals("Taken", ignoreCase = true) -> MedicationStatus.TAKEN
            status.equals("Missed", ignoreCase = true) -> MedicationStatus.MISSED
            else -> {
                val medicationDateTime = LocalDateTime.of(date, time)
                if (medicationDateTime.isAfter(currentDateTime)) {
                    MedicationStatus.PENDING
                } else {
                    MedicationStatus.MISSED
                }
            }
        }
    }

    /**
     * Verifica se o medicamento deve ser tomado no dia especificado com base na string de dias
     */
    private fun shouldTakeMedicationToday(daysString: String, currentDay: String): Boolean {
        if (daysString.equals("Todos os dias", ignoreCase = true)) {
            return true
        }

        // Normalizar o dia atual para extrair apenas a parte do dia (segunda, terça, etc.)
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

        val days = daysString.split(",").map { it.trim().lowercase() }

        val result = days.any { day ->
            val contains = day.contains(normalizedDay)
            contains
        }

        return result
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun createMedicationsListWithAlarms(
        userId: String,
        medicationDocs: List<com.google.firebase.firestore.DocumentSnapshot>,
        nameById: Map<String, String>,
        historyMap: Map<String, Map<String, Map<String, Any>>>,
        today: LocalDate,
        tomorrow: LocalDate,
        todayString: String,
        tomorrowString: String,
        currentDateTime: LocalDateTime
    ): List<Medication> {
        val medicationsList = mutableListOf<Medication>()

        for (medicationDoc in medicationDocs) {
            val compartment = medicationDoc.get("compartment") as? Map<*, *> ?: continue
            val medicationId = compartment["medicationId"] as? String ?: continue
            val compartmentId = compartment["compartmentId"]?.toString()
            val medicationName = nameById[medicationId] ?: continue

            val alarmsResult = firestore.collection("users")
                .document(userId)
                .collection("medications")
                .document(medicationDoc.id)
                .collection("alarms")
                .get()
                .await()

            if (alarmsResult.isEmpty) {
                continue
            }

            for (alarmDoc in alarmsResult.documents) {
                val hour = (alarmDoc.getLong("hour") ?: 0).toInt()
                val minute = (alarmDoc.getLong("minute") ?: 0).toInt()
                val dose = alarmDoc.getLong("dose")?.toString() ?: "1"
                val daysStr = alarmDoc.getString("days") ?: "Todos os dias"
                val isAM = alarmDoc.getBoolean("am") ?: false
                val alarmId = alarmDoc.id

                val formattedHour = if (isAM) hour else hour + 12
                val timeString = String.format(Locale.getDefault(), "%02d:%02d", formattedHour, minute)
                val medicationTime = LocalDateTime.of(today, LocalTime.of(formattedHour, minute))

                if (shouldTakeMedicationToday(daysStr, today.dayOfWeek.name)) {
                    processMedicationForDate(
                        medicationId = medicationId,
                        medicationName = medicationName,
                        timeString = timeString,
                        date = today,
                        dose = dose,
                        daysStr = daysStr,
                        alarmId = alarmId,
                        stockQuantity = 0,
                        compartmentId = compartmentId,
                        historyMap = historyMap,
                        dateString = todayString,
                        medicationTime = medicationTime,
                        currentDateTime = currentDateTime,
                        medicationsList = medicationsList
                    )
                }

                if (shouldTakeMedicationToday(daysStr, tomorrow.dayOfWeek.name)) {
                    processMedicationForDate(
                        medicationId = medicationId,
                        medicationName = medicationName,
                        timeString = timeString,
                        date = tomorrow,
                        dose = dose,
                        daysStr = daysStr,
                        alarmId = alarmId,
                        stockQuantity = 0,
                        compartmentId = compartmentId,
                        historyMap = historyMap,
                        dateString = tomorrowString,
                        medicationTime = medicationTime,
                        currentDateTime = currentDateTime,
                        medicationsList = medicationsList,
                        useAlarmIdAsId = true
                    )
                }
            }
        }

        return medicationsList
    }

    override suspend fun getMedicationsRawData(): Pair<List<Map<String, Any>>, Map<String, String>> {
        val userId = auth.currentUser?.uid ?: ""

        if (userId.isEmpty()) {
            return Pair(emptyList(), emptyMap())
        }

        try {
            // Buscar documentos de medicamentos do usuário
            val medicationsResult = firestore.collection("users")
                .document(userId)
                .collection("medications")
                .get()
                .await()

            if (medicationsResult.isEmpty) {
                return Pair(emptyList(), emptyMap())
            }

            val medicationDocsList = mutableListOf<Map<String, Any>>()

            // Para cada documento de medicação, buscar os alarmes
            for (medicationDoc in medicationsResult.documents) {
                val docData = medicationDoc.data?.toMutableMap() ?: continue
                docData["id"] = medicationDoc.id

                // Buscar alarmes deste medicamento
                val alarmsResult = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .document(medicationDoc.id)
                    .collection("alarms")
                    .get()
                    .await()

                val alarmsList = alarmsResult.documents.map { alarmDoc ->
                    alarmDoc.data?.toMutableMap()?.apply {
                        put("id", alarmDoc.id)
                    } ?: emptyMap<String, Any>()
                }

                docData["alarms"] = alarmsList
                medicationDocsList.add(docData)
            }

            // Buscar nomes dos medicamentos
            val medicationIds = medicationDocsList.mapNotNull { doc ->
                val compartment = doc["compartment"] as? Map<*, *>
                compartment?.get("medicationId") as? String
            }.distinct()

            val medicationNames = if (medicationIds.isNotEmpty()) {
                val medicationsSnap = firestore.collection("medications")
                    .whereIn(com.google.firebase.firestore.FieldPath.documentId(), medicationIds)
                    .get()
                    .await()

                medicationsSnap.documents.associate { doc ->
                    val name = doc.getString("name") ?: doc.getString("displayName") ?: ""
                    doc.id to name
                }
            } else {
                emptyMap()
            }

            return Pair(medicationDocsList, medicationNames)
        } catch (e: Exception) {
            return Pair(emptyList(), emptyMap())
        }
    }

    override suspend fun getMedicationHistory(
        userId: String,
        medicationIds: List<String>,
        dates: List<String>
    ): List<Map<String, Any>> {

        try {
            val historyList = mutableListOf<Map<String, Any>>()

            for (medicationId in medicationIds) {
                val historySnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .document(medicationId)
                    .collection("history")
                    .get()
                    .await()

                for (historyDoc in historySnapshot.documents) {
                    if (historyDoc.exists()) {
                        val data = historyDoc.data?.toMutableMap() ?: continue
                        data["medicationId"] = medicationId

                        // Extrair a data do ID do documento (formato: data_alarmId)
                        val docId = historyDoc.id
                        val dateFromId = if (docId.contains("_")) {
                            docId.substringBefore("_")
                        } else {
                            docId // Compatibilidade com formato antigo
                        }

                        data["date"] = dateFromId
                        data["documentId"] = docId // Manter o ID completo para referência
                        historyList.add(data)
                    }
                }
            }

            android.util.Log.d("AssistedHomeRemoteDS", "Buscados ${historyList.size} registros de histórico completo do Firebase")
            return historyList
        } catch (e: Exception) {
            android.util.Log.e("AssistedHomeRemoteDS", "Erro ao buscar histórico completo", e)
            return emptyList()
        }
    }

    override suspend fun getAllMedicationHistory(
        userId: String,
        medicationIds: List<String>
    ): List<Map<String, Any>> {
        if (userId.isEmpty() || medicationIds.isEmpty()) {
            return emptyList()
        }

        try {
            val historyList = mutableListOf<Map<String, Any>>()

            for (medicationId in medicationIds) {
                val historySnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .document(medicationId)
                    .collection("history")
                    .get()
                    .await()

                for (historyDoc in historySnapshot.documents) {
                    if (historyDoc.exists()) {
                        val data = historyDoc.data?.toMutableMap() ?: continue
                        data["medicationId"] = medicationId
                        data["date"] = historyDoc.id // O ID do documento é a data
                        historyList.add(data)
                    }
                }
            }

            android.util.Log.d("AssistedHomeRemoteDS", "Buscados ${historyList.size} registros de histórico completo do Firebase")
            return historyList
        } catch (e: Exception) {
            android.util.Log.e("AssistedHomeRemoteDS", "Erro ao buscar histórico completo", e)
            return emptyList()
        }
    }
}
