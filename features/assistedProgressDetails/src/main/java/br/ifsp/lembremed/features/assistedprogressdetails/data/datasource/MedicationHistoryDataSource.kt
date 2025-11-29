package br.ifsp.lembremed.features.assistedprogressdetails.data.datasource

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembred.core.database.daos.MedicationAlarmDao
import br.ifsp.lembred.core.database.daos.MedicationHistoryDao
import br.ifsp.lembremed.features.assistedprogressdetails.domain.model.MedicationHistoryByMonth
import br.ifsp.lembremed.features.assistedprogressdetails.domain.model.MedicationHistoryItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class MedicationHistoryDataSource(
    private val medicationHistoryDao: MedicationHistoryDao,
    private val medicationAlarmDao: MedicationAlarmDao,
    private val firestore: FirebaseFirestore,
    private val auth: com.google.firebase.auth.FirebaseAuth
) {
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMedicationHistory(medicationId: String, assistedId: String? = null): List<MedicationHistoryByMonth> {
        return withContext(Dispatchers.IO) {
            try {
                if (assistedId != null) {
                    getMedicationHistoryFromFirebase(medicationId, assistedId)
                } else {
                    getMedicationHistoryFromLocal(medicationId)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun getMedicationHistoryFromFirebase(medicationId: String, userId: String): List<MedicationHistoryByMonth> {
        return withContext(Dispatchers.IO) {
            try {
                // Buscar alarmes do medicamento do Firebase
                val alarmsSnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .document(medicationId)
                    .collection("alarms")
                    .get()
                    .await()

                android.util.Log.d("MedicationHistoryDS", "Alarmes encontrados: ${alarmsSnapshot.size()}")

                val alarmDoseMap = mutableMapOf<String, Int>()
                var defaultDose = 1

                alarmsSnapshot.documents.forEach { alarmDoc ->
                    val alarmId = alarmDoc.id
                    val dose = (alarmDoc.get("dose") as? Number)?.toInt() ?: 1
                    alarmDoseMap[alarmId] = dose
                    defaultDose = dose
                    android.util.Log.d("MedicationHistoryDS", "Alarme Firebase - ID: $alarmId, Dose: $dose")
                }

                // Buscar histórico do Firebase
                val historySnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("medications")
                    .document(medicationId)
                    .collection("history")
                    .get()
                    .await()

                android.util.Log.d("MedicationHistoryDS", "Histórico encontrado no Firebase: ${historySnapshot.size()} entradas")

                val historyItems = historySnapshot.documents.mapNotNull { doc ->
                    // Extrair a data: primeiro tenta pegar do campo "date", senão extrai do ID do documento
                    val dateRaw = doc.getString("date") ?: doc.id
                    val date = if (dateRaw.contains("_")) {
                        dateRaw.substringBefore("_")  // "2025-11-16_A8btNeX7n89s1GvaQGNU" → "2025-11-16"
                    } else {
                        dateRaw
                    }

                    val scheduledTime = doc.getString("scheduledTime") ?: return@mapNotNull null
                    val status = doc.getString("status") ?: "Pending"
                    val alarmIdFromFirebase = doc.getString("alarmId") ?: ""

                    // Gerar alarmId consistente baseado no medicationId e scheduledTime
                    val alarmId = generateAlarmId(medicationId, scheduledTime)

                    val takenTimeTimestamp = doc.getTimestamp("takenTime")
                    val takenTime = takenTimeTimestamp?.toDate()?.let { takenDate ->
                        val calendar = java.util.Calendar.getInstance()
                        calendar.time = takenDate
                        String.format("%02d:%02d", calendar.get(java.util.Calendar.HOUR_OF_DAY), calendar.get(java.util.Calendar.MINUTE))
                    }

                    val dose = alarmDoseMap[alarmIdFromFirebase] ?: defaultDose

                    val localDate = LocalDate.parse(date, DateTimeFormatter.ISO_DATE)
                    val dayOfWeek = localDate.dayOfWeek
                        .getDisplayName(TextStyle.FULL, Locale("pt", "BR"))
                        .lowercase()
                        .replaceFirstChar { it.uppercase() }

                    // Formatar data para exibição
                    val formattedDate = localDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

                    MedicationHistoryItem(
                        date = formattedDate,
                        dayOfWeek = dayOfWeek,
                        scheduledTime = scheduledTime,
                        status = status,
                        dose = dose,
                        alarmId = alarmId,
                        takenTime = takenTime
                    )
                }

                // Ordenar e agrupar
                val sortedHistoryItems = historyItems.sortedByDescending { item ->
                    val parts = item.date.split("/")
                    val day = parts[0].toInt()
                    val month = parts[1].toInt()
                    val year = parts[2].toInt()
                    year * 10000 + month * 100 + day
                }

                val groupedByMonth = sortedHistoryItems
                    .groupBy { item ->
                        val parts = item.date.split("/")
                        val month = parts[1].toInt()
                        val year = parts[2].toInt()
                        Pair(year, month)
                    }
                    .map { (yearMonth, items) ->
                        val monthName = getMonthName(yearMonth.second)
                        MedicationHistoryByMonth(
                            month = monthName,
                            year = yearMonth.first.toString(),
                            items = items
                        )
                    }
                    .sortedByDescending { it.year.toInt() * 100 + getMonthNumber(it.month) }

                groupedByMonth
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun getMedicationHistoryFromLocal(medicationId: String): List<MedicationHistoryByMonth> {
        return withContext(Dispatchers.IO) {
            try {
                // Buscar alarmes do medicamento para obter as doses
                val alarms = medicationAlarmDao.getAlarmsByMedication(medicationId)

                // Criar mapa de alarmId (String) para dose
                val alarmDoseMap = mutableMapOf<String, Int>()
                alarms.forEach { alarm ->
                    alarmDoseMap[alarm.id.toString()] = alarm.dose
                }

                // Pegar a dose padrão do primeiro alarme (caso não encontre pelo alarmId)
                val defaultDose = alarms.firstOrNull()?.dose ?: 1

                // Log para debug
                android.util.Log.d("MedicationHistoryDS", "Alarmes encontrados: ${alarms.size}")
                android.util.Log.d("MedicationHistoryDS", "Mapa de doses: $alarmDoseMap")
                alarms.forEach { alarm ->
                    android.util.Log.d("MedicationHistoryDS", "Alarme ID: ${alarm.id} (String: ${alarm.id}), Dose: ${alarm.dose}")
                }

                // Buscar histórico do Room
                val historyEntities = medicationHistoryDao.getHistoryByMedicationId(medicationId)

                android.util.Log.d("MedicationHistoryDS", "Histórico encontrado: ${historyEntities.size} entradas")

                // Processar e agrupar por mês
                val historyItems = historyEntities.mapNotNull { entity ->
                    // Extrair apenas a data caso venha no formato data_alarmId
                    val date = if (entity.date.contains("_")) {
                        entity.date.substringBefore("_")
                    } else {
                        entity.date
                    }

                    val scheduledTime = entity.scheduledTime
                    val status = entity.status
                    val alarmId = entity.alarmId

                    // Log para debug
                    android.util.Log.d("MedicationHistoryDS", "Histórico - Date: '$date', AlarmId: '$alarmId', Buscando dose no mapa")
                    android.util.Log.d("MedicationHistoryDS", "Mapa contém alarmId '$alarmId': ${alarmDoseMap.containsKey(alarmId)}")

                    // Verificar se takenTime existe
                    val takenTime = entity.takenTime?.format(DateTimeFormatter.ofPattern("HH:mm"))

                    // Obter a dose do alarme - tentar buscar pelo alarmId, se não encontrar usar dose padrão
                    val dose = alarmDoseMap[alarmId] ?: run {
                        android.util.Log.w("MedicationHistoryDS", "Dose não encontrada para alarmId '$alarmId', usando dose padrão: $defaultDose")
                        defaultDose
                    }

                    android.util.Log.d("MedicationHistoryDS", "Dose final: $dose (alarmId: '$alarmId')")

                    // Parsear data e obter dia da semana
                    val localDate = LocalDate.parse(date, DateTimeFormatter.ISO_DATE)
                    val dayOfWeek = localDate.dayOfWeek
                        .getDisplayName(TextStyle.FULL, Locale("pt", "BR"))
                        .lowercase()
                        .replaceFirstChar { it.uppercase() }

                    // Formatar data para exibição
                    val formattedDate = localDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

                    MedicationHistoryItem(
                        date = formattedDate,
                        dayOfWeek = dayOfWeek,
                        scheduledTime = scheduledTime,
                        status = status,
                        dose = dose,
                        alarmId = alarmId,
                        takenTime = takenTime
                    )
                }

                // Ordenar por data decrescente (mais recente primeiro)
                val sortedHistoryItems = historyItems.sortedByDescending { item ->
                    val parts = item.date.split("/")
                    val day = parts[0].toInt()
                    val month = parts[1].toInt()
                    val year = parts[2].toInt()
                    year * 10000 + month * 100 + day
                }

                // Agrupar por mês mantendo a ordem decrescente
                val groupedByMonth = sortedHistoryItems
                    .groupBy { item ->
                        val parts = item.date.split("/")
                        val month = parts[1].toInt()
                        val year = parts[2].toInt()
                        Pair(year, month)
                    }
                    .map { (yearMonth, items) ->
                        val monthName = getMonthName(yearMonth.second)
                        MedicationHistoryByMonth(
                            month = monthName,
                            year = yearMonth.first.toString(),
                            items = items
                        )
                    }
                    .sortedByDescending { it.year.toInt() * 100 + getMonthNumber(it.month) }

                groupedByMonth
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
    }

    private fun getMonthName(month: Int): String {
        return when (month) {
            1 -> "janeiro"
            2 -> "fevereiro"
            3 -> "março"
            4 -> "abril"
            5 -> "maio"
            6 -> "junho"
            7 -> "julho"
            8 -> "agosto"
            9 -> "setembro"
            10 -> "outubro"
            11 -> "novembro"
            12 -> "dezembro"
            else -> ""
        }
    }

    private fun getMonthNumber(monthName: String): Int {
        return when (monthName) {
            "janeiro" -> 1
            "fevereiro" -> 2
            "março" -> 3
            "abril" -> 4
            "maio" -> 5
            "junho" -> 6
            "julho" -> 7
            "agosto" -> 8
            "setembro" -> 9
            "outubro" -> 10
            "novembro" -> 11
            "dezembro" -> 12
            else -> 0
        }
    }

    private fun generateAlarmId(medicationId: String, timeString: String): String {
        return "$medicationId-$timeString"
    }
}
