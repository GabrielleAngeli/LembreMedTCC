package br.ifsp.lembremed.features.assistedhome.presentation.state

sealed class NavigationEvent {
    object NavigateToMedications : NavigationEvent()
    object NavigateToProfile : NavigationEvent()
    object NavigateBack : NavigationEvent()
}
