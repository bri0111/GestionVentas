package com.example.gestionventas.model

import com.example.gestionventas.data.local.UserRole

data class Credential(
    val username: String,
    val password: String,
    val role: UserRole
) {
    companion object {
        val Vendedor = Credential("vendedor1", "123", UserRole.VENDEDOR)
        val Encargado = Credential("encargado", "123", UserRole.ENCARGADO)
    }
}