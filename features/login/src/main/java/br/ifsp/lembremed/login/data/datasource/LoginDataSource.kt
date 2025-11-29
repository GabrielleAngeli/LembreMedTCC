package br.ifsp.lembremed.login.data.datasource

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class LoginDataSource(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: throw Exception("Usuário não encontrado")
            
            val userDoc = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            if (!userDoc.exists()) {
                throw Exception("Dados do usuário não encontrados")
            }

            val isCaregiver = userDoc.getBoolean("isCaregiver") ?: true
            if (!isCaregiver) {
                throw Exception("Você está tentando acessar como cuidador, mas esta conta é de um assistido.")
            }

            Result.success(userId)
        } catch (e: Exception) {
            val mensagemErro = when (e) {
                is FirebaseAuthException -> when (e.errorCode) {
                    "ERROR_INVALID_EMAIL" -> "Email inválido"
                    "ERROR_USER_NOT_FOUND" -> "Email não cadastrado"
                    "ERROR_WRONG_PASSWORD" -> "Senha incorreta"
                    "ERROR_INVALID_CREDENTIAL" -> "Email ou senha incorretos"
                    "ERROR_USER_DISABLED" -> "Usuário desativado"
                    "ERROR_TOO_MANY_REQUESTS" -> "Muitas tentativas. Tente novamente mais tarde"
                    else -> "Erro ao fazer login: ${e.message}"
                }
                is FirebaseNetworkException -> "Erro de conexão. Verifique sua internet"
                else -> "Erro ao fazer login: ${e.message}"
            }
            Result.failure(Exception(mensagemErro))
        }
    }

    suspend fun loginAssisted(email: String, password: String): Result<String> {
        return try {
            // Usar o Firebase Authentication para autenticar o usuário
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: throw Exception("Usuário não encontrado")

            // Verificar se o usuário existe na coleção "users"
            val userDoc = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            if (!userDoc.exists()) {
                throw Exception("Dados do usuário não encontrados")
            }

            // Verifica se é realmente um assistido
            val isCaregiver = userDoc.getBoolean("isCaregiver") ?: true
            if (isCaregiver) {
                throw Exception("Você está tentando acessar como assistido, mas esta conta é de um cuidador.")
            }

            // Verificar se tem um cuidador associado
            val caregiverId = userDoc.getString("caregiverId")
            if (caregiverId.isNullOrEmpty()) {
                throw Exception("Conta de assistido inválida. Não há cuidador associado.")
            }

            Result.success(userId)
        } catch (e: Exception) {
            val mensagemErro = when (e) {
                is FirebaseAuthException -> when (e.errorCode) {
                    "ERROR_INVALID_EMAIL" -> "Email inválido"
                    "ERROR_USER_NOT_FOUND" -> "Email não cadastrado"
                    "ERROR_WRONG_PASSWORD" -> "Senha incorreta"
                    "ERROR_INVALID_CREDENTIAL" -> "Email ou senha incorretos"
                    "ERROR_USER_DISABLED" -> "Usuário desativado"
                    "ERROR_TOO_MANY_REQUESTS" -> "Muitas tentativas. Tente novamente mais tarde"
                    else -> "Erro ao fazer login: ${e.message}"
                }
                is FirebaseNetworkException -> "Erro de conexão. Verifique sua internet"
                else -> "Erro ao fazer login: ${e.message}"
            }
            Result.failure(Exception(mensagemErro))
        }
    }

    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val mensagemErro = when (e) {
                is FirebaseAuthException -> when (e.errorCode) {
                    "ERROR_INVALID_EMAIL" -> "Email inválido"
                    "ERROR_USER_NOT_FOUND" -> "Email não cadastrado"
                    else -> "Erro ao enviar email de recuperação: ${e.message}"
                }
                is FirebaseNetworkException -> "Erro de conexão. Verifique sua internet"
                else -> "Erro ao enviar email de recuperação: ${e.message}"
            }
            Result.failure(Exception(mensagemErro))
        }
    }
}
