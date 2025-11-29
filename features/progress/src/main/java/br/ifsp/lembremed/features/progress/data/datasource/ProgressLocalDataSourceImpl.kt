package br.ifsp.lembremed.features.progress.data.datasource

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembred.core.database.AppDatabase
import br.ifsp.lembred.core.database.entities.MedicationHistoryEntity
import br.ifsp.lembremed.features.progress.domain.model.DayStatus
import br.ifsp.lembremed.features.progress.domain.model.MedicationProgress
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
class ProgressLocalDataSourceImpl(
    private val database: AppDatabase,
    private val auth: FirebaseAuth
) : ProgressLocalDataSource {

    override suspend fun getProgressFromLocal(): Flow<List<MedicationProgress>> = flow {
        val userId = auth.currentUser?.uid ?: ""

        if (userId.isEmpty()) {
            android.util.Log.w("ProgressLocalDS", "UserId vazio - usuário não autenticado")
            emit(emptyList())
            return@flow
        }

        try {
            // Gerar os últimos 7 dias
            val today = LocalDate.now()
            val lastSevenDays = (6 downTo 0).map { daysAgo ->
                today.minusDays(daysAgo.toLong())
            }

            // Criar flows para observar o histórico de cada data
            val historyFlows = lastSevenDays.map { date ->
                database.medicationHistoryDao()
                    .getMedicationHistoryByDate(date.format(DateTimeFormatter.ISO_DATE))
            }

            // Combinar todos os flows de histórico
            combine(historyFlows) { historyArrays ->
                android.util.Log.d("ProgressLocalDS", "Histórico atualizado - reconstruindo lista de progresso")

                // Buscar medicamentos a cada atualização
                val medications = database.medicationDao().getMedicationsByUserId(userId)

                if (medications.isEmpty()) {
                    return@combine emptyList()
                }

                val progressList = mutableListOf<MedicationProgress>()

                for (medicationEntity in medications) {
                    val alarms = database.medicationAlarmDao().getAlarmsByMedication(medicationEntity.id)

                    if (alarms.isEmpty()) continue

                    // Extrair os horários dos alarmes
                    val times = alarms.map { alarm ->
                        val formattedHour = if (alarm.isAM) {
                            if (alarm.hour == 12) 0 else alarm.hour
                        } else {
                            if (alarm.hour == 12) 12 else alarm.hour + 12
                        }
                        String.format(Locale.getDefault(), "%02d:%02d", formattedHour, alarm.minute)
                    }.distinct().sorted()

                    // Buscar o histórico dos últimos 7 dias do banco local
                    val dailyHistory = mutableMapOf<String, MutableList<DayStatus>>()

                    lastSevenDays.forEachIndexed { index, date ->
                        val dateString = date.format(DateTimeFormatter.ISO_DATE)
                        dailyHistory[dateString] = mutableListOf()

                        // Criar mapa de alarmId -> horário dos alarmes atuais
                        val alarmIdToTimeMap = alarms.associate { alarm ->
                            val formattedHour = if (alarm.isAM) {
                                if (alarm.hour == 12) 0 else alarm.hour
                            } else {
                                if (alarm.hour == 12) 12 else alarm.hour + 12
                            }
                            val timeString = String.format(Locale.getDefault(), "%02d:%02d", formattedHour, alarm.minute)

                            // Usar firebaseAlarmId se disponível, senão usar o ID local
                            val alarmId = alarm.firebaseAlarmId ?: alarm.id.toString()
                            alarmId to timeString
                        }

                        // Pegar histórico do array combinado
                        val historyForDate = historyArrays[index]
                            .filter { it.medicationId == medicationEntity.id }

                        historyForDate.forEach { history ->
                            // Buscar o horário APENAS usando o alarmId (ignorar scheduledTime)
                            val time = alarmIdToTimeMap[history.alarmId]

                            if (time != null) {
                                dailyHistory[dateString]?.add(
                                    DayStatus(
                                        time = time,
                                        status = history.status,
                                        alarmId = history.alarmId
                                    )
                                )
                            }
                        }

                        // Se não tiver histórico, preencher com base nos alarmes configurados
                        if (dailyHistory[dateString]?.isEmpty() == true) {
                            alarms.forEach { alarm ->
                                val formattedHour = if (alarm.isAM) {
                                    if (alarm.hour == 12) 0 else alarm.hour
                                } else {
                                    if (alarm.hour == 12) 12 else alarm.hour + 12
                                }
                                val timeString = String.format(Locale.getDefault(), "%02d:%02d", formattedHour, alarm.minute)

                                // Verificar se deveria tomar medicamento nesse dia
                                if (shouldTakeMedicationOnDay(alarm.days, date)) {
                                    val status = if (date.isBefore(today)) {
                                        "Missed"
                                    } else if (date.isEqual(today)) {
                                        val currentTime = java.time.LocalTime.now()
                                        val medicationTime = java.time.LocalTime.of(formattedHour, alarm.minute)
                                        if (currentTime.isAfter(medicationTime)) "Missed" else "Pending"
                                    } else {
                                        "Pending"
                                    }

                                    val alarmId = alarm.firebaseAlarmId ?: alarm.id.toString()

                                    dailyHistory[dateString]?.add(
                                        DayStatus(
                                            time = timeString,
                                            status = status,
                                            alarmId = alarmId
                                        )
                                    )
                                }
                            }
                        }
                    }

                    progressList.add(
                        MedicationProgress(
                            medicationId = medicationEntity.id,
                            medicationName = medicationEntity.name,
                            medicationTimes = times,
                            compartmentId = medicationEntity.compartmentId,
                            dailyHistory = dailyHistory
                        )
                    )
                }

                progressList
            }.collect { progressList ->
                android.util.Log.d("ProgressLocalDS", "Emitindo ${progressList.size} medicamentos com progresso")
                emit(progressList)
            }
        } catch (e: Exception) {
            android.util.Log.e("ProgressLocalDS", "Erro ao carregar progresso local", e)
            emit(emptyList())
        }
    }.flowOn(Dispatchers.IO)

    private fun shouldTakeMedicationOnDay(daysString: String, date: LocalDate): Boolean {
        if (daysString.contains("Todos os dias", ignoreCase = true)) {
            return true
        }

        val normalizedDay = when (date.dayOfWeek.name.uppercase()) {
            "MONDAY" -> "segunda"
            "TUESDAY" -> "terça"
            "WEDNESDAY" -> "quarta"
            "THURSDAY" -> "quinta"
            "FRIDAY" -> "sexta"
            "SATURDAY" -> "sábado"
            "SUNDAY" -> "domingo"
            else -> date.dayOfWeek.name.lowercase()
        }

        val normalizedDaysString = daysString
            .replace("Todo ", "", ignoreCase = true)
            .replace("Toda ", "", ignoreCase = true)
            .lowercase()

        val days = normalizedDaysString.split(",").map { it.trim() }
        return days.any { day ->
            day.contains(normalizedDay)
        }
    }

    override suspend fun saveProgressDataFromFirebase(
        medicationDocs: List<Map<String, Any>>,
        medicationNames: Map<String, String>,
        historyDataByMedication: Map<String, List<Map<String, Any>>>
    ) {
        withContext(Dispatchers.IO) {
            val userId = auth.currentUser?.uid ?: return@withContext

            try {
                val historyEntities = mutableListOf<MedicationHistoryEntity>()

                for ((medicationId, historyList) in historyDataByMedication) {
                    // Buscar os alarmes deste medicamento para obter os horários corretos
                    val alarms = database.medicationAlarmDao().getAlarmsByMedication(medicationId)

                    // Criar mapa de alarmId -> horário correto do alarme
                    val alarmIdToTimeMap = alarms.associate { alarm ->
                        val formattedHour = if (alarm.isAM) {
                            if (alarm.hour == 12) 0 else alarm.hour
                        } else {
                            if (alarm.hour == 12) 12 else alarm.hour + 12
                        }
                        val timeString = String.format(Locale.getDefault(), "%02d:%02d", formattedHour, alarm.minute)

                        val alarmId = alarm.firebaseAlarmId ?: alarm.id.toString()
                        alarmId to timeString
                    }

                    for (history in historyList) {
                        val dateRaw = history["date"] as? String ?: continue
                        val date = if (dateRaw.contains("_")) {
                            dateRaw.substringBefore("_")
                        } else {
                            dateRaw
                        }
                        val alarmId = history["alarmId"] as? String ?: continue
                        val status = history["status"] as? String ?: "Pending"

                        // Buscar o horário correto do alarme usando o alarmId
                        val correctScheduledTime = alarmIdToTimeMap[alarmId]

                        // Se não encontrar o horário correto, pular este registro
                        if (correctScheduledTime == null) {
                            android.util.Log.w("ProgressLocalDS", "AlarmId $alarmId não encontrado nos alarmes do medicamento $medicationId - pulando histórico")
                            continue
                        }

                        val takenTime = try {
                            val takenTimeTimestamp = history["takenTime"] as? com.google.firebase.Timestamp
                            takenTimeTimestamp?.toDate()?.let { dateTime ->
                                java.time.LocalDateTime.ofInstant(
                                    dateTime.toInstant(),
                                    java.time.ZoneId.systemDefault()
                                )
                            }
                        } catch (_: Exception) {
                            null
                        }

                        val createdAt = try {
                            val createdAtTimestamp = history["createdAt"] as? com.google.firebase.Timestamp
                            createdAtTimestamp?.toDate()?.let { dateTime ->
                                java.time.LocalDateTime.ofInstant(
                                    dateTime.toInstant(),
                                    java.time.ZoneId.systemDefault()
                                )
                            } ?: java.time.LocalDateTime.now()
                        } catch (_: Exception) {
                            java.time.LocalDateTime.now()
                        }

                        val historyEntity = MedicationHistoryEntity(
                            medicationId = medicationId,
                            date = date,
                            alarmId = alarmId,
                            status = status,
                            scheduledTime = correctScheduledTime,
                            takenTime = takenTime,
                            createdAt = createdAt,
                            userId = userId
                        )
                        historyEntities.add(historyEntity)
                    }
                }

                if (historyEntities.isNotEmpty()) {
                    database.medicationHistoryDao().insertAllHistory(historyEntities)
                    android.util.Log.d("ProgressLocalDS", "Salvos ${historyEntities.size} registros de histórico no Room")
                }
            } catch (e: Exception) {
                android.util.Log.e("ProgressLocalDS", "Erro ao salvar dados de progresso", e)
            }
        }
    }
}
