package br.ifsp.lembremed.home.data.model

data class Alarm(
    val id: String,
    val medicationId: String,
    val days: String,   // ex: "Todo domingo", "Todos os dias"
    val hour: Int,      // 1..12 (vindo do app)
    val minute: Int,    // 0..59
    val am: Boolean,
    val inProgress: Boolean
)