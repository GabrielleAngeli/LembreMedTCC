package br.ifsp.lembremed.home.data.model

data class Medication(
    val id: String,
    val name: String,
    val dosage: String,
    val time: String, // Horário da dose (ex: "08:00")
    val quantity: String, // Quantidade (ex: "1 comprimido")
    val status: MedicationStatus, // Estado da dose (Tomado, Não Tomado, Pendente)
    val stock: Int // Comprimidos restantes)
)


enum class MedicationStatus {
    TOMADO,
    NAO_TOMADO,
    PENDENTE
}