package br.ifsp.lembremed.features.assistedhome.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneOffset
import org.threeten.bp.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

/**
 * Repositório responsável por armazenar e consultar o histórico de medicamentos tomados
 */
class MedicationHistoryRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    /**
     * Atualiza o status de um medicamento específico no histórico do Firebase
     */
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun updateMedicationStatus(
        medicationId: String,
        date: LocalDate,
        status: String,
        takenTime: LocalDateTime? = null,
        alarmId: String? = null,
        dose: Int = 1
    ): Boolean {
        val userId = auth.currentUser?.uid ?: return false
        val dateString = date.format(DateTimeFormatter.ISO_DATE)

        try {
            val takenTimeValue = takenTime?.let {
                com.google.firebase.Timestamp(
                    Date(it.atZone(ZoneOffset.UTC).toInstant().toEpochMilli())
                )
            }

            val idToUse = medicationId

            // Usar o formato data_alarmId para o documento de histórico
            val historyDocId = if (alarmId != null) {
                "${dateString}_${alarmId}"
            } else {
                dateString
            }

            val historyDocRef = firestore.collection("users")
                .document(userId)
                .collection("medications")
                .document(idToUse)
                .collection("history")
                .document(historyDocId)

            val docSnapshot = historyDocRef.get().await()

            if (docSnapshot.exists()) {
                val updateData = hashMapOf<String, Any?>(
                    "status" to status,
                    "takenTime" to takenTimeValue
                )

                historyDocRef.update(updateData).await()

                // Update stock quantity if status is "Taken"
                if (status == "Taken") {
                    updateMedicationStock(userId, idToUse, dose)
                }

                return true
            } else {
                val currentTime = com.google.firebase.Timestamp.now()

                val historyData = hashMapOf(
                    "alarmId" to (alarmId ?: medicationId),
                    "createdAt" to currentTime,
                    "date" to historyDocId,  // Usar historyDocId que já está no formato "data_alarmId"
                    "scheduledTime" to formatTimeFromDate(date, takenTime),
                    "status" to status,
                    "takenTime" to takenTimeValue
                )

                historyDocRef.set(historyData).await()

                // Update stock quantity if status is "Taken"
                if (status == "Taken") {
                    updateMedicationStock(userId, idToUse, dose)
                }

                return true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    /**
     * Formata a hora a partir de uma data
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun formatTimeFromDate(date: LocalDate, dateTime: LocalDateTime?): String {
        return dateTime?.let {
            String.format(Locale.getDefault(), "%02d:%02d", it.hour, it.minute)
        }
        ?: "12:00"
    }

    /**
     * Atualiza a quantidade de estoque de um medicamento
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

                    // Update only the quantity field in stockReminder
                    medicationRef.update("stockReminder.quantity", newQuantity).await()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

/**
 * Converte String de hora (HH:MM) para LocalTime
 */
@RequiresApi(Build.VERSION_CODES.O)
private fun String.toLocalTime() = org.threeten.bp.LocalTime.parse(
    this,
    org.threeten.bp.format.DateTimeFormatter.ofPattern("HH:mm")
)
