package com.example.gestionventas.ui.venta

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestionventas.ui.convenio.ConvenioViewModel
import com.example.gestionventas.ui.theme.utils.CameraPermissionHelper
import com.example.gestionventas.ui.theme.utils.QrScanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentaFormScreen(
    ventaId: Long?,
    onGuardado: () -> Unit,
    vm: VentaViewModel = viewModel()
) {
    val state = vm.uiState
    val context = LocalContext.current
    val convenioVm: ConvenioViewModel = viewModel()

    // Cargar convenios desde la API
    LaunchedEffect(Unit) { convenioVm.cargarConvenios() }
    var expanded by remember { mutableStateOf(false) }
    val convenios = convenioVm.uiState.convenios
    val convenioCargando = convenioVm.uiState.cargando
    val convenioError = convenioVm.uiState.error

    var mostrarQr by remember { mutableStateOf(false) }
    var tienePermiso by remember {
        mutableStateOf(CameraPermissionHelper.hasCameraPermission(context))
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        tienePermiso = granted
        if (granted) mostrarQr = true
    }

    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { vm.onRespaldoCapturado(it.toString()) }
    }

    LaunchedEffect(ventaId) { ventaId?.let { vm.cargarVenta(it) } }

    LaunchedEffect(state.guardadoExitosamente) {
        if (state.guardadoExitosamente) {
            onGuardado()
            vm.resetGuardado()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (ventaId == null) "Nueva Venta" else "Editar Venta") }) }
    ) { pad ->
        Column(
            Modifier
                .padding(pad)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {


            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = {
                    if (convenios.isNotEmpty()) expanded = !expanded
                }
            ) {
                OutlinedTextField(
                    value = state.tipoServicio,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Convenio / Servicio") },
                    isError = state.tipoServicioError != null,
                    supportingText = {
                        when {
                            convenioCargando -> Text("Cargando convenios...")
                            convenioError != null -> Text(convenioError, color = MaterialTheme.colorScheme.error)
                            state.tipoServicioError != null -> Text(state.tipoServicioError!!)
                            else -> Text("Toca para seleccionar")
                        }
                    },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    convenios.forEach { convenio ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(convenio.nombre)
                                    Text(
                                        convenio.tipo,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                vm.onConvenioSeleccionado(convenio.id, convenio.nombre)
                                expanded = false
                            }
                        )
                    }
                }
            }


            OutlinedTextField(
                value = state.fechaOperacion,
                onValueChange = vm::onFechaChange,
                label = { Text("Fecha (dd/mm/aaaa)") },
                isError = state.fechaError != null,
                supportingText = { Text(state.fechaError ?: "") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.cliente,
                onValueChange = vm::onClienteChange,
                label = { Text("Cliente") },
                isError = state.clienteError != null,
                supportingText = { Text(state.clienteError ?: "") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.monto,
                onValueChange = vm::onMontoChange,
                label = { Text("Monto") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = state.montoError != null,
                supportingText = { Text(state.montoError ?: "") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.codigoAutorizacion,
                onValueChange = vm::onCodigoChange,
                label = { Text("Código de autorización") },
                isError = state.codigoError != null,
                supportingText = { Text(state.codigoError ?: "") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.observaciones,
                onValueChange = vm::onObservacionesChange,
                label = { Text("Observaciones") },
                modifier = Modifier.fillMaxWidth()
            )


            Button(
                onClick = { launcherGaleria.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.respaldoUri == null) "Adjuntar comprobante (boleta/vale)" else "Comprobante adjunto")
            }

            // QR
            Button(
                onClick = {
                    if (tienePermiso) mostrarQr = true
                    else permisoLauncher.launch(Manifest.permission.CAMERA)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Escanear QR del código")
            }

            if (mostrarQr && tienePermiso) {
                Text("Enfoca el QR en el recuadro", modifier = Modifier.align(Alignment.CenterHorizontally))
                Box(Modifier.fillMaxWidth().height(300.dp)) {
                    QrScanner(
                        onQrCodeScanned = { codigo ->
                            vm.onCodigoChange(codigo)
                            mostrarQr = false
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                TextButton(onClick = { mostrarQr = false }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancelar escaneo")
                }
            }

            Button(
                onClick = vm::validarYGuardar,
                enabled = !state.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.guardando) "Guardando..." else "Guardar")
            }
        }
    }
}