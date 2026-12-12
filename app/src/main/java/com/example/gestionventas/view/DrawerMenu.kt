package com.example.gestionventas.view

import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestionventas.ui.indicador.IndicadorViewModel
import androidx.compose.material3.Card
import java.util.Locale
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.gestionventas.data.local.UserRole

import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawerMenu(rol: UserRole, navController: NavController) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Gestión de Ventas",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )

                ListItem(
                    headlineContent = { Text(if (rol == UserRole.ENCARGADO) "Encargado" else "Vendedor") },
                    supportingContent = { Text("Perfil activo") },
                    leadingContent = { Icon(Icons.Default.Person, contentDescription = null) }
                )

                HorizontalDivider()

                NavigationDrawerItem(
                    label = { Text("Ventas") },
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("listaVentas/${rol.name}")
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Spacer(Modifier.weight(1f))

                HorizontalDivider()

                NavigationDrawerItem(
                    label = { Text("Cerrar Sesión") },
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Spacer(Modifier.height(16.dp))
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Menú Principal") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.List, contentDescription = "Abrir menú")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Bienvenido, ${if (rol == UserRole.ENCARGADO) "Encargado" else "Vendedor"}",
                    style = MaterialTheme.typography.headlineSmall
                )
                val indicadorVM: IndicadorViewModel = viewModel()

                LaunchedEffect(Unit) {
                    indicadorVM.cargarUF()
                }

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Indicador económico",
                            style = MaterialTheme.typography.titleMedium
                        )

                        when {
                            indicadorVM.cargando -> {
                                Text("Cargando UF...")
                            }

                            indicadorVM.error != null -> {
                                Text(indicadorVM.error.orEmpty())
                            }

                            else -> {
                                indicadorVM.valorUF?.let { valor ->
                                    Text(
                                        "UF: $" + String.format(
                                            Locale("es", "CL"),
                                            "%,.2f",
                                            valor
                                        ),
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                }
                            }
                        }

                        Text("Fuente: mindicador.cl")
                    }
                }
                Button(
                    onClick = { navController.navigate("listaVentas/${rol.name}") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ir a Ventas")
                }
            }
        }
    }
}