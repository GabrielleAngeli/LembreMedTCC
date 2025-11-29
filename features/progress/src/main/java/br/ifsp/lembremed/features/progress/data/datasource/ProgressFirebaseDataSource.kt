package br.ifsp.lembremed.features.progress.data.datasource

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembremed.features.progress.domain.model.DayStatus
import br.ifsp.lembremed.features.progress.domain.model.MedicationProgress
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class ProgressFirebaseDataSource(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMedicationsRawData(): Pair<List<Map<String, Any>>, Map<String, String>> {
        val userId = auth.currentUser?.uid ?: return Pair(emptyList(), emptyMap())

        return try {
            val medicationsSnapshot = firestore.collection("users")
                .document(userId)
                .collection("medications")
                .get()
                .await()

            if (medicationsSnapshot.isEmpty) {
                return Pair(emptyList(), emptyMap())
            }

            // Coletar todos os documentos de medicamentos
            val medicationDocs = medicationsSnapshot.documents.mapNotNull { document ->
                val data = document.data ?: return@mapNotNull null
                val mutableData = data.toMutableMap()

                val alarmsSnapshot = document.reference.collection("alarms").get().await()
                val alarms = alarmsSnapshot.documents.map { alarmDoc ->
                    val alarmData = alarmDoc.data?.toMutableMap() ?: mutableMapOf()
                    alarmData["id"] = alarmDoc.id
                    alarmData
                }
                mutableData["alarms"] = alarms

                mutableData
            }

            // Coletar IDs de medicamentos
            val medicationIds = medicationDocs.mapNotNull { doc ->
                val compartment = doc["compartment"] as? Map<*, *>
                compartment?.get("medicationId") as? String
            }.distinct()

            // Buscar nomes dos medicamentos
            val nameById = fetchMedicationNames(medicationIds)

            Pair(medicationDocs, nameById)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(emptyList(), emptyMap())
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMedicationHistoryForDates(
        medicationIds: List<String>,
        dates: List<String>
    ): Map<String, List<Map<String, Any>>> {
        val userId = auth.currentUser?.uid ?: return emptyMap()
        val historyByMedication = mutableMapOf<String, MutableList<Map<String, Any>>>()

        try {
            for (medicationId in medicationIds) {
                historyByMedication[medicationId] = mutableListOf()

                // Buscar TODOS os documentos de histórico do medicamento
                val historySnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .document(medicationId)
                    .collection("history")
                    .get()
                    .await()

                for (historyDoc in historySnapshot.documents) {
                    val docId = historyDoc.id

                    // Extrair a data do ID do documento (formato: data_alarmId ou apenas data para compatibilidade)
                    val dateFromDoc = if (docId.contains("_")) {
                        docId.substringBefore("_")
                    } else {
                        docId
                    }

                    if (dates.contains(dateFromDoc)) {
                        val historyData = historyDoc.data?.toMutableMap() ?: continue
                        historyData["medicationId"] = medicationId
                        historyData["date"] = dateFromDoc
                        historyData["documentId"] = docId
                        historyByMedication[medicationId]?.add(historyData)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return historyByMedication
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun fetchMedicationHistory(
        userId: String,
        medicationDocId: String,
        dates: List<LocalDate>,
        alarms: List<com.google.firebase.firestore.DocumentSnapshot>
    ): Map<String, List<DayStatus>> {
        val historyMap = mutableMapOf<String, MutableList<DayStatus>>()

        for (date in dates) {
            val dateString = date.format(DateTimeFormatter.ISO_DATE)
            historyMap[dateString] = mutableListOf()
        }

        val alarmTimeMap = mutableMapOf<String, String>()
        alarms.forEach { alarmDoc ->
            val hour = (alarmDoc.get("hour") as? Number)?.toInt() ?: return@forEach
            val minute = (alarmDoc.get("minute") as? Number)?.toInt() ?: return@forEach
            val isAM = alarmDoc.get("am") as? Boolean ?: false
            val alarmId = alarmDoc.id

            val hour24 = if (isAM) {
                if (hour == 12) 0 else hour
            } else {
                if (hour == 12) 12 else hour + 12
            }

            val timeString = String.format(Locale.getDefault(), "%02d:%02d", hour24, minute)
            alarmTimeMap[alarmId] = timeString
        }

        try {
            // Buscar TODOS os documentos de histórico de uma vez
            val allHistoryDocs = firestore.collection("users")
                .document(userId)
                .collection("medications")
                .document(medicationDocId)
                .collection("history")
                .get()
                .await()

            // Processar cada documento de histórico
            for (historyDoc in allHistoryDocs.documents) {
                val dateFromDoc = historyDoc.getString("date") ?: historyDoc.id

                // Verificar se esta data está nos últimos 7 dias
                if (historyMap.containsKey(dateFromDoc)) {
                    val status = historyDoc.getString("status") ?: "Pending"
                    val alarmId = historyDoc.getString("alarmId") ?: ""

                    val time = alarmTimeMap[alarmId] ?: ""

                    if (time.isNotEmpty()) {
                        historyMap[dateFromDoc]?.add(
                            DayStatus(
                                time = time,
                                status = status,
                                alarmId = alarmId
                            )
                        )
                    }
                }
            }

            // Para cada data dos últimos 7 dias, verificar se faltam alarmes
            for (date in dates) {
                val dateString = date.format(DateTimeFormatter.ISO_DATE)
                val existingStatuses = historyMap[dateString] ?: mutableListOf()
                val existingAlarmIds = existingStatuses.map { it.alarmId }.toSet()

                // Para cada alarme configurado, verificar se deveria estar no histórico
                alarms.forEach { alarmDoc ->
                    val hour = (alarmDoc.get("hour") as? Number)?.toInt() ?: return@forEach
                    val minute = (alarmDoc.get("minute") as? Number)?.toInt() ?: return@forEach
                    val isAM = alarmDoc.get("am") as? Boolean ?: false
                    val daysStr = alarmDoc.getString("days") ?: "Todos os dias"
                    val alarmId = alarmDoc.id

                    val hour24 = if (isAM) {
                        if (hour == 12) 0 else hour
                    } else {
                        if (hour == 12) 12 else hour + 12
                    }

                    val timeString = String.format(Locale.getDefault(), "%02d:%02d", hour24, minute)

                    // Se esse horário ainda não existe no histórico e deveria existir
                    if (!existingAlarmIds.contains(alarmId) && shouldTakeMedicationOnDay(daysStr, date.dayOfWeek.name)) {
                        val status = if (date.isBefore(LocalDate.now())) {
                            "Missed" // Se é dia passado e não tem histórico, foi perdido
                        } else if (date.isEqual(LocalDate.now())) {
                            // Se é hoje, verificar se o horário já passou
                            val currentTime = java.time.LocalTime.now()
                            val medicationTime = java.time.LocalTime.of(hour24, minute)
                            if (currentTime.isAfter(medicationTime)) "Missed" else "Pending"
                        } else {
                            "Pending" // Se é dia futuro, está pendente
                        }

                        historyMap[dateString]?.add(
                            DayStatus(
                                time = timeString,
                                status = status,
                                alarmId = alarmId
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return historyMap
    }

    private fun shouldTakeMedicationOnDay(daysString: String, currentDay: String): Boolean {
        if (daysString.equals("Todos os dias", ignoreCase = true)) {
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

        val days = daysString.split(",").map { it.trim().lowercase() }

        return days.any { day ->
            day.contains(normalizedDay)
        }
    }

    private suspend fun fetchMedicationNames(medicationIds: List<String>): Map<String, String> {
        return try {
            val medicationsSnap = firestore.collection("medications")
                .whereIn(com.google.firebase.firestore.FieldPath.documentId(), medicationIds)
                .get()
                .await()

            medicationsSnap.documents.associate { doc ->
                val name = doc.getString("name") ?: doc.getString("displayName") ?: ""
                doc.id to name
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyMap()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMedicationsRawDataForUser(userId: String): Pair<List<Map<String, Any>>, Map<String, String>> {
        return try {
            val medicationsSnapshot = firestore.collection("users")
                .document(userId)
                .collection("medications")
                .get()
                .await()

            if (medicationsSnapshot.isEmpty) {
                return Pair(emptyList(), emptyMap())
            }

            // Coletar todos os documentos de medicamentos
            val medicationDocs = medicationsSnapshot.documents.mapNotNull { document ->
                val data = document.data ?: return@mapNotNull null
                val mutableData = data.toMutableMap()

                // Buscar alarmes e INCLUIR o ID do documento
                val alarmsSnapshot = document.reference.collection("alarms").get().await()
                val alarms = alarmsSnapshot.documents.map { alarmDoc ->
                    val alarmData = alarmDoc.data?.toMutableMap() ?: mutableMapOf()
                    // IMPORTANTE: Incluir o ID do documento do alarme
                    alarmData["id"] = alarmDoc.id
                    alarmData
                }
                mutableData["alarms"] = alarms

                mutableData
            }

            // Coletar IDs de medicamentos
            val medicationIds = medicationDocs.mapNotNull { doc ->
                val compartment = doc["compartment"] as? Map<*, *>
                compartment?.get("medicationId") as? String
            }.distinct()

            // Buscar nomes dos medicamentos
            val nameById = fetchMedicationNames(medicationIds)

            Pair(medicationDocs, nameById)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(emptyList(), emptyMap())
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMedicationHistoryForDatesAndUser(
        userId: String,
        medicationIds: List<String>,
        dates: List<String>
    ): Map<String, Map<String, List<Map<String, Any>>>> {
        val historyByMedication = mutableMapOf<String, MutableMap<String, MutableList<Map<String, Any>>>>()

        try {
            android.util.Log.d("ProgressFirebaseDS", "Buscando histórico para userId: $userId")
            android.util.Log.d("ProgressFirebaseDS", "Medicamentos: ${medicationIds.joinToString()}")
            android.util.Log.d("ProgressFirebaseDS", "Datas: ${dates.joinToString()}")

            for (medicationId in medicationIds) {
                historyByMedication[medicationId] = mutableMapOf()

                android.util.Log.d("ProgressFirebaseDS", "Buscando histórico do medicamento: $medicationId")

                // Buscar TODOS os documentos de histórico do medicamento
                val historySnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .document(medicationId)
                    .collection("history")
                    .get()
                    .await()

                android.util.Log.d("ProgressFirebaseDS", "Documentos de histórico encontrados: ${historySnapshot.size()}")

                for (historyDoc in historySnapshot.documents) {
                    val dateFromDoc = historyDoc.getString("date") ?: historyDoc.id

                    android.util.Log.d("ProgressFirebaseDS", "Processando histórico da data: $dateFromDoc")
                    android.util.Log.d("ProgressFirebaseDS", "Data está nas datas solicitadas? ${dates.contains(dateFromDoc)}")

                    // Verificar se esta data está nas datas solicitadas
                    if (dates.contains(dateFromDoc)) {
                        val historyData = historyDoc.data?.toMutableMap() ?: continue
                        historyData["medicationId"] = medicationId
                        historyData["date"] = dateFromDoc

                        android.util.Log.d("ProgressFirebaseDS", "Dados do histórico: scheduledTime=${historyData["scheduledTime"]}, status=${historyData["status"]}")

                        if (!historyByMedication[medicationId]!!.containsKey(dateFromDoc)) {
                            historyByMedication[medicationId]!![dateFromDoc] = mutableListOf()
                        }
                        historyByMedication[medicationId]!![dateFromDoc]!!.add(historyData)

                        android.util.Log.d("ProgressFirebaseDS", "Histórico adicionado para $medicationId na data $dateFromDoc")
                    }
                }

                android.util.Log.d("ProgressFirebaseDS", "Total de datas com histórico para $medicationId: ${historyByMedication[medicationId]?.size ?: 0}")
            }

            android.util.Log.d("ProgressFirebaseDS", "Histórico completo: ${historyByMedication.size} medicamentos processados")
        } catch (e: Exception) {
            android.util.Log.e("ProgressFirebaseDS", "Erro ao buscar histórico", e)
            e.printStackTrace()
        }

        return historyByMedication
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getAllMedicationHistoryForUser(
        userId: String,
        medicationIds: List<String>
    ): Map<String, Map<String, List<Map<String, Any>>>> {
        val historyByMedication = mutableMapOf<String, MutableMap<String, MutableList<Map<String, Any>>>>()

        try {
            android.util.Log.d("ProgressFirebaseDS", "Buscando TODO o histórico para userId: $userId")
            android.util.Log.d("ProgressFirebaseDS", "Medicamentos: ${medicationIds.joinToString()}")

            for (medicationId in medicationIds) {
                historyByMedication[medicationId] = mutableMapOf()

                android.util.Log.d("ProgressFirebaseDS", "Buscando histórico do medicamento: $medicationId")

                // Buscar TODOS os documentos de histórico do medicamento (sem filtro de datas)
                val historySnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .document(medicationId)
                    .collection("history")
                    .get()
                    .await()

                android.util.Log.d("ProgressFirebaseDS", "Documentos de histórico encontrados: ${historySnapshot.size()}")

                for (historyDoc in historySnapshot.documents) {
                    val docId = historyDoc.id

                    // Extrair a data do ID do documento (formato: data_alarmId ou apenas data)
                    val dateFromDoc = if (docId.contains("_")) {
                        docId.substringBefore("_")
                    } else {
                        historyDoc.getString("date") ?: docId
                    }

                    android.util.Log.d("ProgressFirebaseDS", "Processando histórico da data: $dateFromDoc")

                    // Adicionar TODAS as datas, sem filtro
                    val historyData = historyDoc.data?.toMutableMap() ?: continue
                    historyData["medicationId"] = medicationId
                    historyData["date"] = dateFromDoc
                    historyData["documentId"] = docId

                    android.util.Log.d("ProgressFirebaseDS", "Dados do histórico: scheduledTime=${historyData["scheduledTime"]}, status=${historyData["status"]}")

                    if (!historyByMedication[medicationId]!!.containsKey(dateFromDoc)) {
                        historyByMedication[medicationId]!![dateFromDoc] = mutableListOf()
                    }
                    historyByMedication[medicationId]!![dateFromDoc]!!.add(historyData)

                    android.util.Log.d("ProgressFirebaseDS", "Histórico adicionado para $medicationId na data $dateFromDoc")
                }

                android.util.Log.d("ProgressFirebaseDS", "Total de datas com histórico para $medicationId: ${historyByMedication[medicationId]?.size ?: 0}")
            }

            android.util.Log.d("ProgressFirebaseDS", "Histórico completo: ${historyByMedication.size} medicamentos processados")
        } catch (e: Exception) {
            android.util.Log.e("ProgressFirebaseDS", "Erro ao buscar histórico", e)
            e.printStackTrace()
        }

        return historyByMedication
    }
}
