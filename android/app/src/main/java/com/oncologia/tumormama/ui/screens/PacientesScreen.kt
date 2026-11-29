package com.oncologia.tumormama.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oncologia.tumormama.domain.model.PacienteResumen
import com.oncologia.tumormama.ui.components.EmptyStateView
import com.oncologia.tumormama.ui.components.ErrorStateView
import com.oncologia.tumormama.ui.components.LoadingStateView
import com.oncologia.tumormama.ui.viewmodel.PacientesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PacientesScreen(
    onVerDetalle: (Int) -> Unit,
    onAgregarPaciente: () -> Unit,
    onEditarPaciente: (Int) -> Unit,
    viewModel: PacientesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var pacienteAEliminar by remember { mutableStateOf<PacienteResumen?>(null) }

    LaunchedEffect(state.mensajeSnackbar) {
        state.mensajeSnackbar?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.limpiarSnackbar()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAgregarPaciente,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Agregar paciente") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = state.consultaBusqueda,
                onValueChange = viewModel::onBusquedaChanged,
                placeholder = { Text("Buscar por nombre, edad, mama, estadio, recidiva...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar pacientes") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )

            PullToRefreshBox(
                isRefreshing = state.refrescando,
                onRefresh = { viewModel.cargarPacientes(esRefresh = true) },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    state.cargando && state.pacientes.isEmpty() -> {
                        LoadingStateView("Cargando cohorte de pacientes...")
                    }
                    state.error != null && state.pacientes.isEmpty() -> {
                        ErrorStateView(
                            mensaje = state.error ?: "Error desconocido",
                            onRetry = { viewModel.cargarPacientes() }
                        )
                    }
                    state.pacientesFiltrados.isEmpty() -> {
                        EmptyStateView(
                            titulo = "Sin pacientes registrados",
                            subtitulo = "No hay expedientes que coincidan con el criterio actual."
                        )
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.pacientesFiltrados, key = { it.id ?: it.hashCode() }) { p ->
                                PacienteCard(
                                    paciente = p,
                                    esAdministrador = state.esAdministrador,
                                    onClick = { p.id?.let(onVerDetalle) },
                                    onEditar = { p.id?.let(onEditarPaciente) },
                                    onEliminar = { pacienteAEliminar = p }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pacienteAEliminar?.let { target ->
        AlertDialog(
            onDismissRequest = { pacienteAEliminar = null },
            title = { Text("Confirmar eliminación") },
            text = {
                Text("¿Desea eliminar permanentemente el registro de ${target.nombreCompleto}? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        target.id?.let(viewModel::eliminarPaciente)
                        pacienteAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pacienteAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun PacienteCard(
    paciente: PacienteResumen,
    esAdministrador: Boolean,
    onClick: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = paciente.nombreCompleto,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Edad: ${paciente.edad ?: "-"} años · ${paciente.mamaAfectada ?: "-"} · ${paciente.cuadranteAfectado ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = paciente.estadioT ?: "Sin T",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vital: ${paciente.estadoVital ?: "No reg."}  |  Recidiva: ${paciente.recidivaTumoral ?: "No reg."}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (paciente.recidivaTumoral == "Sí") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                )

                if (esAdministrador) {
                    Row {
                        IconButton(
                            onClick = onEditar,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar ${paciente.nombreCompleto}",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(
                            onClick = onEliminar,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar ${paciente.nombreCompleto}",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
