package com.oncologia.tumormama.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oncologia.tumormama.domain.model.CatalogosClinicos
import com.oncologia.tumormama.domain.model.UsuarioDto
import com.oncologia.tumormama.ui.components.ClinicalSegmentedField
import com.oncologia.tumormama.ui.components.ErrorStateView
import com.oncologia.tumormama.ui.components.LoadingStateView
import com.oncologia.tumormama.ui.viewmodel.UsuariosViewModel

@Composable
fun UsuariosScreen(
    viewModel: UsuariosViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var usuarioEditando by remember { mutableStateOf<UsuarioDto?>(null) }
    var mostrarDialogoNuevo by remember { mutableStateOf(false) }
    var usuarioEliminar by remember { mutableStateOf<UsuarioDto?>(null) }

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
            FloatingActionButton(
                onClick = { mostrarDialogoNuevo = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo usuario")
            }
        }
    ) { padding ->
        when {
            state.cargando && state.usuarios.isEmpty() -> LoadingStateView("Cargando usuarios...")
            state.error != null && state.usuarios.isEmpty() -> ErrorStateView(state.error!!, viewModel::cargarUsuarios)
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.usuarios, key = { it.id ?: it.hashCode() }) { u ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.nombre ?: "-", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "@${u.usuario ?: "-"} · ${u.rol ?: "-"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    u.creado?.let {
                                        Text(
                                            text = "Creado: $it",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = { usuarioEditando = u },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar usuario ${u.usuario}")
                                    }
                                    IconButton(
                                        onClick = { usuarioEliminar = u },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar usuario ${u.usuario}",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoNuevo || usuarioEditando != null) {
        UsuarioEditorDialog(
            inicial = usuarioEditando,
            onDismiss = {
                mostrarDialogoNuevo = false
                usuarioEditando = null
            },
            onGuardar = { id, usuario, nombre, pass, pass2, rol ->
                viewModel.validarYGuardarUsuario(id, usuario, nombre, pass, pass2, rol) {
                    mostrarDialogoNuevo = false
                    usuarioEditando = null
                }
            }
        )
    }

    usuarioEliminar?.let { target ->
        AlertDialog(
            onDismissRequest = { usuarioEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Eliminar la cuenta @${target.usuario} (${target.nombre})?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarUsuario(target)
                    usuarioEliminar = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { usuarioEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun UsuarioEditorDialog(
    inicial: UsuarioDto?,
    onDismiss: () -> Unit,
    onGuardar: (Int?, String, String, String, String, String) -> String?
) {
    var usuario by remember { mutableStateOf(inicial?.usuario.orEmpty()) }
    var nombre by remember { mutableStateOf(inicial?.nombre.orEmpty()) }
    var password by remember { mutableStateOf("") }
    var password2 by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf(inicial?.rol ?: "Usuario") }
    var errorLocal by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (inicial == null) "Nuevo Usuario" else "Editar Usuario") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = usuario,
                    onValueChange = { usuario = it; errorLocal = null },
                    label = { Text("Usuario (3-50, A-Za-z0-9._-)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it.take(100); errorLocal = null },
                    label = { Text("Nombre completo (≤100)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorLocal = null },
                    label = {
                        Text(if (inicial == null) "Contraseña (6-72)" else "Nueva contraseña (vacía = conservar)")
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
                OutlinedTextField(
                    value = password2,
                    onValueChange = { password2 = it; errorLocal = null },
                    label = { Text("Confirmar contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
                ClinicalSegmentedField(
                    label = "Rol",
                    value = rol,
                    options = CatalogosClinicos.roles,
                    onSelected = { if (it.isNotBlank()) rol = it },
                    allowDeselect = false
                )
                if (errorLocal != null) {
                    Text(errorLocal!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                errorLocal = onGuardar(inicial?.id, usuario, nombre, password, password2, rol)
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
