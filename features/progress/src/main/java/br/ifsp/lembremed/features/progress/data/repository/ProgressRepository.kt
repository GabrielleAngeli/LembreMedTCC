package br.ifsp.lembremed.features.progress.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembremed.features.progress.data.datasource.ProgressFirebaseDataSource
import br.ifsp.lembremed.features.progress.data.datasource.ProgressLocalDataSource
import br.ifsp.lembremed.features.progress.domain.model.MedicationProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ProgressRepository(
    private val firebaseDataSource: ProgressFirebaseDataSource,
    private val localDataSource: ProgressLocalDataSource,
    private val database: br.ifsp.lembred.core.database.AppDatabase,
    private val auth: com.google.firebase.auth.FirebaseAuth
) {
    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMedicationsWithAlarms(): Flow<List<MedicationProgress>> {
        // Verificar se o banco local está vazio (executar em IO thread)
        val isFirstLoad = withContext(Dispatchers.IO) {
            val userId = auth.currentUser?.uid ?: ""
            val localMedications = database.medicationDao().getAllMedicationsSync(userId)
            localMedications.isEmpty()
        }


        if (isFirstLoad) {
            // Se o banco está vazio, sincronizar ANTES de retornar o Flow (síncrono)
            withContext(Dispatchers.IO) {
                try {
                    android.util.Log.d("ProgressRepository", "Primeira carga - sincronizando dados do Firebase")

                    val rawData = firebaseDataSource.getMedicationsRawData()
                    val medicationDocs = rawData.first
                    val medicationNames = rawData.second

                    if (medicationDocs.isNotEmpty()) {
                        // Gerar os últimos 7 dias
                        val today = LocalDate.now()
                        val lastSevenDays = (6 downTo 0).map { daysAgo ->
                            today.minusDays(daysAgo.toLong())
                                .format(DateTimeFormatter.ISO_DATE)
                        }

                        // Extrair IDs de medicamentos
                        val medicationIds = medicationDocs.mapNotNull { doc ->
                            val compartment = doc["compartment"] as? Map<*, *>
                            compartment?.get("medicationId") as? String
                        }.distinct()

                        // Buscar histórico dos últimos 7 dias
                        val historyData = firebaseDataSource.getMedicationHistoryForDates(
                            medicationIds = medicationIds,
                            dates = lastSevenDays
                        )

                        // Salvar dados localmente
                        localDataSource.saveProgressDataFromFirebase(
                            medicationDocs = medicationDocs,
                            medicationNames = medicationNames,
                            historyDataByMedication = historyData
                        )

                        android.util.Log.d("ProgressRepository", "Primeira sincronização concluída")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ProgressRepository", "Erro na primeira sincronização", e)
                }
            }
        } else {
            // Se já tem dados locais, sincronizar em segundo plano (assíncrono)
            backgroundScope.launch {
                try {
                    android.util.Log.d("ProgressRepository", "Sincronização em segundo plano")

                    val rawData = firebaseDataSource.getMedicationsRawData()
                    val medicationDocs = rawData.first
                    val medicationNames = rawData.second

                    if (medicationDocs.isNotEmpty()) {
                        val today = LocalDate.now()
                        val lastSevenDays = (6 downTo 0).map { daysAgo ->
                            today.minusDays(daysAgo.toLong())
                                .format(DateTimeFormatter.ISO_DATE)
                        }

                        val medicationIds = medicationDocs.mapNotNull { doc ->
                            val compartment = doc["compartment"] as? Map<*, *>
                            compartment?.get("medicationId") as? String
                        }.distinct()

                        val historyData = firebaseDataSource.getMedicationHistoryForDates(
                            medicationIds = medicationIds,
                            dates = lastSevenDays
                        )

                        localDataSource.saveProgressDataFromFirebase(
                            medicationDocs = medicationDocs,
                            medicationNames = medicationNames,
                            historyDataByMedication = historyData
                        )

                        android.util.Log.d("ProgressRepository", "Sincronização em segundo plano concluída")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ProgressRepository", "Erro na sincronização em segundo plano", e)
                }
            }
        }

        return localDataSource.getProgressFromLocal()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getMedicationsForAssisted(assistedId: String): Flow<List<MedicationProgress>> {
        return kotlinx.coroutines.flow.flow {
            try {
                // Buscar dados direto do Firebase (modo cuidador)
                val rawData = firebaseDataSource.getMedicationsRawDataForUser(assistedId)
                val medicationDocs = rawData.first
                val medicationNames = rawData.second

                if (medicationDocs.isNotEmpty()) {
                    val medicationIds = medicationDocs.mapNotNull { doc ->
                        val compartment = doc["compartment"] as? Map<*, *>
                        compartment?.get("medicationId") as? String
                    }.distinct()

                    val historyData = firebaseDataSource.getAllMedicationHistoryForUser(
                        userId = assistedId,
                        medicationIds = medicationIds
                    )

                    historyData.forEach { (medId, dateMap) ->
                        android.util.Log.d("ProgressRepository", "- Medicamento $medId: ${dateMap.size} datas com histórico")
                        dateMap.forEach { (date, entries) ->
                            android.util.Log.d("ProgressRepository", "  - Data $date: ${entries.size} entradas")
                        }
                    }

                    val medications = processMedicationsData(medicationDocs, medicationNames, historyData)

                    emit(medications)
                } else {
                    emit(emptyList())
                }
            } catch (_: Exception) {
                emit(emptyList())
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun processMedicationsData(
        medicationDocs: List<Map<String, Any>>,
        medicationNames: Map<String, String>,
        historyData: Map<String, Map<String, List<Map<String, Any>>>>
    ): List<MedicationProgress> {
        // Gerar os últimos 7 dias
        val today = LocalDate.now()
        val lastSevenDays = (6 downTo 0).map { daysAgo ->
            today.minusDays(daysAgo.toLong())
        }

        return medicationDocs.mapNotNull { doc ->
            try {
                val compartment = doc["compartment"] as? Map<*, *>
                val medicationId = compartment?.get("medicationId") as? String ?: return@mapNotNull null
                val medicationName = medicationNames[medicationId] ?: medicationId
                val compartmentId = compartment["compartmentId"] as? String

                val alarms = doc["alarms"] as? List<*> ?: emptyList<Any>()

                // Criar mapa de alarmId -> horário formatado
                val alarmTimeMap = mutableMapOf<String, String>()
                val times = alarms.mapNotNull { alarm ->
                    val alarmMap = alarm as? Map<*, *> ?: return@mapNotNull null
                    val hour = (alarmMap["hour"] as? Number)?.toInt() ?: return@mapNotNull null
                    val minute = (alarmMap["minute"] as? Number)?.toInt() ?: return@mapNotNull null
                    val isAM = alarmMap["am"] as? Boolean ?: false

                    // CORREÇÃO: O ID do alarme vem do campo "id" do documento do Firestore
                    // que foi salvo quando os alarmes foram buscados
                    val id = alarmMap["id"] as? String ?: ""

                    val hour24 = if (isAM) {
                        if (hour == 12) 0 else hour
                    } else {
                        if (hour == 12) 12 else hour + 12
                    }

                    val timeString = String.format(java.util.Locale.getDefault(), "%02d:%02d", hour24, minute)

                    // Só adicionar ao mapa se o ID for válido
                    if (id.isNotEmpty()) {
                        alarmTimeMap[id] = timeString
                        android.util.Log.d("ProgressRepository", "  Alarme: id=$id -> horário=$timeString")
                    } else {
                        android.util.Log.w("ProgressRepository", "  Alarme sem ID encontrado! hour=$hour, minute=$minute")
                    }

                    timeString
                }.distinct().sorted()

                android.util.Log.d("ProgressRepository", "Horários dos alarmes FINAIS: ${times.joinToString()}")
                android.util.Log.d("ProgressRepository", "Mapa de alarmes: $alarmTimeMap")

                // Processar histórico usando alarmId para buscar o horário
                val allHistory = historyData[medicationId] ?: emptyMap()
                val dailyHistory = mutableMapOf<String, MutableList<br.ifsp.lembremed.features.progress.domain.model.DayStatus>>()

                android.util.Log.d("ProgressRepository", "Histórico recebido: ${allHistory.size} datas")

                // Inicializar cada um dos últimos 7 dias
                lastSevenDays.forEach { date ->
                    val dateString = date.format(DateTimeFormatter.ISO_DATE)
                    dailyHistory[dateString] = mutableListOf()

                    // Buscar histórico existente para esta data
                    val historyForDate = allHistory[dateString] ?: emptyList()

                    android.util.Log.d("ProgressRepository", "Processando $dateString para $medicationName:")
                    android.util.Log.d("ProgressRepository", "  - Histórico encontrado: ${historyForDate.size} entradas")

                    historyForDate.forEach { historyItem ->
                        val status = historyItem["status"] as? String ?: "Pending"
                        val alarmId = historyItem["alarmId"] as? String ?: ""

                        // NOVO: Buscar o horário usando o alarmId
                        val time = alarmTimeMap[alarmId] ?: ""

                        if (time.isNotEmpty()) {
                            android.util.Log.d("ProgressRepository", "  - Adicionando histórico: alarmId='$alarmId' -> time='$time', status='$status'")

                            dailyHistory[dateString]?.add(
                                br.ifsp.lembremed.features.progress.domain.model.DayStatus(
                                    time = time,
                                    status = status,
                                    alarmId = alarmId
                                )
                            )
                        } else {
                            android.util.Log.w("ProgressRepository", "  - AVISO: alarmId '$alarmId' não encontrado no mapa de alarmes!")
                        }
                    }

                    android.util.Log.d("ProgressRepository", "  - Total após histórico: ${dailyHistory[dateString]?.size} entradas")

                    // Se não tem histórico, preencher com base nos alarmes
                    if (dailyHistory[dateString]?.isEmpty() == true) {
                        android.util.Log.d("ProgressRepository", "  - Sem histórico, preenchendo com ${alarms.size} alarmes")
                        alarms.forEach { alarm ->
                            val alarmMap = alarm as? Map<*, *> ?: return@forEach
                            val hour = (alarmMap["hour"] as? Number)?.toInt() ?: return@forEach
                            val minute = (alarmMap["minute"] as? Number)?.toInt() ?: return@forEach
                            val isAM = alarmMap["am"] as? Boolean ?: false
                            val daysStr = alarmMap["days"] as? String ?: "Todos os dias"

                            val hour24 = if (isAM) {
                                if (hour == 12) 0 else hour
                            } else {
                                if (hour == 12) 12 else hour + 12
                            }

                            val timeString = String.format(java.util.Locale.getDefault(), "%02d:%02d", hour24, minute)

                            // Verificar se deveria tomar medicamento nesse dia
                            if (shouldTakeMedicationOnDay(daysStr, date)) {
                                val status = if (date.isBefore(today)) {
                                    "Missed"
                                } else if (date.isEqual(today)) {
                                    val currentTime = java.time.LocalTime.now()
                                    val medicationTime = java.time.LocalTime.of(hour24, minute)
                                    if (currentTime.isAfter(medicationTime)) "Missed" else "Pending"
                                } else {
                                    "Pending"
                                }

                                dailyHistory[dateString]?.add(
                                    br.ifsp.lembremed.features.progress.domain.model.DayStatus(
                                        time = timeString,
                                        status = status,
                                        alarmId = alarmMap["id"] as? String ?: ""
                                    )
                                )
                            }
                        }
                    }
                }

                MedicationProgress(
                    medicationId = medicationId,
                    medicationName = medicationName,
                    medicationTimes = times,
                    compartmentId = compartmentId,
                    dailyHistory = dailyHistory
                )
            } catch (e: Exception) {
                android.util.Log.e("ProgressRepository", "Erro ao processar medicamento", e)
                null
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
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
}
