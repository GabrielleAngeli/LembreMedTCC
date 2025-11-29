package br.ifsp.lembremed.features.assistedhome.domain.model

import org.threeten.bp.LocalDate

data class AssistedMedication(
    val id: String,
    val date: LocalDate,
    val name: String,
    val instructions: String,
    val status: String
)
