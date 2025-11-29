package br.ifsp.lembremed.features.assistedtreatment.domain.model

data class Treatment(
    val id: String = "",
    val medicationId: String = "",
    val medicationName: String = "",
    val userId: String = "",
    val days: String = "",
    val hour: Int = 0,
    val minute: Int = 0,
    val am: Boolean = true,
    val dose: Int = 1
)

