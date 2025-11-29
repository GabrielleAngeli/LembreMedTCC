package br.ifsp.lembremed.medicationdetails.presentation.utils

import java.util.*

/**
 * Utilitários para manipulação de horários no formato de string
 */
object TimeUtils {
    /**
     * Extrai hora e minuto de uma string de horário
     * @param time String no formato "HH:MM AM/PM"
     * @return Par com hora (formato 12h) e minuto
     */
    fun extractHourAndMinute(time: String): Pair<Int, Int> {
        val trimmedTime = time.trim()
        val parts = trimmedTime.split(" ")
        val timePart = parts.firstOrNull() ?: return Pair(0, 0)

        // Separa horas e minutos
        val timeSplit = timePart.split(":")
        val hour = timeSplit.firstOrNull()?.toIntOrNull() ?: 0
        val minute = timeSplit.getOrNull(1)?.toIntOrNull() ?: 0

        return Pair(hour, minute)
    }

    /**
     * Extrai apenas a parte da hora e minuto da string, sem o AM/PM
     * @param time String no formato "HH:MM AM/PM"
     * @return String no formato "HH:MM"
     */
    fun extractTimeWithoutAmPm(time: String): String {
        val trimmedTime = time.trim()
        val parts = trimmedTime.split(" ")
        val timePart = parts.firstOrNull() ?: return trimmedTime

        // Separa horas e minutos
        val timeSplit = timePart.split(":")
        val hour = timeSplit.firstOrNull()?.toIntOrNull() ?: 0
        val minute = timeSplit.getOrNull(1)?.toIntOrNull() ?: 0

        // Retorna apenas a parte da hora, sem AM/PM
        return String.format(Locale.US, "%02d:%02d", hour, minute)
    }

    /**
     * Extrai o período AM/PM da string de horário, se presente
     * @param time String no formato "HH:MM AM/PM"
     * @return true para AM, false para PM, ou null se não encontrar
     */
    fun extractAmPmFromString(time: String): Boolean? {
        val trimmedTime = time.trim()

        // Verifica se contém AM/PM
        return when {
            trimmedTime.contains("AM", ignoreCase = true) -> true
            trimmedTime.contains("PM", ignoreCase = true) -> false
            else -> null
        }
    }
}
