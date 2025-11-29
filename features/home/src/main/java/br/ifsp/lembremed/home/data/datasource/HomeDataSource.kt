package br.ifsp.lembremed.home.data.datasource

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembremed.home.data.model.Assisted
import br.ifsp.lembremed.home.data.model.Medication
import br.ifsp.lembremed.home.data.model.MedicationStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

class HomeDataSource(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) {
    suspend fun fetchAssisteds(): List<Assisted> {
        return try {
            val currentUser = firebaseAuth.currentUser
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

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun fetchMedicationsForAssisted(assistedId: String): List<Medication> {
        return try {
            val today = LocalDate.now().toString()

            val result = firestore.collection("users")
                .document(assistedId)
                .collection("medications")
                .get()
                .await()

            data class RawMed(
                val medicationId: String,
                val dosage: String,
                val time: String,
                val quantityInt: Int,
                val status: MedicationStatus,
                val medicationDocId: String
            )

            val raw = result.mapNotNull { doc ->
                val compartment = doc.get("compartment") as? Map<*, *> ?: return@mapNotNull null
                val medicationId = compartment["medicationId"] as? String ?: return@mapNotNull null
                val stockReminder = doc.get("stockReminder") as? Map<*, *>
                val quantityInt = (stockReminder?.get("quantity") as? Number)?.toInt() ?: 0

                val alarmsSnapshot = doc.reference.collection("alarms")
                    .get()
                    .await()

                val dose = alarmsSnapshot.documents.firstOrNull()?.getLong("dose")?.toString() ?: "1"

                // Buscar o status do histórico de hoje
                val historySnapshot = doc.reference.collection("history")
                    .whereEqualTo("date", today)
                    .get()
                    .await()

                val status = if (historySnapshot.documents.isNotEmpty()) {
                    val historyDoc = historySnapshot.documents.firstOrNull()
                    when (historyDoc?.getString("status")) {
                        "Taken" -> MedicationStatus.TOMADO
                        "Missed" -> MedicationStatus.NAO_TOMADO
                        else -> MedicationStatus.PENDENTE
                    }
                } else {
                    MedicationStatus.PENDENTE
                }

                RawMed(
                    medicationId = medicationId,
                    dosage = dose,
                    time = doc.getString("time") ?: "",
                    quantityInt = quantityInt,
                    status = status,
                    medicationDocId = doc.id
                )
            }

            if (raw.isEmpty()) return emptyList()

            val ids = raw.map { it.medicationId }.distinct()

            val snap = firestore.collection("medications")
                .whereIn(com.google.firebase.firestore.FieldPath.documentId(), ids)
                .get()
                .await()

            val nameById = snap.documents.associate { d ->
                val name = d.getString("name") ?: d.getString("displayName") ?: ""
                d.id to name
            }

            raw.map { r ->
                Medication(
                    id = r.medicationId,
                    name = nameById[r.medicationId].orEmpty(),
                    dosage = r.dosage,
                    time = r.time,
                    quantity = "Dose: ${r.dosage} comprimidos",
                    status = r.status,
                    stock = r.quantityInt
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}