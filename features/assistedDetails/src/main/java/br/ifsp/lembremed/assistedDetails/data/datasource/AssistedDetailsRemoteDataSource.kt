package br.ifsp.lembremed.assistedDetails.data.datasource

import br.ifsp.lembremed.assistedDetails.data.model.Assisted
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AssistedDetailsRemoteDataSource(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("assisted")

    suspend fun getAssistedById(id: String): Assisted? {
        return try {
            val snapshot = collection.document(id).get().await()
            snapshot.toObject(Assisted::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateAssisted(assisted: Assisted): Boolean {
        return try {
            collection.document(assisted.id).set(assisted).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteAssisted(id: String): Boolean {
        return try {
            collection.document(id).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }
}