package br.ifsp.lembremed.features.assistedhome.domain.usecase

import br.ifsp.lembremed.features.assistedhome.data.repository.AssistedHomeMedicationRepository
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.threeten.bp.LocalDate
import javax.inject.Inject

class GetMedicationsForDateUseCase @Inject constructor(
    private val repository: AssistedHomeMedicationRepository
) {
    operator fun invoke(date: LocalDate): Flow<List<Medication>> {
        return repository.getMedicationsForDate(date).map { medications ->
            medications.filter { medication ->
                isMedicationScheduledForDate(medication, date)
            }
        }
    }

    private fun isMedicationScheduledForDate(medication: Medication, date: LocalDate): Boolean {
        if (medication.date != date) {
            return false
        }

        if (medication.date == date) {
            return true
        }

        val instructions = medication.instructions.lowercase()
        val dayName = getDayNameInPortuguese(date.dayOfWeek)

        if (instructions == "todos os dias") {
            return true
        }

        return instructions.split(",").any { day ->
            val trimmedDay = day.trim()
            trimmedDay == "todo $dayName" || trimmedDay == "toda $dayName"
        }
    }

    private fun getDayNameInPortuguese(dayOfWeek: org.threeten.bp.DayOfWeek): String {
        return when (dayOfWeek) {
            org.threeten.bp.DayOfWeek.MONDAY -> "segunda"
            org.threeten.bp.DayOfWeek.TUESDAY -> "terça"
            org.threeten.bp.DayOfWeek.WEDNESDAY -> "quarta"
            org.threeten.bp.DayOfWeek.THURSDAY -> "quinta"
            org.threeten.bp.DayOfWeek.FRIDAY -> "sexta"
            org.threeten.bp.DayOfWeek.SATURDAY -> "sábado"
            org.threeten.bp.DayOfWeek.SUNDAY -> "domingo"
        }
    }
}
