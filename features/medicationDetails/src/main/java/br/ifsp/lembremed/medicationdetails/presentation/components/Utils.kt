package br.ifsp.lembremed.medicationdetails.presentation.components

/**
 * Classe de utilidades para funções auxiliares
 */
object Utils {
    /**
     * Formata hora e minuto para o formato HH:MM AM/PM
     * @param hour Hora (formato 24h)
     * @param minute Minuto
     * @param isAm Indica se é AM (true) ou PM (false)
     */
    fun formatTime(hour: Int, minute: Int, isAm: Boolean = hour < 12): String {
        // Converter para formato 12h
        val hour12 = when {
            hour == 0 -> 12  // 0h (meia-noite) é 12 AM
            hour > 12 -> hour - 12  // Após 12h, subtrai 12 (ex: 13h -> 1 PM)
            else -> hour  // Entre 1h e 12h, mantém o valor
        }

        val period = if (isAm) "AM" else "PM"
        return String.format("%02d:%02d %s", hour12, minute, period)
    }

    /**
     * Converte uma string de tempo no formato HH:MM para um par de inteiros (hora, minuto)
     * @param time String de tempo no formato HH:MM
     * @return Par contendo hora e minuto como inteiros
     */
    fun parseTime(time: String): Pair<Int, Int> {
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return Pair(hour, minute)
    }

    /**
     * Processa a lista de dias da semana para lidar com casos onde os dias vêm como uma única string separada por vírgulas
     * @param weekdays Lista de strings com os dias da semana
     * @return Lista processada de dias da semana
     */
    fun processWeekdaysList(weekdays: List<String>): List<String> {
        return weekdays.flatMap { day ->
            if (day.contains(",")) {
                day.split(",")
            } else {
                listOf(day)
            }
        }
    }
}
