package br.ifsp.lembremed.dispenserconfig.domain.repository

import br.ifsp.lembremed.dispenserconfig.data.model.MedicationSchedule
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Locale

class MedicationRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    suspend fun getMedicationsForSync(): Result<List<MedicationSchedule>> {
        return try {
            val userId = auth.currentUser?.uid
                ?: return Result.failure(Exception("Usuário não autenticado"))

            android.util.Log.d("MedicationRepository", "Buscando assistidos do cuidador: $userId")

            // Buscar todos os assistidos do cuidador atual
            val assistedUsersSnapshot = firestore
                .collection("users")
                .whereEqualTo("caregiverId", userId)
                .whereEqualTo("isCaregiver", false)
                .get()
                .await()

            if (assistedUsersSnapshot.isEmpty) {
                android.util.Log.w("MedicationRepository", "Nenhum assistido encontrado para o cuidador")
                return Result.failure(Exception("Nenhum assistido cadastrado"))
            }

            val medicationSchedules = mutableListOf<MedicationSchedule>()

            // Para cada assistido, buscar seus medicamentos
            for (assistedDoc in assistedUsersSnapshot.documents) {
                val assistedId = assistedDoc.id
                val assistedName = assistedDoc.getString("name") ?: "Assistido"

                android.util.Log.d("MedicationRepository", "Buscando medicamentos do assistido: $assistedName ($assistedId)")

                // Buscar todos os medicamentos do assistido
                val medicationsSnapshot = firestore
                    .collection("users")
                    .document(assistedId)
                    .collection("medications")
                    .get()
                    .await()

                for (medicationDoc in medicationsSnapshot.documents) {
                    val medicationId = medicationDoc.id
                    val medicationData = medicationDoc.data ?: continue

                    // Obter dados do compartimento
                    val compartment = medicationData["compartment"] as? Map<*, *>
                    val compartmentId = compartment?.get("compartmentId")?.toString()?.toIntOrNull() ?: continue
                    val medicationRefId = compartment["medicationId"]?.toString() ?: continue

                    android.util.Log.d("MedicationRepository",
                        "Processando medicamento: $medicationId, compartimento: $compartmentId, medicationRefId: $medicationRefId para assistido: $assistedName")

                    // Buscar alarmes do medicamento
                    val alarmsSnapshot = firestore
                        .collection("users")
                        .document(assistedId)
                        .collection("medications")
                        .document(medicationId)
                        .collection("alarms")
                        .get()
                        .await()

                    if (alarmsSnapshot.isEmpty) {
                        android.util.Log.w("MedicationRepository",
                            "Nenhum alarme encontrado para medicamento $medicationId do assistido $assistedName")
                        continue
                    }

                    // Buscar nome do medicamento na coleção /medications
                    val medicationNameDoc = firestore
                        .collection("medications")
                        .document(medicationRefId)
                        .get()
                        .await()

                    val medicationName = medicationNameDoc.getString("name") ?: "Medicamento $compartmentId"

                    android.util.Log.d("MedicationRepository",
                        "Nome do medicamento obtido: $medicationName (ID: $medicationRefId)")

                    // Processar cada alarme
                    for (alarmDoc in alarmsSnapshot.documents) {
                        val alarmData = alarmDoc.data ?: continue

                        val hour = (alarmData["hour"] as? Long)?.toInt() ?: 0
                        val minute = (alarmData["minute"] as? Long)?.toInt() ?: 0
                        val isAM = alarmData["am"] as? Boolean ?: false
                        val dose = (alarmData["dose"] as? Long)?.toInt() ?: 1
                        val daysString = alarmData["days"] as? String ?: ""

                        // Converter hora para formato 24h
                        val hour24 = if (isAM) {
                            if (hour == 12) 0 else hour
                        } else {
                            if (hour == 12) 12 else hour + 12
                        }

                        val scheduledTime = String.format(Locale.US, "%02d:%02d", hour24, minute)

                        // Processar dias da semana
                        val days = parseDays(daysString)

                        android.util.Log.d("MedicationRepository",
                            "Alarme processado: $scheduledTime, dias: $days, dose: $dose para assistido: $assistedName")

                        // Criar schedule para cada combinação única de medicamento/compartimento/assistido
                        val existingSchedule = medicationSchedules.find {
                            it.compartmentNumber == compartmentId && it.assistedId == assistedId
                        }

                        if (existingSchedule != null) {
                            // Adicionar horário ao schedule existente
                            val updatedSchedule = existingSchedule.copy(
                                scheduledTimes = existingSchedule.scheduledTimes + scheduledTime
                            )
                            medicationSchedules.remove(existingSchedule)
                            medicationSchedules.add(updatedSchedule)
                        } else {
                            // Criar novo schedule
                            medicationSchedules.add(
                                MedicationSchedule(
                                    compartmentNumber = compartmentId,
                                    medicationName = medicationName,
                                    scheduledTimes = listOf(scheduledTime),
                                    days = days,
                                    dose = "${dose}x",
                                    assistedName = assistedName,
                                    assistedId = assistedId
                                )
                            )
                        }
                    }
                }
            }

            android.util.Log.d("MedicationRepository",
                "Total de schedules criados: ${medicationSchedules.size} para ${assistedUsersSnapshot.size()} assistidos")

            if (medicationSchedules.isEmpty()) {
                Result.failure(Exception("Nenhum medicamento com alarmes configurados encontrado"))
            } else {
                // Ordenar por assistido e depois por compartimento
                Result.success(medicationSchedules.sortedWith(compareBy({ it.assistedName }, { it.compartmentNumber })))
            }

        } catch (e: Exception) {
            android.util.Log.e("MedicationRepository", "Erro ao buscar medicamentos: ${e.message}", e)
            Result.failure(e)
        }
    }

    private fun parseDays(daysString: String): List<String> {
        // Converter "Todo sábado,Todo domingo" para ["Sábado", "Domingo"]
        return daysString
            .split(",")
            .map { it.trim() }
            .map { day ->
                day.replace("Todo ", "")
                    .replace("Toda ", "")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
            .filter { it.isNotEmpty() }
    }
}
