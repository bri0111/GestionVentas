package com.example.gestionventas.data.remote

import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET


data class VentaRemota(
    val tipoServicio: String,
    val fechaOperacion: String,
    val cliente: String,
    val monto: Double,
    val codigoAutorizacion: String,
    val estado: String,
    val vendedorUsername: String,
    val id: Long? = null
)

interface VentaApiService {
    @POST("api/ventas")
    suspend fun subirVenta(@Body venta: VentaRemota): VentaRemota

    @GET("api/ventas")
    suspend fun obtenerVentasRemotas(): List<VentaRemota>

    @PUT("api/ventas/{id}")
    suspend fun actualizarVenta(
        @Path("id") id: Long,
        @Body venta: VentaRemota
    ): VentaRemota

    @DELETE("api/ventas/{id}")
    suspend fun eliminarVenta(
        @Path("id") id: Long
    ): Unit
}
