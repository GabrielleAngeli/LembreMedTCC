package br.ifsp.lembremed.medicationdetails.domain.usecase

import br.ifsp.lembremed.medicationdetails.domain.repository.MedicationDetailsRepository

/**
 * Caso de uso para atualizar todos os dados de uma medicação em uma única transação
 *
 * Este caso de uso garante que todas as alterações sejam feitas em uma única operação,
 * evitando atualizações parciais em caso de erro.
 */
class UpdateMedicationAllDataUseCase(
    private val repository: MedicationDetailsRepository
) {
    /**
     * Atualiza todos os dados de uma medicação
     *
     * @param userId ID do usuário
     * @param medicationId ID da medicação
     * @param hour Hora (formato 24h), null se não for atualizar
     * @param minute Minuto, null se não for atualizar
     * @param isAm Indica se é AM (true) ou PM (false), null se não for atualizar
     * @param dose Dosagem da medicação, null se não for atualizar
     * @param weekdays Lista de dias da semana, null se não for atualizar
     * @param stockQuantity Quantidade em estoque, null se não for atualizar
     * @param stockThreshold Limite de estoque, null se não for atualizar
     * @return true se a atualização foi bem-sucedida, false caso contrário
     */
    suspend operator fun invoke(
        userId: String,
        medicationId: String,
        hour: Int? = null,
        minute: Int? = null,
        isAm: Boolean? = null,
        dose: Int? = null,
        weekdays: List<String>? = null,
        stockQuantity: Int? = null,
        stockThreshold: Int? = null
    ): Boolean {
        if (hour == null && minute == null && isAm == null && dose == null &&
            weekdays == null && stockQuantity == null && stockThreshold == null) {
            return true
        }

        return repository.updateMedicationAllData(
            userId = userId,
            medicationId = medicationId,
            hour = hour,
            minute = minute,
            isAm = isAm,
            dose = dose,
            weekdays = weekdays,
            stockQuantity = stockQuantity,
            stockThreshold = stockThreshold
        )
    }
}
