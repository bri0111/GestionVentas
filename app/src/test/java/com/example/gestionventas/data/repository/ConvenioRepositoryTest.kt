package com.example.gestionventas.data.repository

import com.example.gestionventas.data.local.remote.ConvenioApiService
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ConvenioRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ConvenioApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ConvenioApiService::class.java)
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `debe devolver la lista de convenios cuando la api responde ok`() = runTest {

        val jsonResponse = """
            [
              {"id": 1, "nombre": "Dental Plus", "descripcion": "Cobertura", "tipo": "Dental"},
              {"id": 2, "nombre": "AutoSeguro", "descripcion": "Auto", "tipo": "Automotriz"}
            ]
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setBody(jsonResponse).setResponseCode(200))


        val convenios = apiService.obtenerConvenios()


        assertEquals(2, convenios.size)
        assertEquals("Dental Plus", convenios[0].nombre)
        assertEquals("Automotriz", convenios[1].tipo)
    }
}