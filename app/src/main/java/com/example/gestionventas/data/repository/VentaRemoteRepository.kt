package com.example.gestionventas.data.repository

import com.example.gestionventas.data.remote.VentaApiService
import com.example.gestionventas.data.remote.VentaRemota
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class VentaRemoteRepository {

    private val api: VentaApiService = Retrofit.Builder()

        .baseUrl("http://localhost:8080/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(VentaApiService::class.java)

    suspend fun enviarVenta(venta: VentaRemota) {
        api.subirVenta(venta)
    }
    suspend fun obtenerVentasDeH2(): List<VentaRemota> {
        return api.obtenerVentasRemotas()
    }
    suspend fun actualizarEstado(
        codigoAutorizacion: String,
        nuevoEstado: String
    ) {
        val venta = api.obtenerVentasRemotas()
            .singleOrNull {
                it.codigoAutorizacion == codigoAutorizacion
            } ?: error("No se encontró una venta única en H2")

        val id = requireNotNull(venta.id)

        api.actualizarVenta(
            id,
            venta.copy(estado = nuevoEstado)
        )
    }
    suspend fun eliminarVentaDeH2(codigoAutorizacion: String) {
        val venta = api.obtenerVentasRemotas()
            .singleOrNull {
                it.codigoAutorizacion == codigoAutorizacion
            } ?: error("No se encontró una venta única en H2")

        val id = requireNotNull(venta.id)

        api.eliminarVenta(id)
    }
}