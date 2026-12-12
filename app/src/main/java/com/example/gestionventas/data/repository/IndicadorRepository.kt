package com.example.gestionventas.data.repository

import com.example.gestionventas.data.remote.IndicadorApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class IndicadorRepository {

    private val api = Retrofit.Builder()
        .baseUrl("https://mindicador.cl/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(IndicadorApiService::class.java)

    suspend fun obtenerValorUF(): Double {
        return api.obtenerUF().serie.firstOrNull()?.valor
            ?: error("No hay valores disponibles")
    }
}