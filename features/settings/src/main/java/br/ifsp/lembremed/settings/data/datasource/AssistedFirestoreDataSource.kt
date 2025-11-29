package br.ifsp.lembremed.settings.data.datasource

import br.ifsp.lembremed.settings.data.model.Assisted
import br.ifsp.lembremed.settings.data.model.TreatmentAlarm
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AssistedFirestoreDataSource(private val firestore: FirebaseFirestore) : AssistedDataSource {

    override suspend fun getAssistedList(): List<Assisted> {
        return try {
            val currentUser = FirebaseAuth.getInstance().currentUser
            val caregiverId = currentUser?.uid ?: return emptyList()

            val result = firestore.collection("users")
                .whereEqualTo("caregiverId", caregiverId)
                .whereEqualTo("isCaregiver", false)
                .get()
                .await()

            result.map { doc ->
                Assisted(
                    id = doc.getString("id") ?: "",
                    name = doc.getString("name") ?: ""
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    override suspend fun getAssistedTreatments(assistedId: String): List<TreatmentAlarm> {
        return try {
            val medicationDocs = firestore.collection("users")
                .document(assistedId)
                .collection("medications")
                .get()
                .await()

            if (medicationDocs.isEmpty) return emptyList()

            val alarmsList = mutableListOf<TreatmentAlarm>()

            for (medicationDoc in medicationDocs.documents) {
                val medicationId = medicationDoc.id

                val alarmDocs = firestore.collection("users")
                    .document(assistedId)
                    .collection("medications")
                    .document(medicationId)
                    .collection("alarms")
                    .get()
                    .await()

                val medicationAlarms = alarmDocs.documents.mapNotNull { alarmDoc ->
                    try {
                        TreatmentAlarm(
                            id = alarmDoc.id,
                            medicationId = medicationId,
                            userId = assistedId,
                            am = alarmDoc.getBoolean("am") ?: true,
                            days = alarmDoc.getString("days") ?: "",
                            dose = alarmDoc.getLong("dose")?.toInt() ?: 0,
                            hour = alarmDoc.getLong("hour")?.toInt() ?: 0,
                            minute = alarmDoc.getLong("minute")?.toInt() ?: 0,
                        )
                    } catch (_: Exception) {
                        null
                    }
                }

                alarmsList.addAll(medicationAlarms)
            }

            val medicationIds = alarmsList.map { it.medicationId }.distinct()

            if (medicationIds.isNotEmpty()) {
                val medicationsSnapshot = firestore.collection("medications")
                    .whereIn(com.google.firebase.firestore.FieldPath.documentId(), medicationIds)
                    .get()
                    .await()

                val medicationNames = medicationsSnapshot.documents.associate { doc ->
                    val name = doc.getString("name") ?: doc.getString("displayName") ?: ""
                    doc.id to name
                }

                return alarmsList.map { alarm ->
                    alarm.copy(medicationName = medicationNames[alarm.medicationId] ?: "")
                }
            }

            alarmsList
        } catch (_: Exception) {
            emptyList()
        }
    }
}
