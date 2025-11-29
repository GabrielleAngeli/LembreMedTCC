package br.ifsp.lembred.core.remote.model

data class MedicationAlarmRemote(
    val hour: Int = 0,
    val minute: Int = 0,
    val isAM: Boolean = true,
    val days: String = "",
    val dose: Int = 1
)