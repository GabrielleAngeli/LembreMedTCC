package br.ifsp.lembremed.features.assistedprogressdetails.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembremed.features.assistedprogressdetails.data.datasource.MedicationHistoryDataSource
import br.ifsp.lembremed.features.assistedprogressdetails.domain.model.MedicationHistoryByMonth
import br.ifsp.lembred.core.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class MedicationHistoryRepository(
    private val dataSource: MedicationHistoryDataSource,
    private val database: AppDatabase,
    private val auth: com.google.firebase.auth.FirebaseAuth,
    private val firestore: com.google.firebase.firestore.FirebaseFirestore
) {
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMedicationHistory(medicationId: String, assistedId: String? = null): List<MedicationHistoryByMonth> {
        return dataSource.getMedicationHistory(medicationId, assistedId)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun updateMedicationStatus(
        medicationId: String,
        date: String,
        alarmId: String,
        status: String,
        scheduledTime: String,
        takenTime: java.time.LocalDateTime?
    ) {
        withContext(Dispatchers.IO) {
            val userId = auth.currentUser?.uid ?: return@withContext

            try {
                // Buscar o horário correto do alarme ao invés de usar o scheduledTime passado
                val alarms = database.medicationAlarmDao().getAlarmsByMedication(medicationId)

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

                // Buscar o horário correto usando o alarmId
                val correctScheduledTime = alarmIdToTimeMap[alarmId] ?: scheduledTime

                // Salvar no Room
                val historyEntity = br.ifsp.lembred.core.database.entities.MedicationHistoryEntity(
                    medicationId = medicationId,
                    date = date,
                    alarmId = alarmId,
                    status = status,
                    scheduledTime = correctScheduledTime,
                    takenTime = takenTime,
                    createdAt = java.time.LocalDateTime.now(),
                    userId = userId
                )
                database.medicationHistoryDao().insertHistory(historyEntity)

                // Criar pending sync para sincronizar com Firebase depois
                val pendingSync = br.ifsp.lembred.core.database.entities.PendingSyncEntity(
                    entityType = "MEDICATION_HISTORY",
                    entityId = "$medicationId-$date",
                    action = "UPDATE_STATUS",
                    data = org.json.JSONObject().apply {
                        put("medicationId", medicationId)
                        put("date", date)
                        put("alarmId", alarmId)
                        put("status", status)
                        put("scheduledTime", correctScheduledTime)
                        put("takenTime", takenTime?.toString() ?: "")
                    }.toString(),
                    userId = userId,
                    createdAt = java.time.LocalDateTime.now(),
                    retryCount = 0
                )
                database.pendingSyncDao().insert(pendingSync)

                // Tentar sincronizar imediatamente se estiver online
                syncPendingChanges()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun syncPendingChanges() {
        try {
            val userId = auth.currentUser?.uid ?: return
            val pendingItems = database.pendingSyncDao().getAllPending(userId)

            if (pendingItems.isEmpty()) {
                return
            }

            for (item in pendingItems) {
                try {
                    val data = org.json.JSONObject(item.data)
                    val medicationId = data.getString("medicationId")
                    val date = data.getString("date")
                    val status = data.getString("status")
                    val alarmId = data.optString("alarmId", "")

                    // Usar o formato data_alarmId para o ID do documento no Firebase
                    val historyDocId = if (alarmId.isNotEmpty() && alarmId != "null") {
                        "${date}_${alarmId}"
                    } else {
                        date
                    }

                    // Preparar apenas os campos que devem ser atualizados
                    val updateData = mutableMapOf<String, Any>(
                        "status" to status
                    )

                    val takenTimeStr = data.optString("takenTime", "")
                    if (takenTimeStr.isNotEmpty() && takenTimeStr != "null") {
                        try {
                            val takenTime = java.time.LocalDateTime.parse(takenTimeStr)
                            // Usar o timezone local do sistema ao invés de UTC
                            val takenTimeTimestamp = com.google.firebase.Timestamp(
                                java.util.Date(
                                    takenTime.atZone(java.time.ZoneId.systemDefault()).toInstant()
                                        .toEpochMilli()
                                )
                            )
                            updateData["takenTime"] = takenTimeTimestamp
                        } catch (_: Exception) {
                            updateData["takenTime"] = com.google.firebase.Timestamp.now()
                        }
                    }

                    val historyRef = firestore.collection("users")
                        .document(userId)
                        .collection("medications")
                        .document(medicationId)
                        .collection("history")
                        .document(historyDocId)  // Usar historyDocId ao invés de apenas date

                    // Verificar se o documento existe
                    val docSnapshot = historyRef.get().await()

                    if (docSnapshot.exists()) {
                        // Documento existe - usar UPDATE para modificar apenas status e takenTime
                        historyRef.update(updateData).await()
                    } else {
                        // Documento não existe - criar com todos os campos necessários
                        val scheduledTime = data.getString("scheduledTime")
                        val createData = mutableMapOf<String, Any>(
                            "status" to status,
                            "date" to historyDocId,  // Usar historyDocId ao invés de date
                            "scheduledTime" to scheduledTime,
                            "createdAt" to com.google.firebase.Timestamp.now()
                        )

                        if (alarmId.isNotEmpty() && alarmId != "null") {
                            createData["alarmId"] = alarmId
                        }

                        if (takenTimeStr.isNotEmpty() && takenTimeStr != "null") {
                            try {
                                val takenTime = java.time.LocalDateTime.parse(takenTimeStr)
                                val takenTimeTimestamp = com.google.firebase.Timestamp(
                                    java.util.Date(
                                        takenTime.atZone(java.time.ZoneId.systemDefault()).toInstant()
                                            .toEpochMilli()
                                    )
                                )
                                createData["takenTime"] = takenTimeTimestamp
                            } catch (_: Exception) {
                                createData["takenTime"] = com.google.firebase.Timestamp.now()
                            }
                        }

                        historyRef.set(createData).await()
                    }

                    // Deletar o item após sincronizar com sucesso
                    database.pendingSyncDao().delete(item.id)

                    android.util.Log.d("MedicationHistoryRepo", "Item sincronizado com sucesso: $medicationId-$date")

                } catch (e: Exception) {
                    android.util.Log.e("MedicationHistoryRepo", "Erro ao sincronizar item: ${e.message}")
                    // Se falhar, incrementa o retry count
                    val newRetryCount = item.retryCount + 1
                    if (newRetryCount < 3) {
                        database.pendingSyncDao().updateRetryCount(item.id, newRetryCount)
                    } else {
                        // Após 3 tentativas, deletar o item
                        database.pendingSyncDao().delete(item.id)
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("MedicationHistoryRepo", "Erro geral na sincronização: ${e.message}")
        }
    }
}
