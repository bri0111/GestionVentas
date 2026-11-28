package com.example.gestionventas.data.repository

import com.example.gestionventas.data.local.UserRole


object SessionManager {
    var rolUsuario: UserRole = UserRole.VENDEDOR
    var usernameActual: String = ""
}