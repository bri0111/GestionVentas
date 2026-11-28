package com.example.gestionventas.ui.convenio

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestionventas.data.local.remote.Convenio
import com.example.gestionventas.data.repository.ConvenioRepository
import kotlinx.coroutines.launch

data class ConvenioUiState(
    val convenios: List<Convenio> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

class ConvenioViewModel(
    private val repo: ConvenioRepository = ConvenioRepository()
) : ViewModel() {

    var uiState by mutableStateOf(ConvenioUiState())
        private set

    fun cargarConvenios() {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)
            try {
                val lista = repo.obtenerConvenios()
                uiState = uiState.copy(convenios = lista, cargando = false)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    error = "No se pudieron cargar los convenios: ${e.message}",
                    cargando = false
                )
            }
        }
    }
}