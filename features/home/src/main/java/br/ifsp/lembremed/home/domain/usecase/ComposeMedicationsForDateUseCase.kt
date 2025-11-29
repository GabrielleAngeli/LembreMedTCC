package br.ifsp.lembremed.home.domain.usecase

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembremed.home.data.model.Alarm
import br.ifsp.lembremed.home.data.model.Medication
import br.ifsp.lembremed.home.utils.isAlarmForDate
import br.ifsp.lembremed.home.utils.toLocalTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
class ComposeMedicationsForDateUseCase(
    private val hourFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
) {
    fun execute(
        meds: List<Medication>,
        alarms: List<Alarm>,
        date: LocalDate,
        onlyActive: Boolean = true
    ): List<Medication> {
        if (meds.isEmpty() || alarms.isEmpty()) return emptyList()

        val filtered = alarms.filter { a ->
            (!onlyActive || a.inProgress) && isAlarmForDate(a.days, date)
        }
        if (filtered.isEmpty()) return emptyList()

        val alarmsByMed = filtered.groupBy { it.medicationId }

        val out = ArrayList<Medication>(filtered.size)
        meds.forEach { med ->
            val list = alarmsByMed[med.id] ?: return@forEach
            list.forEach { a ->
                val time = toLocalTime(a.hour, a.minute, a.am).format(hourFormatter)
                out += med.copy(time = time)
            }
        }
        out.sortBy { it.time }
        return out
    }
}
