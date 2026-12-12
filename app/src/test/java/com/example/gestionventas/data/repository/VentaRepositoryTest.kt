package com.example.gestionventas.data.repository

import com.example.gestionventas.data.remote.VentaApiService
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class VentaRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: VentaApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VentaApiService::class.java)
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `debe devolver las ventas cuando la API responde OK`() = runTest {

        val jsonResponse = """
            [
                {
                    "id": 1,
                    "tipoServicio": "dentista",
                    "fechaOperacion": "11/12/2026",
                    "cliente": "Valentina",
                    "monto": 17000.0,
                    "codigoAutorizacion": "567",
                    "estado": "Validada",
                    "vendedorUsername": "vendedor1"
                }
            ]
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setBody(jsonResponse)
                .setResponseCode(200)
        )

        val ventas = apiService.obtenerVentasRemotas()

        assertEquals(1, ventas.size)
        assertEquals("Valentina", ventas[0].cliente)
        assertEquals("Validada", ventas[0].estado)
        assertEquals(17000.0, ventas[0].monto, 0.01)

        val request = mockWebServer.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/ventas", request.path)
    }
}