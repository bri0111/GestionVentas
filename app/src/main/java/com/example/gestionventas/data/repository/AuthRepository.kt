package com.example.gestionventas.data.repository

import com.example.gestionventas.model.Credential



class AuthRepository {
    private val users = listOf(Credential.Vendedor, Credential.Encargado)

    fun login(username: String, password: String): Credential? {
        return users.find { it.username == username && it.password == password }
    }
}