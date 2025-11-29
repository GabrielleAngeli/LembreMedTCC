package br.ifsp.lembremed.medicationsearch.data.datasource

import br.ifsp.lembremed.medicationsearch.data.model.Medication
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class MedicationSearchRemoteDataSource(private val firestore: FirebaseFirestore) {
    suspend fun searchMedication(query: String): List<Medication> {
        return try {
            val snapshot = firestore
                .collection("medications")
                .whereGreaterThanOrEqualTo("name", query.uppercase())
                .whereLessThan("name", query.uppercase() + '\uf8ff')
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val name = doc.getString("name") ?: return@mapNotNull null
                Medication(
                    id = doc.id,
                    name = name
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}