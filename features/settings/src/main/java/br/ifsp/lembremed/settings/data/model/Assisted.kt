package br.ifsp.lembremed.settings.data.model

/**
 * Representa um assistido no sistema.
 */
data class Assisted(
    val id: String,
    val name: String,
    val email: String = "",
    val phone: String = ""
)
