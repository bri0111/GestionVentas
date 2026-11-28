package com.example.api

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

// Modelo de datos
data class Convenio(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val tipo: String,       // "Dental", "Automotriz", "Veterinario"
    val activo: Boolean = true
)

@RestController
@RequestMapping("/api")
class ConvenioController {

    @GetMapping("/convenios")
    fun getConvenios(): List<Convenio> {
        return listOf(
            Convenio(
                id = 1,
                nombre = "Convenio Dental Plus",
                descripcion = "Cobertura dental básica y ortodoncia",
                tipo = "Dental"
            ),
            Convenio(
                id = 2,
                nombre = "AutoSeguro Total",
                descripcion = "Seguro automotriz con grúa y taller",
                tipo = "Automotriz"
            ),
            Convenio(
                id = 3,
                nombre = "VetCare Premium",
                descripcion = "Consultas veterinarias y vacunas",
                tipo = "Veterinario"
            ),
            Convenio(
                id = 4,
                nombre = "Dental Familiar",
                descripcion = "Plan familiar con descuentos",
                tipo = "Dental"
            ),
            Convenio(
                id = 5,
                nombre = "MotoProtección",
                descripcion = "Seguro para motocicletas",
                tipo = "Automotriz"
            )
        )
    }

    // Endpoint para consultar un convenio específico por ID
    @GetMapping("/convenios/{id}")
    fun getConvenioPorId(id: Int): Convenio? {
        return getConvenios().find { it.id == id }
    }

    // Endpoint para filtrar por tipo
    @GetMapping("/convenios/tipo/{tipo}")
    fun getConveniosPorTipo(tipo: String): List<Convenio> {
        return getConvenios().filter { it.tipo.equals(tipo, ignoreCase = true) }
    }
}