package com.example.gestionventas.ui.venta

import android.app.Application
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VentaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: VentaViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        val app = mockk<Application>(relaxed = true)
        viewModel = VentaViewModel(app)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cuando el monto es invalido, debe mostrar error y no guardar`() = runTest {

        viewModel.onTipoServicioChange("Convenio Dental")
        viewModel.onFechaChange("15/05/2026")
        viewModel.onClienteChange("Juan Perez")
        viewModel.onMontoChange("0") // Monto inválido
        viewModel.onCodigoChange("AUT-123")


        viewModel.validarYGuardar()


        assertNotNull(viewModel.uiState.montoError)
        assertFalse(viewModel.uiState.guardando)
        assertFalse(viewModel.uiState.guardadoExitosamente)
    }

    @Test
    fun `cuando el codigo esta duplicado, debe mostrar error de codigo`() = runTest {

    }
}