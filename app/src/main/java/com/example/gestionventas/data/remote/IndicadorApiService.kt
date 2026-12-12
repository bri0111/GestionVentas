package com.example.gestionventas.data.remote

import retrofit2.http.GET

data class IndicadorResponse(
    val codigo: String,
    val nombre: String,
    val serie: List<IndicadorValor>
)

data class IndicadorValor(
    val fecha: String,
    val valor: Double
)

interface IndicadorApiService {

    @GET("api/uf")
    suspend fun obtenerUF(): IndicadorResponse
}