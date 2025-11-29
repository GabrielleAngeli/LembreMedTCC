package br.ifsp.lembremed.features.assistedhome.data.service

import android.content.Context
import br.ifsp.lembred.core.database.AppDatabase
import br.ifsp.lembred.core.database.entities.PendingSyncEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import java.time.LocalDateTime

class SyncService(
    private val context: Context,
    private val database: AppDatabase,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    suspend fun addPendingMedicationStatusUpdate(
        medicationId: String,
        date: String,
        alarmId: String,
        status: String,
        scheduledTime: String,
        takenTime: LocalDateTime?
    ) {
        val userId = auth.currentUser?.uid ?: return

        val data = JSONObject().apply {
            put("medicationId", medicationId)
            put("date", date)
            put("alarmId", alarmId)
            put("status", status)
            put("scheduledTime", scheduledTime)
            put("takenTime", takenTime?.toString())
        }.toString()

        val pendingSync = PendingSyncEntity(
            entityType = "MEDICATION_HISTORY",
            entityId = "$medicationId-$date",
            action = "UPDATE_STATUS",
            data = data,
            createdAt = LocalDateTime.now(),
            userId = userId
        )

        database.pendingSyncDao().insert(pendingSync)
    }

    suspend fun syncPendingChanges(): Boolean {
        val userId = auth.currentUser?.uid ?: return false

        try {
            val pendingItems = database.pendingSyncDao().getAllPending(userId)

            if (pendingItems.isEmpty()) {
                return true
            }

            for (item in pendingItems) {
                try {
                    when (item.action) {
                        "UPDATE_STATUS" -> syncMedicationStatus(item)
                    }
                    database.pendingSyncDao().delete(item.id)
                } catch (e: Exception) {
                    val newRetryCount = item.retryCount + 1
                    if (newRetryCount < 3) {
                        database.pendingSyncDao().updateRetryCount(item.id, newRetryCount)
                    } else {
                        database.pendingSyncDao().delete(item.id)
                    }
                }
            }

            return true
        } catch (e: Exception) {
            return false
        }
    }

    private suspend fun syncMedicationStatus(item: PendingSyncEntity) {
        val userId = item.userId
        val data = JSONObject(item.data)

        val medicationId = data.getString("medicationId")
        val date = data.getString("date")
        val status = data.getString("status")
        val scheduledTime = data.getString("scheduledTime")
        val alarmId = data.optString("alarmId", null)
        val takenTimeStr = data.optString("takenTime", null)

        val historyData = mutableMapOf<String, Any>(
            "status" to status,
            "scheduledTime" to scheduledTime,
            "createdAt" to com.google.firebase.Timestamp.now()
        )

        if (alarmId != null) {
            historyData["alarmId"] = alarmId
        }

        if (takenTimeStr != null && takenTimeStr != "null") {
            historyData["takenTime"] = com.google.firebase.Timestamp.now()
        }

        firestore.collection("users")
            .document(userId)
            .collection("medications")
            .document(medicationId)
            .collection("history")
            .document(date)
            .set(historyData)
            .await()
    }

    suspend fun hasPendingChanges(): Boolean {
        val userId = auth.currentUser?.uid ?: return false
        return database.pendingSyncDao().getAllPending(userId).isNotEmpty()
    }
}

