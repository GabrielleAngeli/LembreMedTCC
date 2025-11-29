package br.ifsp.lembremed.profile.data.datasource

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ProfileDataSource(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    suspend fun updateName(userId: String, newName: String): Result<Unit> {
        return try {
            firestore.collection("users")
                .document(userId)
                .update("name", newName)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            val mensagemErro = when (e) {
                is FirebaseNetworkException -> "Erro de conexão. Verifique sua internet"
                else -> "Erro ao atualizar nome: ${e.message}"
            }
            Result.failure(Exception(mensagemErro))
        }
    }

    suspend fun updatePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return try {
            val user = auth.currentUser ?: throw Exception("Usuário não autenticado")
            val email = user.email ?: throw Exception("Email não encontrado")

            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()

            user.updatePassword(newPassword).await()

            Result.success(Unit)
        } catch (e: Exception) {
            val mensagemErro = when (e) {
                is FirebaseAuthException -> when (e.errorCode) {
                    "ERROR_WRONG_PASSWORD" -> "Senha atual incorreta"
                    "ERROR_WEAK_PASSWORD" -> "A nova senha é muito fraca. Use no mínimo 6 caracteres"
                    "ERROR_REQUIRES_RECENT_LOGIN" -> "Por segurança, faça login novamente"
                    else -> "Erro ao atualizar senha: ${e.message}"
                }
                is FirebaseNetworkException -> "Erro de conexão. Verifique sua internet"
                else -> "Erro ao atualizar senha: ${e.message}"
            }
            Result.failure(Exception(mensagemErro))
        }
    }

    suspend fun getUserData(userId: String): Result<Map<String, Any?>> {
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            if (!document.exists()) {
                throw Exception("Dados do usuário não encontrados")
            }

            Result.success(document.data ?: emptyMap())
        } catch (e: Exception) {
            val mensagemErro = when (e) {
                is FirebaseNetworkException -> "Erro de conexão. Verifique sua internet"
                else -> "Erro ao buscar dados: ${e.message}"
            }
            Result.failure(Exception(mensagemErro))
        }
    }
}
