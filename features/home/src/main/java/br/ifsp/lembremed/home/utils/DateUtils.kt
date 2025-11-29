package br.ifsp.lembremed.home.utils

import android.os.Build
import androidx.annotation.RequiresApi
import java.text.Normalizer
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

private fun normalize(s: String) = Normalizer
    .normalize(s, Normalizer.Form.NFD)
    .replace("\\p{Mn}+".toRegex(), "")      // remove acentos
    .lowercase()
    .replace("[\\u00A0\\s]+".toRegex(), " ")// normaliza espaços (inclui NBSP)
    .replace("[-_]+".toRegex(), " ")        // "segunda-feira" -> "segunda feira"
    .trim()

private val DAILY_KEYS = listOf(
    "todos os dias", "todo dia", "diariamente", "cada dia"
)

@RequiresApi(Build.VERSION_CODES.O)
private val DAY_ALIASES = mapOf(
    DayOfWeek.SUNDAY    to listOf("domingo", "dom"),
    DayOfWeek.MONDAY    to listOf("segunda", "segunda feira", "seg"),
    DayOfWeek.TUESDAY   to listOf("terça", "terca", "terça feira", "terca feira", "ter"),
    DayOfWeek.WEDNESDAY to listOf("quarta", "quarta feira", "qua"),
    DayOfWeek.THURSDAY  to listOf("quinta", "quinta feira", "qui"),
    DayOfWeek.FRIDAY    to listOf("sexta", "sexta feira", "sex"),
    DayOfWeek.SATURDAY  to listOf("sábado", "sabado", "sábado feira", "sabado feira", "sab")
)

/**
 * Aceita:
 * - "Todos os dias", "Todo dia", "Diariamente"
 * - "Todo domingo", "Domingo"
 * - "Toda terça", "segunda, quarta e sexta", "seg/qua/sex"
 */
@RequiresApi(Build.VERSION_CODES.O)
fun isAlarmForDate(days: String, date: LocalDate): Boolean {
    val norm = normalize(days)
    if (norm.isEmpty()) return false

    // 1) Diários
    if (DAILY_KEYS.any { norm.contains(it) }) return true

    // 2) Dia específico (qualquer ocorrência do alias do dia-alvo)
    val aliases = DAY_ALIASES[date.dayOfWeek].orEmpty()
    val boundary = """(^|[ ,;/])"""
    return aliases.any { alias ->
        Regex("$boundary$alias($|[ ,;/])").containsMatchIn(norm)
    }
}

/** 12h + am/pm -> 24h */
@RequiresApi(Build.VERSION_CODES.O)
fun toLocalTime(hour12: Int, minute: Int, am: Boolean): LocalTime {
    val base = (hour12 % 12).coerceIn(0, 11)   // 12 -> 0
    val h24 = if (am) base else base + 12
    return LocalTime.of(h24, minute)
}
