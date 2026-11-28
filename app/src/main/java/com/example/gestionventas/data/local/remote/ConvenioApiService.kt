package com.example.gestionventas.data.local.remote

import retrofit2.http.GET

interface ConvenioApiService {
    @GET("api/convenios") // <-- cambia por tu endpoint real
    suspend fun obtenerConvenios(): List<Convenio>
}