package com.example.gestionventas.ui.venta

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestionventas.data.local.UserRole
import com.example.gestionventas.data.local.VentaEntity


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaVentasScreen(
    onNuevaVenta: () -> Unit,
    onEditarVenta: (Long) -> Unit,
    rolUsuario: UserRole,
    vm: VentaViewModel = viewModel()
) {
    val ventas by vm.ventas.collectAsState()

    var textoBusqueda by remember { mutableStateOf("") }
    val ventasFiltradas by remember(ventas, textoBusqueda) {
        derivedStateOf {
            if (textoBusqueda.isBlank()) ventas
            else ventas.filter {
                it.codigoAutorizacion.contains(textoBusqueda, ignoreCase = true) ||
                        it.cliente.contains(textoBusqueda, ignoreCase = true) ||
                        it.estado.contains(textoBusqueda, ignoreCase = true)
            }
        }
    }

    var ventaAEliminar by remember { mutableStateOf<Long?>(null) }
    var ventaAValidar by remember { mutableStateOf<VentaEntity?>(null) }


    if (ventaAEliminar != null) {
        AlertDialog(
            onDismissRequest = { ventaAEliminar = null },
            title = { Text("Eliminar Venta") },
            text = { Text("¿Eliminar esta venta? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    ventaAEliminar?.let { vm.eliminarVenta(it) }
                    ventaAEliminar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { ventaAEliminar = null }) { Text("Cancelar") } }
        )
    }


    if (ventaAValidar != null) {
        AlertDialog(
            onDismissRequest = { ventaAValidar = null },
            title = { Text("Validar Operación") },
            text = {
                Column {
                    Text("¿Qué acción deseas realizar?")
                    Spacer(Modifier.height(8.dp))
                    Text("Código: ${ventaAValidar!!.codigoAutorizacion}", fontWeight = FontWeight.Bold)
                    Text("Cliente: ${ventaAValidar!!.cliente}")
                    Text("Monto: $${ventaAValidar!!.monto}")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.cambiarEstado(ventaAValidar!!.id, "Validada")
                    ventaAValidar = null
                }) { Text("Aprobar") }
            },
            dismissButton = {
                TextButton(onClick = {
                    vm.cambiarEstado(ventaAValidar!!.id, "Rechazada")
                    ventaAValidar = null
                }) { Text("Rechazar", color = MaterialTheme.colorScheme.error) }
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (rolUsuario == UserRole.ENCARGADO) "Validar Ventas" else "Mis Ventas") }) },
        floatingActionButton = {
            if (rolUsuario == UserRole.VENDEDOR) {
                FloatingActionButton(onClick = onNuevaVenta) { Text("+") }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { textoBusqueda = it },
                label = { Text(if (rolUsuario == UserRole.ENCARGADO) "Buscar por código, cliente o estado" else "Buscar en mis ventas") },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                singleLine = true
            )

            if (ventasFiltradas.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay ventas registradas")
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ventasFiltradas) { v ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f).clickable {
                                        if (v.estado == "En revisión" && rolUsuario == UserRole.VENDEDOR) {
                                            onEditarVenta(v.id)
                                        }
                                    }
                                ) {
                                    Text("Código: ${v.codigoAutorizacion}", style = MaterialTheme.typography.titleMedium)
                                    Text("Cliente: ${v.cliente}")
                                    Text("Monto: $${v.monto}")
                                    Text("Estado: ${v.estado}", fontWeight = FontWeight.Bold)
                                    if (rolUsuario == UserRole.ENCARGADO) {
                                        Text("Vendedor: ${v.vendedorUsername}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }

                                if (rolUsuario == UserRole.ENCARGADO && v.estado == "En revisión") {
                                    Button(onClick = { ventaAValidar = v }) { Text("Validar") }
                                } else if (rolUsuario == UserRole.VENDEDOR && v.estado != "Validada") {
                                    IconButton(onClick = { ventaAEliminar = v.id }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}