package br.ifsp.lembremed.medicationsearch.data.datasource

import br.ifsp.lembred.core.database.entities.MedicationAlarmEntity
import br.ifsp.lembred.core.database.entities.MedicationCompartmentAssignmentEntity
import br.ifsp.lembred.core.database.entities.MedicationStockReminderEntity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MedicationRemoteDataSource(
    private val firestore: FirebaseFirestore
) {
    suspend fun sendMedicationData(
        userId: String,
        medicationId: String,
        alarms: List<MedicationAlarmEntity>,
        compartment: MedicationCompartmentAssignmentEntity,
        stockReminder: MedicationStockReminderEntity
    ): List<String> {
        val medRef = firestore.collection("users")
            .document(userId)
            .collection("medications")
            .document(medicationId)
        medRef.set(
            mapOf(
                "compartment" to compartment,
                "stockReminder" to stockReminder
            )
        ).await()

        val alarmIds = mutableListOf<String>()
        medRef.collection("alarms")
            .apply {
                alarms.forEach { alarm ->
                    val docRef = add(alarm).await()
                    alarmIds.add(docRef.id)
                }
            }

        return alarmIds
    }

    suspend fun createMedicationHistoryForToday(
        userId: String,
        medicationId: String,
        alarmId: String,
        scheduledTime: String
    ) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = dateFormat.format(Date())

        // Criar um documento único para cada combinação de data e alarmId
        val historyRef = firestore.collection("users")
            .document(userId)
            .collection("medications")
            .document(medicationId)
            .collection("history")
            .document("${today}_${alarmId}")  // ID único: data + alarmId

        val historyData = mapOf(
            "alarmId" to alarmId,
            "createdAt" to Timestamp(Date()),
            "date" to today,
            "scheduledTime" to scheduledTime,
            "status" to "Missed",
            "takenTime" to null
        )

        historyRef.set(historyData).await()
    }

    suspend fun createMedicationHistoryFromStartDate(
        userId: String,
        medicationId: String,
        alarmId: String,
        scheduledTime: String,
        startDateMillis: Long,
        daysOfWeek: List<String>
    ) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val startDate = Date(startDateMillis)
        val today = Date()

        // Calcular todos os dias desde a data de início até hoje
        val calendar = java.util.Calendar.getInstance()
        calendar.time = startDate
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)

        val todayCalendar = java.util.Calendar.getInstance()
        todayCalendar.time = today
        todayCalendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        todayCalendar.set(java.util.Calendar.MINUTE, 0)
        todayCalendar.set(java.util.Calendar.SECOND, 0)
        todayCalendar.set(java.util.Calendar.MILLISECOND, 0)

        // Iterar por cada dia desde startDate até hoje
        while (calendar.timeInMillis <= todayCalendar.timeInMillis) {
            val dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)
            val dayName = when (dayOfWeek) {
                java.util.Calendar.SUNDAY -> "domingo"
                java.util.Calendar.MONDAY -> "segunda"
                java.util.Calendar.TUESDAY -> "terça"
                java.util.Calendar.WEDNESDAY -> "quarta"
                java.util.Calendar.THURSDAY -> "quinta"
                java.util.Calendar.FRIDAY -> "sexta"
                java.util.Calendar.SATURDAY -> "sábado"
                else -> ""
            }

            // Verificar se o alarme está configurado para este dia da semana
            val shouldCreateForThisDay = daysOfWeek.any { day ->
                day.lowercase().contains(dayName)
            }

            if (shouldCreateForThisDay) {
                val dateStr = dateFormat.format(calendar.time)
                val historyRef = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .document(medicationId)
                    .collection("history")
                    .document("${dateStr}_${alarmId}")

                val historyData = mapOf(
                    "alarmId" to alarmId,
                    "createdAt" to Timestamp(Date()),
                    "date" to dateStr,
                    "scheduledTime" to scheduledTime,
                    "status" to "Missed",
                    "takenTime" to null
                )

                historyRef.set(historyData).await()
            }

            // Avançar para o próximo dia
            calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
        }
    }
}
