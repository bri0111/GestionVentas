package com.example.gestionventas.data.repository

import com.example.gestionventas.data.local.remote.Convenio
import com.example.gestionventas.data.local.remote.ConvenioApiService


import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ConvenioRepository {

    private val api: ConvenioApiService = Retrofit.Builder()
        .baseUrl("http://localhost:8080/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ConvenioApiService::class.java)

    suspend fun obtenerConvenios(): List<Convenio> {
        return api.obtenerConvenios()
    }
}