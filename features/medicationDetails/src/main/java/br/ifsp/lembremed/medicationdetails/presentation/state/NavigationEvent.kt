package br.ifsp.lembremed.medicationdetails.presentation.state

/**
 * Eventos de navegação para a tela de programação de medicamentos
 */
sealed class NavigationEvent {
    /**
     * Evento para navegar de volta à tela anterior
     */
    object NavigateBack : NavigationEvent()
}
