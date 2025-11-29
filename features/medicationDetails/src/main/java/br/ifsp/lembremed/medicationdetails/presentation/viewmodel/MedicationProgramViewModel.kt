package br.ifsp.lembremed.medicationdetails.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.medicationdetails.domain.usecase.GetMedicationAlarmsUseCase
import br.ifsp.lembremed.medicationdetails.domain.usecase.GetMedicationDetailsUseCase
import br.ifsp.lembremed.medicationdetails.domain.usecase.UpdateMedicationAllDataUseCase
import br.ifsp.lembremed.medicationdetails.presentation.components.Utils
import br.ifsp.lembremed.medicationdetails.presentation.state.ChangesInfo
import br.ifsp.lembremed.medicationdetails.presentation.state.MedicationProgramEvent
import br.ifsp.lembremed.medicationdetails.presentation.state.MedicationProgramUiState
import br.ifsp.lembremed.medicationdetails.presentation.state.NavigationEvent
import br.ifsp.lembremed.medicationdetails.presentation.utils.TimeUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

/**
 * ViewModel responsável por gerenciar os dados da tela de programação de medicamentos.
 * Implementa o padrão MVVM e segue os princípios do Clean Architecture.
 */
class MedicationProgramViewModel(
    private val getMedicationDetailsUseCase: GetMedicationDetailsUseCase,
    private val getMedicationAlarmsUseCase: GetMedicationAlarmsUseCase,
    private val updateMedicationAllDataUseCase: UpdateMedicationAllDataUseCase
) : ViewModel() {

    // Estado da UI observável
    var uiState by mutableStateOf(MedicationProgramUiState())
        private set

    // Estado persistido para comparações e recuperação
    private var persistedState = MedicationProgramUiState()

    // Eventos de navegação
    private val _navigationEvents = MutableSharedFlow<NavigationEvent>()
    val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents

    /**
     * Carrega os dados iniciais do medicamento
     * @param userId ID do usuário
     * @param medicationId ID do medicamento
     */
    fun loadInitialData(userId: String, medicationId: String) {
        setLoading(true)

        viewModelScope.launch {
            try {
                // Carrega os detalhes do medicamento
                val details = getMedicationDetailsUseCase(userId, medicationId)

                // Verifica se há schedules disponíveis e processa diretamente
                if (details.schedules.isNotEmpty()) {
                    val schedule = details.schedules.first()

                    // Extrai os dias da semana do campo frequency
                    val weekdaysFromFrequency = extractWeekdaysFromFrequency(schedule.frequency)

                    // Extrai hora e minuto do time (formato "10:00 PM")
                    val (hour, minute, isAm) = extractTimeComponents(schedule.time)

                    // Atualiza o estado com os dados do schedule
                    updateStates(uiState.copy(
                        hasExistingSchedules = true,
                        selectedDose = schedule.dosage,
                        startTime = schedule.time,
                        isAm = isAm,
                        selectedWeekdays = weekdaysFromFrequency,
                        hasUnsavedChanges = false,
                        isLoading = false
                    ))
                    return@launch
                }

                // Se não houver schedules, continua com o fluxo normal
                uiState = uiState.copy(
                    hasExistingSchedules = false,
                    isLoading = false,
                )

                // Carrega os alarmes como backup
                loadMedicationAlarms(userId, medicationId)
            } catch (e: Exception) {
                handleError("Erro ao carregar detalhes: ${e.message}")
            }
        }
    }

    /**
     * Extrai os dias da semana da string de frequência
     * @param frequency String com formato "A cada X dias - Dia1, Dia2, Dia3"
     * @return Lista de dias da semana
     */
    private fun extractWeekdaysFromFrequency(frequency: String): List<String> {
        // Verifica se há um hífen na string
        val parts = frequency.split(" - ")
        if (parts.size < 2) return emptyList()

        // Parte após o hífen contém os dias
        val daysString = parts[1]
        return daysString.split(", ")
    }

    /**
     * Extrai os componentes de tempo (hora, minuto, AM/PM) de uma string de tempo
     * @param timeString String no formato "10:00 PM"
     * @return Triple contendo hora, minuto e isAm
     */
    private fun extractTimeComponents(timeString: String): Triple<Int, Int, Boolean> {
        try {
            val timeParts = timeString.split(" ")
            val timeValue = timeParts[0]
            val amPm = timeParts[1]

            val (hourStr, minuteStr) = timeValue.split(":")
            val hour = hourStr.toInt()
            val minute = minuteStr.toInt()
            val isAm = amPm.equals("AM", ignoreCase = true)

            return Triple(hour, minute, isAm)
        } catch (e: Exception) {
            // Em caso de erro, retorna valores padrão
            return Triple(8, 0, true)
        }
    }

    /**
     * Carrega os alarmes do medicamento
     * @param userId ID do usuário
     * @param medicationId ID do medicamento
     */
    private fun loadMedicationAlarms(userId: String, medicationId: String) {
        viewModelScope.launch {
            try {
                val alarms = getMedicationAlarmsUseCase(userId, medicationId)

                if (alarms.isEmpty()) {
                    // Se não houver alarmes, atualiza o estado com valores padrão
                    updateStates(uiState.copy(
                        selectedWeekdays = emptyList(),
                        hasUnsavedChanges = false,
                        isLoading = false
                    ))
                    return@launch
                }

                // Pega o primeiro alarme para exibir os detalhes
                val firstAlarm = alarms.first()
                val weekdays = parseWeekdays(firstAlarm.days)

                // Atualiza o estado com os detalhes do alarme
                updateStates(uiState.copy(
                    selectedDose = firstAlarm.dose,
                    startTime = Utils.formatTime(firstAlarm.hour, firstAlarm.minute, firstAlarm.am),
                    isAm = firstAlarm.am,
                    selectedWeekdays = weekdays,
                    hasUnsavedChanges = false,
                    isLoading = false
                ))
            } catch (e: Exception) {
                handleError("Erro ao carregar alarmes: ${e.message}")
            }
        }
    }

    /**
     * Processa eventos da UI
     * @param event Evento da UI a ser processado
     */
    fun onEvent(event: MedicationProgramEvent) {
        when (event) {
            is MedicationProgramEvent.UpdateDuration -> updateField(
                update = { it.copy(selectedDuration = event.duration, hasUnsavedChanges = true) }
            )

            is MedicationProgramEvent.UpdateDose -> updateField(
                update = { it.copy(
                    selectedDose = event.dose,
                    hasUnsavedChanges = hasChanges(it.copy(selectedDose = event.dose))
                )}
            )

            is MedicationProgramEvent.UpdateStartTime -> updateField(
                update = { it.copy(
                    startTime = event.time,
                    hasUnsavedChanges = hasChanges(it.copy(startTime = event.time))
                )}
            )

            is MedicationProgramEvent.UpdateEndTime -> updateField(
                update = { it.copy(
                    endTime = event.time,
                    hasUnsavedChanges = hasChanges(it.copy(endTime = event.time))
                )}
            )

            is MedicationProgramEvent.UpdateWeekdays -> updateField(
                update = { it.copy(
                    selectedWeekdays = event.weekdays,
                    hasUnsavedChanges = hasChanges(it.copy(selectedWeekdays = event.weekdays))
                )}
            )

            is MedicationProgramEvent.SaveSchedule,
            is MedicationProgramEvent.UpdateWeekdaysOnly -> {
                val userId = if (event is MedicationProgramEvent.SaveSchedule)
                    event.userId else (event as MedicationProgramEvent.UpdateWeekdaysOnly).userId
                val medicationId = if (event is MedicationProgramEvent.SaveSchedule)
                    event.medicationId else (event as MedicationProgramEvent.UpdateWeekdaysOnly).medicationId
                updateMedicationData(userId, medicationId)
            }

            is MedicationProgramEvent.ClearMessages -> updateField(
                update = { it.copy(error = null, successMessage = null) }
            )

            is MedicationProgramEvent.DiscardChanges -> {
                uiState = persistedState
            }
        }
    }

    /**
     * Atualiza um campo do estado da UI
     * @param update Função que recebe o estado atual e retorna o novo estado
     */
    private fun updateField(update: (MedicationProgramUiState) -> MedicationProgramUiState) {
        uiState = update(uiState)
    }

    /**
     * Atualiza os dados do medicamento
     * @param userId ID do usuário
     * @param medicationId ID do medicamento
     */
    private fun updateMedicationData(userId: String, medicationId: String) {
        setLoading(true)

        viewModelScope.launch {
            try {
                // Verificar quais campos foram alterados
                val changesInfo = detectChanges()

                // Se nada foi alterado, não faz nada
                if (!changesInfo.hasChanges) {
                    handleSuccess("Nenhuma alteração para salvar")
                    return@launch
                }

                // Atualizar todos os dados alterados em uma única operação
                val result = updateMedicationAllDataUseCase(
                    userId = userId,
                    medicationId = medicationId,
                    hour = changesInfo.hour,
                    minute = changesInfo.minute,
                    isAm = changesInfo.isAm,
                    dose = changesInfo.dose,
                    weekdays = changesInfo.weekdays
                )

                if (result) {
                    handleSuccess("Programação atualizada com sucesso")
                } else {
                    handleError("Não foi possível atualizar a programação")
                }
            } catch (e: Exception) {
                handleError("Erro ao atualizar dados: ${e.message}")
            }
        }
    }

    /**
     * Detecta quais campos foram alterados e prepara os dados para atualização
     * @return Objeto contendo informações sobre as mudanças
     */
    private fun detectChanges(): ChangesInfo {
        // Verificar quais campos foram alterados
        val weekdaysChanged = !areWeekdaysEqual(uiState.selectedWeekdays, persistedState.selectedWeekdays)
        val doseChanged = uiState.selectedDose != persistedState.selectedDose

        // Verificar se o horário foi alterado
        val normalizedStartTime = TimeUtils.extractTimeWithoutAmPm(uiState.startTime)
        val normalizedPersistedStartTime = TimeUtils.extractTimeWithoutAmPm(persistedState.startTime)
        val isAmFromString = TimeUtils.extractAmPmFromString(uiState.startTime) ?: uiState.isAm
        val timeChanged = normalizedStartTime != normalizedPersistedStartTime || isAmFromString != persistedState.isAm

        // Extrair componentes de tempo (sempre enviar valores mesmo quando não há alterações)
        val (hourValue, minuteValue) = TimeUtils.extractHourAndMinute(uiState.startTime)

        // Determinar quais valores enviar
        val hour = hourValue
        val minute = minuteValue
        val isAm = isAmFromString
        val dose = uiState.selectedDose // Sempre enviar o valor atual da dose

        // Enviar a lista original de dias da semana - a conversão para string
        // será feita no updateMedicationAllDataUseCase
        val weekdays = uiState.selectedWeekdays

        // Verificar se houve alguma alteração em qualquer campo
        val hasAnyChanges = weekdaysChanged || doseChanged || timeChanged

        return ChangesInfo(
            hasChanges = hasAnyChanges,
            hour = hour,
            minute = minute,
            isAm = isAm,
            dose = dose,
            weekdays = weekdays
        )
    }

    /**
     * Verifica se houve alterações no estado
     * @param state Estado para comparar com o estado persistido
     * @return true se houve alterações, false caso contrário
     */
    private fun hasChanges(state: MedicationProgramUiState): Boolean {
        // Normaliza as strings de horário para garantir comparação consistente
        val normalizedStartTime = TimeUtils.extractTimeWithoutAmPm(state.startTime)
        val normalizedPersistedStartTime = TimeUtils.extractTimeWithoutAmPm(persistedState.startTime)
        val normalizedEndTime = TimeUtils.extractTimeWithoutAmPm(state.endTime)
        val normalizedPersistedEndTime = TimeUtils.extractTimeWithoutAmPm(persistedState.endTime)

        // Extrai o período AM/PM da string de hora atual
        val isAmFromString = TimeUtils.extractAmPmFromString(state.startTime)

        // Compara horários e verifica se o período AM/PM é igual
        val isTimeEqual = normalizedStartTime == normalizedPersistedStartTime &&
                          normalizedEndTime == normalizedPersistedEndTime

        // Verifica se o período AM/PM é igual
        val isAmPmEqual = if (isAmFromString != null) {
            isAmFromString == persistedState.isAm
        } else {
            state.isAm == persistedState.isAm
        }

        return !(isTimeEqual &&
               isAmPmEqual &&
               state.selectedDose == persistedState.selectedDose &&
               state.selectedDuration == persistedState.selectedDuration &&
               areWeekdaysEqual(state.selectedWeekdays, persistedState.selectedWeekdays))
    }

    /**
     * Compara duas listas de dias da semana
     * @param list1 Primeira lista
     * @param list2 Segunda lista
     * @return true se as listas são iguais, false caso contrário
     */
    private fun areWeekdaysEqual(list1: List<String>, list2: List<String>): Boolean {
        if (list1.size != list2.size) return false
        return list1.toSet() == list2.toSet()
    }

    /**
     * Faz o parsing dos dias da semana a partir de uma string
     * @param days String contendo os dias separados por vírgula
     * @return Lista de strings com os dias da semana
     */
    private fun parseWeekdays(days: String): List<String> {
        return when {
            days.contains(",") -> days.split(",")
            days.isNotBlank() -> listOf(days)
            else -> emptyList()
        }
    }

    /**
     * Define o estado de carregamento
     * @param isLoading true se está carregando, false caso contrário
     */
    private fun setLoading(isLoading: Boolean) {
        uiState = uiState.copy(isLoading = isLoading, error = null, successMessage = null)
    }

    /**
     * Trata o sucesso de uma operação
     * @param message Mensagem de sucesso
     */
    private fun handleSuccess(message: String) {
        persistedState = uiState.copy(
            isLoading = false,
            successMessage = message,
            hasUnsavedChanges = false
        )
        uiState = persistedState

        viewModelScope.launch {
            _navigationEvents.emit(NavigationEvent.NavigateBack)
        }
    }

    /**
     * Trata um erro
     * @param errorMessage Mensagem de erro
     */
    private fun handleError(errorMessage: String) {
        uiState = uiState.copy(
            isLoading = false,
            error = errorMessage
        )
    }

    /**
     * Atualiza ambos os estados (UI e persistido)
     * @param newState Novo estado
     */
    private fun updateStates(newState: MedicationProgramUiState) {
        persistedState = newState
        uiState = newState
    }
}
