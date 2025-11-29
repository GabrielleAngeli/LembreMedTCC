package br.ifsp.lembremed.medicationdetails.presentation.state

/**
 * Eventos de UI para a tela de programação de medicamentos
 *
 * Esta classe sealed representa todos os eventos de UI possíveis
 * que podem ser disparados pela tela de programação de medicamentos.
 * Segue o padrão de fluxo unidirecional de dados (UDF).
 */
sealed class MedicationProgramEvent {
    data class UpdateDuration(val duration: Int) : MedicationProgramEvent()
    data class UpdateDose(val dose: Int) : MedicationProgramEvent()
    data class UpdateStartTime(val time: String) : MedicationProgramEvent()
    data class UpdateEndTime(val time: String) : MedicationProgramEvent()
    data class UpdateWeekdays(val weekdays: List<String>) : MedicationProgramEvent()
    data class SaveSchedule(val userId: String, val medicationId: String) : MedicationProgramEvent()
    data class UpdateWeekdaysOnly(val userId: String, val medicationId: String) : MedicationProgramEvent()
    object ClearMessages : MedicationProgramEvent()
    object DiscardChanges : MedicationProgramEvent()
}
