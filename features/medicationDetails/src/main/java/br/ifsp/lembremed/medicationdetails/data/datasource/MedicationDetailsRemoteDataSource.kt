package br.ifsp.lembremed.medicationdetails.data.datasource

import br.ifsp.lembremed.medicationdetails.data.model.MedicationAlarm
import br.ifsp.lembremed.medicationdetails.data.model.MedicationDetail
import br.ifsp.lembremed.medicationdetails.data.model.MedicationSchedule
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Fonte de dados remota para detalhes de medicação
 * Responsável por interagir com o Firebase Firestore
 */
class MedicationDetailsRemoteDataSource(
    private val firestore: FirebaseFirestore
) {
    /**
     * Obtém detalhes de uma medicação específica
     */
    suspend fun getMedicationDetails(userId: String, medicationId: String): MedicationDetail {
        return withTimeout(10000) { // 10 segundos de timeout
            coroutineScope {
                // Executar as consultas em paralelo
                val medicationInfoDeferred = async {
                    firestore
                        .collection("medications")
                        .document(medicationId)
                        .get()
                        .await()
                }

                val stockInfoDeferred = async {
                    firestore
                        .collection("users")
                        .document(userId)
                        .collection("medications")
                        .document(medicationId)
                        .get()
                        .await()
                }

                val alarmsDeferred = async {
                    // Buscar na coleção de alarmes do medicamento
                    firestore
                        .collection("users")
                        .document(userId)
                        .collection("medications")
                        .document(medicationId)
                        .collection("alarms")
                        .get()
                        .await()
                }

                // Aguardar os resultados
                val medicationDoc = medicationInfoDeferred.await()
                val stockDoc = stockInfoDeferred.await()
                val alarmsSnapshot = alarmsDeferred.await()

                // Processar os resultados
                val medicationName = medicationDoc.getString("name") ?: ""

                // Extrair a quantidade do estoque do mapa stockReminder
                val stockReminder = if (stockDoc.exists()) {
                    stockDoc.get("stockReminder") as? Map<*, *>
                } else null

                val stockQuantity = (stockReminder?.get("quantity") as? Long)?.toInt() ?: 0
                val threshold = (stockReminder?.get("threshold") as? Long)?.toInt() ?: 0

                val recommendations =
                    stockDoc.getString("recommendations") ?: "Visualizar programação da medicação"

                val schedules = alarmsSnapshot.documents.map { doc ->
                    val hour = doc.getLong("hour")?.toInt() ?: 0
                    val minute = doc.getLong("minute")?.toInt() ?: 0
                    val isAM = doc.getBoolean("am") ?: true
                    val days = doc.getString("days")?.split(",") ?: listOf()
                    val dose = doc.getLong("dose")?.toInt() ?: 1

                    val formattedHour = String.format("%02d:%02d", hour, minute)
                    val period = if (isAM) "AM" else "PM"
                    val timeFormatted = "$formattedHour $period"

                    MedicationSchedule(
                        time = timeFormatted,
                        frequency = "A cada ${days.size} dias - ${days.joinToString(", ")}",
                        duration = "Por ${days.size} dias",
                        dosage = dose
                    )
                }

                // Verificar se os alarmes estão ativados
                val alarmsEnabled = true // Por padrão, consideramos que estão ativados

                MedicationDetail(
                    id = medicationId,
                    name = medicationName,
                    recommendations = recommendations,
                    stockQuantity = stockQuantity,
                    threshold = threshold,
                    schedules = schedules,
                    alarmsEnabled = alarmsEnabled
                )
            }
        }
    }

    /**
     * Deleta uma medicação e todos os seus dados relacionados
     */
    suspend fun deleteMedication(userId: String, medicationId: String): Boolean {
        return withTimeoutOrNull(8000) {
            try {
                coroutineScope {
                    val alarmsSnapshot = async {
                        firestore
                            .collection("users")
                            .document(userId)
                            .collection("medications")
                            .document(medicationId)
                            .collection("alarms")
                            .get()
                            .await()
                    }.await()

                    val deleteAlarmTasks = alarmsSnapshot.documents.map { alarmDoc ->
                        async {
                            alarmDoc.reference.delete().await()
                        }
                    }

                    deleteAlarmTasks.forEach { it.await() }

                    val deleteMedicationTask = async {
                        firestore
                            .collection("users")
                            .document(userId)
                            .collection("medications")
                            .document(medicationId)
                            .delete()
                            .await()
                    }

                    val compartmentDocsDeferred = async {
                        firestore
                            .collection("users")
                            .document(userId)
                            .collection("medicationCompartmentAssignments")
                            .whereEqualTo("medicationId", medicationId)
                            .get()
                            .await()
                    }

                    val deleteStockDeferred = async {
                        firestore
                            .collection("users")
                            .document(userId)
                            .collection("medicationStockReminders")
                            .document(medicationId)
                            .delete()
                            .await()
                    }

                    val compartmentDocs = compartmentDocsDeferred.await()

                    val deleteCompartmentTasks = compartmentDocs.documents.map { doc ->
                        async { doc.reference.delete().await() }
                    }

                    deleteCompartmentTasks.forEach { it.await() }
                    deleteStockDeferred.await()
                    deleteMedicationTask.await()
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        } ?: false
    }

    /**
     * Obtém os alarmes de um medicamento específico
     */
    suspend fun getMedicationAlarms(userId: String, medicationId: String): List<MedicationAlarm> {
        return withTimeoutOrNull(5000) {
            try {
                val alarmsSnapshot = firestore
                    .collection("users")
                    .document(userId)
                    .collection("medications")
                    .whereEqualTo("medicationId", medicationId)
                    .get()
                    .await()

                if (alarmsSnapshot.documents.isEmpty()) {
                    emptyList()
                } else {
                    alarmsSnapshot.documents.mapNotNull { doc ->
                        try {
                            MedicationAlarm(
                                id = doc.id,
                                medicationId = medicationId,
                                userId = userId,
                                hour = doc.getLong("hour")?.toInt() ?: 0,
                                minute = doc.getLong("minute")?.toInt() ?: 0,
                                am = doc.getBoolean("am") ?: true,
                                days = doc.getString("days") ?: "",
                                dose = doc.getLong("dose")?.toInt() ?: 1
                            )
                        } catch (_: Exception) {
                            null
                        }
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        } ?: emptyList()
    }

    /**
     * Atualiza todos os dados de uma medicação em uma única operação
     */
    suspend fun updateMedicationAllData(
        userId: String,
        medicationId: String,
        hour: Int?,
        minute: Int?,
        isAm: Boolean?,
        dose: Int?,
        weekdays: List<String>?,
        stockQuantity: Int? = null,
        stockThreshold: Int? = null
    ): Boolean {
        return withTimeoutOrNull(8000) {
            try {
                val updates = mutableMapOf<String, Any?>()

                hour?.let { updates["hour"] = it }
                minute?.let { updates["minute"] = it }
                isAm?.let { updates["am"] = it }
                dose?.let { updates["dose"] = it }
                weekdays?.let { updates["days"] = it.joinToString(",") }

                // Atualizar dados de horário e dosagem na subcoleção de alarmes
                val alarmsUpdateTask = async {
                    // Buscar todos os alarmes do medicamento
                    val alarmsSnapshot = firestore
                        .collection("users")
                        .document(userId)
                        .collection("medications")
                        .document(medicationId)
                        .collection("alarms")
                        .get()
                        .await()

                    // Atualizar cada alarme individualmente
                    alarmsSnapshot.documents.forEach { doc ->
                        doc.reference.update(updates).await()
                    }
                }

                // Atualizar dados de estoque, se fornecidos
                val stockUpdateTask = async {
                    if (stockQuantity != null || stockThreshold != null) {
                        val medicationRef = firestore
                            .collection("users")
                            .document(userId)
                            .collection("medications")
                            .document(medicationId)

                        val docSnapshot = medicationRef.get().await()

                        if (docSnapshot.exists()) {
                            val stockUpdates = mutableMapOf<String, Any>()

                            // Recuperar o mapa de estoque atual ou criar um novo
                            val currentStockReminder = docSnapshot.get("stockReminder") as? Map<String, Any> ?: hashMapOf()

                            // Criar um mapa mutável a partir do atual
                            val updatedStockReminder = currentStockReminder.toMutableMap()

                            // Atualizar apenas os campos fornecidos
                            stockQuantity?.let { updatedStockReminder["quantity"] = it }
                            stockThreshold?.let { updatedStockReminder["threshold"] = it }

                            // Adicionar o mapa atualizado ao conjunto de atualizações
                            stockUpdates["stockReminder"] = updatedStockReminder

                            // Aplicar as atualizações
                            medicationRef.update(stockUpdates).await()
                        }
                    }
                }

                // Aguardar a conclusão de todas as atualizações
                alarmsUpdateTask.await()
                stockUpdateTask.await()

                true
            } catch (e: Exception) {
                e.printStackTrace() // Adicionar log para facilitar a depuração
                false
            }
        } ?: false
    }
}
