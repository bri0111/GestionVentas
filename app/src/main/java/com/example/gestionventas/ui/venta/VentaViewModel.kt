package com.example.gestionventas.ui.venta


import android.widget.Toast
import kotlinx.coroutines.CancellationException
import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestionventas.data.local.AppDatabase
import com.example.gestionventas.data.local.UserRole
import com.example.gestionventas.data.local.VentaEntity
import com.example.gestionventas.data.remote.VentaRemota
import com.example.gestionventas.data.repository.SessionManager
import com.example.gestionventas.data.repository.VentaRemoteRepository
import com.example.gestionventas.data.repository.VentaRepository

import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VentaViewModel(app: Application) : AndroidViewModel(app) {

    var ventaBuscada by mutableStateOf<VentaEntity?>(null)
        private set

    var errorBusqueda by mutableStateOf<String?>(null)
        private set
    private val repo = VentaRepository(AppDatabase.getInstance(app).ventaDao())

    var uiState by mutableStateOf(VentaUiState())
        private set

    // Lista filtrada por rol
    val ventas: StateFlow<List<VentaEntity>> = when (SessionManager.rolUsuario) {
        UserRole.VENDEDOR -> repo.obtenerPorVendedor(SessionManager.usernameActual)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        UserRole.ENCARGADO -> repo.obtenerTodas()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    private var ventaIdActual: Long? = null

    fun onTipoServicioChange(v: String) {
        uiState = uiState.copy(tipoServicio = v, tipoServicioError = null)
    }

    fun onFechaChange(v: String) {
        uiState = uiState.copy(fechaOperacion = v, fechaError = null)
    }

    fun onClienteChange(v: String) {
        uiState = uiState.copy(cliente = v, clienteError = null)
    }

    fun onMontoChange(v: String) {
        uiState = uiState.copy(monto = v, montoError = null)
    }

    fun onCodigoChange(v: String) {
        uiState = uiState.copy(codigoAutorizacion = v, codigoError = null)
    }



    fun onRespaldoCapturado(uri: String) {
        uiState = uiState.copy(respaldoUri = uri)
    }




    fun cargarVenta(id: Long) {
        viewModelScope.launch {
            repo.obtenerVenta(id)?.let { v ->
                ventaIdActual = v.id
                uiState = uiState.copy(
                    tipoServicio = v.tipoServicio,
                    fechaOperacion = v.fechaOperacion,
                    cliente = v.cliente,
                    monto = v.monto.toString(),
                    codigoAutorizacion = v.codigoAutorizacion,
                    respaldoUri = v.respaldoUri,
                    estado = v.estado
                )
            }
        }
    }

    fun validarYGuardar() {
        val s = uiState

        val tipoErr = if (s.tipoServicio.isBlank()) "Requerido" else null
        val fechaErr = if (s.fechaOperacion.isBlank()) "Requerido" else null
        val clienteErr = if (s.cliente.isBlank()) "Requerido" else null


        val montoD = s.monto.toDoubleOrNull()

        val montoErr = if (montoD == null || montoD <= 0) "Debe ser numérico > 0" else null
        val codErr = if (s.codigoAutorizacion.isBlank()) "Requerido" else null

        if (tipoErr != null || fechaErr != null || clienteErr != null ||
            montoErr != null || codErr != null
        ) {
            uiState = s.copy(
                tipoServicioError = tipoErr,
                fechaError = fechaErr,
                clienteError = clienteErr,
                montoError = montoErr,
                codigoError = codErr

            )
            return
        }

        viewModelScope.launch {
            if (repo.existeCodigo(s.codigoAutorizacion, ventaIdActual ?: -1L)) {
                uiState = uiState.copy(codigoError = "Código duplicado")
                return@launch
            }
            uiState = uiState.copy(guardando = true)

            val entity = VentaEntity(
                id = ventaIdActual ?: 0L,
                tipoServicio = s.tipoServicio,
                fechaOperacion = s.fechaOperacion,
                cliente = s.cliente,
                monto = montoD!!,
                codigoAutorizacion = s.codigoAutorizacion,
                respaldoUri = s.respaldoUri,
                estado = if (ventaIdActual == null) "En revisión" else s.estado,
                vendedorUsername = SessionManager.usernameActual
            )

            if (ventaIdActual == null) repo.guardar(entity) else repo.actualizar(entity)


            try {
                val ventaRemota = VentaRemota(
                    tipoServicio = entity.tipoServicio,
                    fechaOperacion = entity.fechaOperacion,
                    cliente = entity.cliente,
                    monto = entity.monto,
                    codigoAutorizacion = entity.codigoAutorizacion,
                    estado = entity.estado,
                    vendedorUsername = entity.vendedorUsername
                )

                VentaRemoteRepository().enviarVenta(ventaRemota)

            } catch (e: Exception) {

                println("Error de conexión con H2: ${e.message}")
            }

            uiState = uiState.copy(guardando = false, guardadoExitosamente = true)
        }
    }

    fun resetGuardado() {
        uiState = uiState.copy(guardadoExitosamente = false)
    }

    fun eliminarVenta(id: Long) {
        viewModelScope.launch {
            try {
                val venta = repo.obtenerVenta(id)
                    ?: error("Venta no encontrada")

                VentaRemoteRepository().eliminarVentaDeH2(
                    venta.codigoAutorizacion
                )

                repo.eliminar(id)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(
                    getApplication<Application>(),
                    "Error al eliminar: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun cambiarEstado(id: Long, nuevoEstado: String) {
        viewModelScope.launch {
            try {
                val venta = repo.obtenerVenta(id)
                    ?: error("Venta no encontrada")

                VentaRemoteRepository().actualizarEstado(
                    venta.codigoAutorizacion,
                    nuevoEstado
                )

                repo.cambiarEstado(id, nuevoEstado)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(
                    getApplication<Application>(),
                    "Error al actualizar: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }


    fun buscarPorCodigo(codigo: String) {
        viewModelScope.launch {
            errorBusqueda = null
            ventaBuscada = null
            if (codigo.isBlank()) {
                errorBusqueda = "Ingresa un código"
                return@launch
            }
            val venta = repo.obtenerPorCodigo(codigo)
            if (venta != null) {
                ventaBuscada = venta
            } else {
                errorBusqueda = "No se encontró ninguna venta con ese código"
            }
        }
    }

    fun limpiarBusqueda() {
        ventaBuscada = null
        errorBusqueda = null
    }
    fun sincronizarDesdeH2() {
        viewModelScope.launch {
            try {
                val ventasRemotas =
                    VentaRemoteRepository().obtenerVentasDeH2()

                ventasRemotas.forEach { remota ->

                    val existente =
                        repo.obtenerPorCodigo(remota.codigoAutorizacion)

                    val entity = existente?.copy(
                        tipoServicio = remota.tipoServicio,
                        fechaOperacion = remota.fechaOperacion,
                        cliente = remota.cliente,
                        monto = remota.monto,
                        estado = remota.estado,
                        vendedorUsername = remota.vendedorUsername
                    ) ?: VentaEntity(
                        tipoServicio = remota.tipoServicio,
                        fechaOperacion = remota.fechaOperacion,
                        cliente = remota.cliente,
                        monto = remota.monto,
                        codigoAutorizacion = remota.codigoAutorizacion,
                        estado = remota.estado,
                        vendedorUsername = remota.vendedorUsername
                    )

                    if (existente == null) {
                        repo.guardar(entity)
                    } else {
                        repo.actualizar(entity)
                    }
                }

                Toast.makeText(
                    getApplication<Application>(),
                    "Ventas sincronizadas correctamente",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(
                    getApplication<Application>(),
                    "Error al sincronizar: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}