package br.ifsp.lembremed.assistedregistration.util

interface ResourceProvider {
    fun getString(resId: Int): String
    fun getString(resId: Int, vararg args: Any): String
}
