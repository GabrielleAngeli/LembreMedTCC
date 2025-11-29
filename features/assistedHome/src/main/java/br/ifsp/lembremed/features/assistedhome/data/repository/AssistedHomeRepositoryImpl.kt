package br.ifsp.lembremed.features.assistedhome.data.repository

import br.ifsp.lembremed.features.assistedhome.data.datasource.AssistedHomeLocalDataSource
import br.ifsp.lembremed.features.assistedhome.data.datasource.AssistedHomeRemoteDataSource
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import br.ifsp.lembremed.features.assistedhome.domain.repository.AssistedHomeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class AssistedHomeRepositoryImpl(
    private val remoteDataSource: AssistedHomeRemoteDataSource,
    private val localDataSource: AssistedHomeLocalDataSource,
    private val database: br.ifsp.lembred.core.database.AppDatabase,
    private val firestore: com.google.firebase.firestore.FirebaseFirestore,
    private val auth: com.google.firebase.auth.FirebaseAuth
) : AssistedHomeRepository {

    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var medicationsListener: com.google.firebase.firestore.ListenerRegistration? = null
    private val historyListeners = mutableListOf<com.google.firebase.firestore.ListenerRegistration>()
    private val alarmListeners = mutableListOf<com.google.firebase.firestore.ListenerRegistration>()

    private var isListenerSetup = false

    override suspend fun getMedicationsForAssisted(): Flow<List<Medication>> {
        val isFirstLoad = withContext(Dispatchers.IO) {
            val userId = auth.currentUser?.uid ?: ""
            val localMedications = database.medicationDao().getAllMedicationsSync(userId)
            localMedications.isEmpty()
        }

        val userId = auth.currentUser?.uid ?: ""

        if (!isListenerSetup) {
            setupFirestoreListeners(userId)
            isListenerSetup = true
        }

        if (isFirstLoad) {
            // Se o banco está vazio, sincronizar ANTES de retornar o Flow (síncrono)
            withContext(Dispatchers.IO) {
                try {
                    android.util.Log.d("AssistedHomeRepo", "Primeira carga - sincronizando dados do Firebase")

                    // Primeiro sincroniza mudanças pendentes
                    syncPendingChanges()

                    // Depois atualiza dados do Firebase
                    val (medicationDocs, medicationNames) = remoteDataSource.getMedicationsRawData()

                    if (medicationDocs.isNotEmpty()) {
                        val medicationIds = medicationDocs.mapNotNull { doc ->
                            val compartment = doc["compartment"] as? Map<*, *>
                            compartment?.get("medicationId") as? String
                        }.distinct()

                        // Buscar TODO o histórico sem limite de datas
                        val historyData = remoteDataSource.getAllMedicationHistory(
                            userId = userId,
                            medicationIds = medicationIds
                        )

                        localDataSource.saveMedicationsFromFirebase(medicationDocs, medicationNames, historyData)

                        android.util.Log.d("AssistedHomeRepo", "Primeira sincronização concluída - ${historyData.size} registros de histórico sincronizados")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AssistedHomeRepo", "Erro na primeira sincronização", e)
                }
            }
        } else {
            // Se já tem dados locais, sincronizar em segundo plano (assíncrono)
            backgroundScope.launch {
                try {
                    android.util.Log.d("AssistedHomeRepo", "Sincronização em segundo plano")

                    syncPendingChanges()

                    val (medicationDocs, medicationNames) = remoteDataSource.getMedicationsRawData()

                    if (medicationDocs.isNotEmpty()) {
                        val medicationIds = medicationDocs.mapNotNull { doc ->
                            val compartment = doc["compartment"] as? Map<*, *>
                            compartment?.get("medicationId") as? String
                        }.distinct()

                        val historyData = remoteDataSource.getAllMedicationHistory(
                            userId = userId,
                            medicationIds = medicationIds
                        )

                        localDataSource.saveMedicationsFromFirebase(medicationDocs, medicationNames, historyData)

                        android.util.Log.d("AssistedHomeRepo", "Sincronização em segundo plano concluída - ${historyData.size} registros")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AssistedHomeRepo", "Erro na sincronização em segundo plano", e)
                }
            }
        }

        // Retornar o Flow que observa continuamente o banco local
        return localDataSource.getMedicationsFromLocal()
    }

    override suspend fun getUserName(): Flow<String> {
        return localDataSource.getUserName()
    }

    override suspend fun updateMedicationStatus(
        medicationId: String,
        date: String,
        alarmId: String,
        status: String,
        scheduledTime: String,
        takenTime: java.time.LocalDateTime?,
        dose: Int
    ) {
        localDataSource.updateMedicationStatusOffline(
            medicationId = medicationId,
            date = date,
            alarmId = alarmId,
            status = status,
            scheduledTime = scheduledTime,
            takenTime = takenTime,
            dose = dose
        )

        try {
            syncPendingChanges()
        } catch (_: Exception) {
            // Silent fail
        }
    }

    override suspend fun syncPendingChanges(): Boolean {
        return try {
            val userId = auth.currentUser?.uid ?: return false

            // Mover para thread IO para evitar erro de acesso ao banco na thread principal
            val pendingItems = withContext(Dispatchers.IO) {
                database.pendingSyncDao().getAllPending(userId)
            }

            if (pendingItems.isEmpty()) {
                return true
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
                            val takenTimeTimestamp = com.google.firebase.Timestamp(
                                java.util.Date(takenTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli())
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
                            "date" to historyDocId,  // Usar historyDocId ao invés de apenas date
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
                                    java.util.Date(takenTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli())
                                )
                                createData["takenTime"] = takenTimeTimestamp
                            } catch (_: Exception) {
                                createData["takenTime"] = com.google.firebase.Timestamp.now()
                            }
                        }

                        historyRef.set(createData).await()
                    }

                    // Decrementar o estoque se o status for "Taken"
                    if (status == "Taken") {
                        try {
                            val dose = data.optInt("dose", 1)
                            updateMedicationStock(userId, medicationId, dose)
                        } catch (e: Exception) {
                            android.util.Log.e("AssistedHomeRepo", "Erro ao atualizar estoque: ${e.message}")
                        }
                    }

                    database.pendingSyncDao().delete(item.id)
                } catch (e: Exception) {
                    android.util.Log.e("AssistedHomeRepo", "Erro ao sincronizar item: ${e.message}")
                    val newRetryCount = item.retryCount + 1
                    if (newRetryCount < 3) {
                        database.pendingSyncDao().updateRetryCount(item.id, newRetryCount)
                    } else {
                        database.pendingSyncDao().delete(item.id)
                    }
                }
            }

            true
        } catch (e: Exception) {
            android.util.Log.e("AssistedHomeRepo", "Erro geral na sincronização: ${e.message}")
            false
        }
    }

    /**
     * Atualiza a quantidade de estoque de um medicamento decrementando pela dose tomada
     */
    private suspend fun updateMedicationStock(userId: String, medicationId: String, dose: Int) {
        try {
            val medicationRef = firestore.collection("users")
                .document(userId)
                .collection("medications")
                .document(medicationId)

            // Get the current medication document
            val medicationDoc = medicationRef.get().await()

            if (medicationDoc.exists() && medicationDoc.contains("stockReminder")) {
                // Get the current stockReminder data
                val stockReminder = medicationDoc.get("stockReminder") as? Map<String, Any>

                if (stockReminder != null && stockReminder.containsKey("quantity")) {
                    // Get the current quantity
                    val currentQuantity = (stockReminder["quantity"] as Number).toInt()

                    // Calculate new quantity after taking the dose
                    val newQuantity = maxOf(0, currentQuantity - dose)

                    // Update only the quantity field in stockReminder on Firebase
                    medicationRef.update("stockReminder.quantity", newQuantity).await()

                    // Atualizar também o banco local para refletir imediatamente na UI
                    withContext(Dispatchers.IO) {
                        try {
                            database.medicationDao().updateStockQuantity(medicationId, newQuantity)
                            android.util.Log.d("AssistedHomeRepo", "Estoque atualizado no Firebase e banco local: $currentQuantity -> $newQuantity (dose: $dose)")
                        } catch (e: Exception) {
                            android.util.Log.e("AssistedHomeRepo", "Erro ao atualizar estoque no banco local: ${e.message}")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("AssistedHomeRepo", "Erro ao atualizar estoque: ${e.message}", e)
        }
    }

    private fun setupFirestoreListeners(userId: String) {
        removeFirestoreListeners()

        medicationsListener = firestore.collection("users")
            .document(userId)
            .collection("medications")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || snapshot.metadata.isFromCache) {
                    return@addSnapshotListener
                }

                backgroundScope.launch {
                    try {
                        syncAllData(userId)
                    } catch (_: Exception) {
                    }
                }
            }

        setupHistoryListeners(userId)
        setupAlarmListeners(userId)
    }

    private fun setupHistoryListeners(userId: String) {
        backgroundScope.launch {
            try {
                val medicationsSnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .get()
                    .await()

                historyListeners.forEach { it.remove() }
                historyListeners.clear()

                for (doc in medicationsSnapshot.documents) {
                    val medicationId = doc.id

                    val historyListener = firestore.collection("users")
                        .document(userId)
                        .collection("medications")
                        .document(medicationId)
                        .collection("history")
                        .addSnapshotListener { historySnapshot, error ->
                            if (error != null || historySnapshot == null || historySnapshot.metadata.isFromCache) {
                                return@addSnapshotListener
                            }

                            backgroundScope.launch {
                                try {
                                    syncAllData(userId)
                                } catch (_: Exception) {
                                }
                            }
                        }

                    historyListeners.add(historyListener)
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun setupAlarmListeners(userId: String) {
        backgroundScope.launch {
            try {
                val medicationsSnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .get()
                    .await()

                alarmListeners.forEach { it.remove() }
                alarmListeners.clear()

                for (doc in medicationsSnapshot.documents) {
                    val medicationId = doc.id

                    val alarmListener = firestore.collection("users")
                        .document(userId)
                        .collection("medications")
                        .document(medicationId)
                        .collection("alarms")
                        .addSnapshotListener { alarmSnapshot, error ->
                            if (error != null || alarmSnapshot == null || alarmSnapshot.metadata.isFromCache) {
                                return@addSnapshotListener
                            }

                            backgroundScope.launch {
                                try {
                                    syncAllData(userId)
                                } catch (_: Exception) {
                                }
                            }
                        }

                    alarmListeners.add(alarmListener)
                }
            } catch (_: Exception) {
            }
        }
    }

    private suspend fun syncAllData(userId: String) {
        syncPendingChanges()

        val (medicationDocs, medicationNames) = remoteDataSource.getMedicationsRawData()

        if (medicationDocs.isNotEmpty()) {
            val medicationIds = medicationDocs.mapNotNull { doc ->
                val compartment = doc["compartment"] as? Map<*, *>
                compartment?.get("medicationId") as? String
            }.distinct()

            val historyData = remoteDataSource.getAllMedicationHistory(
                userId = userId,
                medicationIds = medicationIds
            )

            localDataSource.saveMedicationsFromFirebase(medicationDocs, medicationNames, historyData)
        }
    }

    private fun removeFirestoreListeners() {
        medicationsListener?.remove()
        medicationsListener = null

        historyListeners.forEach { it.remove() }
        historyListeners.clear()

        alarmListeners.forEach { it.remove() }
        alarmListeners.clear()
    }

    fun cleanup() {
        removeFirestoreListeners()
        isListenerSetup = false
    }
}
