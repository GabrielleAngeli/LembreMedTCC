package br.ifsp.lembremed.assistedregistration.data.datasource

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AssistedDataSource {
    private val db = FirebaseFirestore.getInstance()

    suspend fun saveAssistedRegistration(id: String, email: String, username: String, password: String, caregiverId: String): Result<Unit> {
        return try {
            db.collection("assisted").document(id)
                .set(
                hashMapOf(
                    "id" to id,
                    "username" to username,
                    "email" to email,
                    "password" to password,
                    "caregiverId" to caregiverId
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.message))
        }
    }
}