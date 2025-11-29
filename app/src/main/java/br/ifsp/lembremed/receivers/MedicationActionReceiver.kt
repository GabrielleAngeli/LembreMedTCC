package br.ifsp.lembremed.receivers

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.google.firebase.firestore.FirebaseFirestore
import java.time.LocalDate
import java.time.LocalDateTime

class MedicationActionReceiver : BroadcastReceiver() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val medicationId = intent.getStringExtra("medicationId") ?: ""
        val medicationName = intent.getStringExtra("medicationName") ?: ""
        val userId = intent.getStringExtra("userId") ?: ""
        val dose = intent.getIntExtra("dose", 1)
        val alarmId = intent.getStringExtra("alarmId") ?: medicationId
        val scheduledTime = intent.getStringExtra("scheduledTime") ?: ""

        when (action) {
            "MEDICATION_TAKEN" -> {
                registerMedicationTaken(userId, medicationId, medicationName, dose, alarmId, scheduledTime)
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(medicationId.hashCode())
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun registerMedicationTaken(
        userId: String,
        medicationId: String,
        medicationName: String,
        dose: Int,
        alarmId: String,
        scheduledTime: String
    ) {
        android.util.Log.d("MedicationAction", "Registrando medicamento como tomado no Firebase...")
        android.util.Log.d("MedicationAction", "UserId: $userId, MedicationId: $medicationId, AlarmId: $alarmId")

        val firestore = FirebaseFirestore.getInstance()
        val timestamp = System.currentTimeMillis()
        val today = LocalDate.now()
        val takenTime = LocalDateTime.now()

        // Usar formato data_alarmId para o documento de histórico
        val dateString = today.toString()
        val historyDocId = "${dateString}_${alarmId}"

        android.util.Log.d("MedicationAction", "HistoryDocId: $historyDocId")

        // Converter takenTime para Timestamp usando o fuso horário local
        val takenTimeTimestamp = com.google.firebase.Timestamp(
            java.util.Date(takenTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli())
        )

        firestore.collection("users")
            .document(userId)
            .collection("medications")
            .document(medicationId)
            .collection("history")
            .document(historyDocId)
            .set(
                mapOf(
                    "alarmId" to alarmId,
                    "timestamp" to timestamp,
                    "medicationName" to medicationName,
                    "dose" to dose,
                    "status" to "Taken",
                    "takenTime" to takenTimeTimestamp,
                    "date" to historyDocId,
                    "scheduledTime" to scheduledTime,
                    "createdAt" to com.google.firebase.Timestamp.now()
                )
            )
            .addOnSuccessListener {
                android.util.Log.d("MedicationAction", "✅ Medicamento $medicationName (alarmId: $alarmId) registrado como tomado com sucesso!")
            }
            .addOnFailureListener { e ->
                android.util.Log.e("MedicationAction", "❌ Erro ao registrar medicação tomada: ${e.message}", e)
            }

        // Atualizar quantidade de estoque
        firestore.collection("users")
            .document(userId)
            .collection("medications")
            .document(medicationId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val stockReminder = doc.get("stockReminder") as? Map<String, Any>
                    if (stockReminder != null && stockReminder.containsKey("quantity")) {
                        val currentQuantity = (stockReminder["quantity"] as? Number)?.toInt() ?: 0
                        val newQuantity = maxOf(0, currentQuantity - dose)

                        firestore.collection("users")
                            .document(userId)
                            .collection("medications")
                            .document(medicationId)
                            .update("stockReminder.quantity", newQuantity)
                    }
                }
            }
    }
}
