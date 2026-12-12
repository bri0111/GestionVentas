package com.example.gestionventas.ui.indicador

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestionventas.data.repository.IndicadorRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class IndicadorViewModel : ViewModel() {

    private val repo = IndicadorRepository()

    var valorUF by mutableStateOf<Double?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun cargarUF() {
        viewModelScope.launch {
            cargando = true
            error = null

            try {
                valorUF = repo.obtenerValorUF()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = "No se pudo obtener la UF"
            } finally {
                cargando = false
            }
        }
    }
}