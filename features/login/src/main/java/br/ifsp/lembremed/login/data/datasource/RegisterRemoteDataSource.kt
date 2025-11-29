package br.ifsp.lembremed.login.data.datasource

import br.ifsp.lembremed.login.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class RegisterRemoteDataSource(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    suspend fun registerUser(user: User): Result<String> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(user.email, user.password).await()
            
            val userId = authResult.user?.uid ?: throw Exception("Falha ao criar usuário")
            
            firestore.collection("users")
                .document(userId)
                .set(
                    mapOf(
                        "id" to userId,
                        "name" to user.name,
                        "email" to user.email,
                        "isCaregiver" to true
                    )
                ).await()

            Result.success(userId)
        } catch (e: Exception) {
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
