package br.ifsp.lembremed.assistedregistration.util

import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Utilitário para criptografar e descriptografar dados de assistidos
 */
object EncryptionUtil {
    private const val ALGORITHM = "AES/CBC/PKCS7Padding"
    private const val KEY_ALGORITHM = "AES"

    /**
     * Criptografa uma string utilizando AES
     *
     * @param value String a ser criptografada
     * @param key Chave para criptografia (por exemplo, o ID do cuidador ou outro valor seguro)
     * @return String criptografada em formato Base64
     */
    fun encrypt(value: String, key: String): String {
        try {
            val secretKey = generateKey(key)
            val cipher = Cipher.getInstance(ALGORITHM)

            // Usar um IV (Initialization Vector) baseado na chave para aumentar a segurança
            val iv = generateIV(key)
            val ivParameterSpec = IvParameterSpec(iv)

            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParameterSpec)
            val encryptedBytes = cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8))

            return Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            // Em produção, seria melhor logar o erro e talvez usar uma estratégia de fallback
            throw Exception("Erro ao criptografar dados: ${e.message}")
        }
    }

    /**
     * Descriptografa uma string que foi criptografada com AES
     *
     * @param encryptedValue String criptografada em formato Base64
     * @param key Chave para descriptografia (deve ser a mesma usada na criptografia)
     * @return String descriptografada
     */
    fun decrypt(encryptedValue: String, key: String): String {
        try {
            val secretKey = generateKey(key)
            val cipher = Cipher.getInstance(ALGORITHM)

            val iv = generateIV(key)
            val ivParameterSpec = IvParameterSpec(iv)

            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParameterSpec)
            val decodedValue = Base64.decode(encryptedValue, Base64.NO_WRAP)
            val decryptedBytes = cipher.doFinal(decodedValue)

            return String(decryptedBytes, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            throw Exception("Erro ao descriptografar dados: ${e.message}")
        }
    }

    /**
     * Gera uma chave de criptografia a partir de uma string
     */
    private fun generateKey(key: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = key.toByteArray(StandardCharsets.UTF_8)
        val keyBytes = digest.digest(bytes)
        return SecretKeySpec(keyBytes.copyOf(16), KEY_ALGORITHM)
    }

    /**
     * Gera um IV (Initialization Vector) a partir de uma string
     */
    private fun generateIV(key: String): ByteArray {
        val digest = MessageDigest.getInstance("MD5")
        val bytes = key.toByteArray(StandardCharsets.UTF_8)
        return digest.digest(bytes)
    }
}
