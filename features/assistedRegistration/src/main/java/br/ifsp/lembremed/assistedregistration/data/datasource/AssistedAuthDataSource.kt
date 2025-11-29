package br.ifsp.lembremed.assistedregistration.data.datasource

import br.ifsp.lembremed.assistedregistration.data.model.AssistedEntity
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AssistedAuthDataSource(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    suspend fun registerAssisted(assisted: AssistedEntity): Result<String> {
        var secondaryApp: FirebaseApp? = null

        return try {
            val currentUser = auth.currentUser
            val caregiverUid = currentUser?.uid ?: throw Exception("Cuidador não está logado")

            val options = FirebaseOptions.Builder()
                .setApplicationId(FirebaseApp.getInstance().options.applicationId)
                .setApiKey(FirebaseApp.getInstance().options.apiKey)
                .setProjectId(FirebaseApp.getInstance().options.projectId)
                .build()

            try {
                val existingApp = FirebaseApp.getInstance("secondary")
                existingApp.delete()
            } catch (_: Exception) {
            }

            secondaryApp = FirebaseApp.initializeApp(
                FirebaseApp.getInstance().applicationContext,
                options,
                "secondary"
            )

            val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)

            val authResult = secondaryAuth.createUserWithEmailAndPassword(
                assisted.email,
                assisted.password
            ).await()

            val assistedUserId = authResult.user?.uid ?: throw Exception("Falha ao criar usuário assistido")

            firestore.collection("users")
                .document(assistedUserId)
                .set(
                    mapOf(
                        "id" to assistedUserId,
                        "name" to assisted.username,
                        "email" to assisted.email,
                        "isCaregiver" to false,
                        "caregiverId" to caregiverUid
                    )
                ).await()

            secondaryAuth.signOut()
            secondaryApp.delete()
            secondaryApp = null

            Result.success(assistedUserId)
        } catch (e: Exception) {
            secondaryApp?.let {
                try {
                    it.delete()
                } catch (_: Exception) {
                }
            }

            val mensagemErro = when (e) {
                is FirebaseAuthException -> when (e.errorCode) {
                    "ERROR_EMAIL_ALREADY_IN_USE" -> "Este email já está em uso"
                    "ERROR_INVALID_EMAIL" -> "Email inválido"
                    "ERROR_OPERATION_NOT_ALLOWED" -> "O cadastro com email e senha está desativado"
                    "ERROR_WEAK_PASSWORD" -> "A senha é muito fraca. Use pelo menos 6 caracteres"
                    else -> "Erro ao criar conta: ${e.message}"
                }
                is FirebaseNetworkException -> "Erro de conexão. Verifique sua internet"
                else -> "Erro ao criar conta: ${e.message}"
            }
            Result.failure(Exception(mensagemErro))
        }
    }
}
