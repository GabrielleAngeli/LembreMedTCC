package br.ifsp.lembremed.home.data.datasource

import br.ifsp.lembremed.home.data.model.Alarm
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await

class AlarmDataSource(
    private val firestore: FirebaseFirestore
) {
    suspend fun fetchAlarmsForAssisted(assistedId: String): List<Alarm> {
        return try {
            val medsSnap = firestore.collection("users")
                .document(assistedId)
                .collection("medications")
                .get()
                .await()

            if (medsSnap.isEmpty) return emptyList()

            coroutineScope {
                val jobs = medsSnap.documents.map { medDoc ->
                    val medId = medDoc.id
                    async {
                        val alarmsSnap = medDoc.reference
                            .collection("alarms")
                            .get()
                            .await()

                        alarmsSnap.documents.mapNotNull { d ->
                            val idStr = anyToStringId(d.get("id"), d.id) // ← robusto
                            val hour   = anyToInt(d.get("hour"))
                            val minute = anyToInt(d.get("minute"))
                            val am     = anyToBoolean(d.get("am"), default = true)
                            val days   = (d.get("days") as? String).orEmpty()
                            val inProg = anyToBoolean(d.get("inProgress"), default = false)

                            Alarm(
                                id = idStr,
                                medicationId = (d.get("medicationId") as? String) ?: medId,
                                days = days,
                                hour = hour,
                                minute = minute,
                                am = am,
                                inProgress = inProg
                            )
                        }
                    }
                }
                jobs.awaitAll().flatten()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}

/** Helpers de conversão seguros */
private fun anyToStringId(value: Any?, fallback: String): String = when (value) {
    is String -> value
    is Number -> value.toLong().toString()
    else -> fallback
}

private fun anyToInt(value: Any?, default: Int = 0): Int = when (value) {
    is Number -> value.toInt()
    is String -> value.toIntOrNull() ?: default
    else -> default
}

private fun anyToBoolean(value: Any?, default: Boolean = false): Boolean = when (value) {
    is Boolean -> value
    is Number -> value.toInt() != 0
    is String -> value.equals("true", ignoreCase = true)
    else -> default
}
