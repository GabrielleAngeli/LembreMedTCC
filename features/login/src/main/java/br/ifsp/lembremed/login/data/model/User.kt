package br.ifsp.lembremed.login.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isCaregiver: Boolean = false
)
