package br.ifsp.lembred.core.navigation

import kotlinx.serialization.Serializable

sealed interface Routes {
    @Serializable
    data object Welcome : Routes

    @Serializable
    data object Login : Routes

    @Serializable
    data object AssistedLogin : Routes

    @Serializable
    data object Register : Routes

    @Serializable
    data object Home : Routes

    @Serializable
    data class AssistedHome(val medicationId: String?): Routes

    @Serializable
    data object AssistedRegistration : Routes

    @Serializable
    data class AssistedDetails(val assistedId: String) : Routes

//    @Serializable
//    data object MedicationSearch: Routes

    @Serializable
    data class MedicationCompartmentAssignment(
        val assistedId: String,
        val assistedName: String,
        val medicationId: String,
        val medicationName: String
    ) : Routes

    @Serializable
    data class MedicationAlarm(
        val assistedId: String,
        val assistedName: String,
        val medicationId: String,
        val medicationName: String
    ) : Routes

    @Serializable
    data class MedicationSearch(val id: String, val name: String) : Routes

    @Serializable
    data class StockReminder(val assistedName: String, val medicationName: String, val assistedId: String, val medicationId: String) : Routes

    @Serializable
    data class MedicationDetails(val userId: String, val medicationId: String) : Routes

    @Serializable
    data class MedicationProgramDetails(val userId: String, val medicationId: String) : Routes

    @Serializable
    data object Settings : Routes

    @Serializable
    data object Treatments : Routes

    @Serializable
    data object DispenserConfig : Routes

    @Serializable
    data object Profile : Routes

    @Serializable
    data object AssistedSettings : Routes

    @Serializable
    data object AssistedProgressDetails : Routes
}