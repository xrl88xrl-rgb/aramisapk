package com.oncologia.tumormama.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.oncologia.tumormama.R
import com.oncologia.tumormama.data.local.SessionManager
import com.oncologia.tumormama.data.repository.AuthRepository
import com.oncologia.tumormama.domain.risk.ResultadoRiesgoRecidiva
import com.oncologia.tumormama.ui.screens.AyudaScreen
import com.oncologia.tumormama.ui.screens.DetalleCalculoDialog
import com.oncologia.tumormama.ui.screens.DocumentacionScreen
import com.oncologia.tumormama.ui.screens.LoginScreen
import com.oncologia.tumormama.ui.screens.PacienteDetalleScreen
import com.oncologia.tumormama.ui.screens.PacienteFormScreen
import com.oncologia.tumormama.ui.screens.PacientesScreen
import com.oncologia.tumormama.ui.screens.RiesgoRecidivaScreen
import com.oncologia.tumormama.ui.screens.UsuariosScreen
import kotlinx.coroutines.launch

object Rutas {
    const val PACIENTES = "pacientes"
    const val RIESGO = "riesgo"
    const val USUARIOS = "usuarios"
    const val DOCUMENTACION = "documentacion"
    const val AYUDA = "ayuda"
    const val DETALLE = "paciente/{pacienteId}"
    const val FORM = "formulario/{pacienteId}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TumorMamaRoot(
    sessionManager: SessionManager,
    authRepository: AuthRepository,
    bloqueadoPorInactividad: Boolean,
    onDesbloquearConBiometria: () -> Unit,
    onSolicitarCerrarSesion: () -> Unit
) {
    val sesion by sessionManager.sesion.collectAsStateWithLifecycle()
    var avisoLogin by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        sessionManager.sesionExpiradaEvento.collect { msg ->
            avisoLogin = msg
        }
    }

    if (!sesion.autenticado) {
        LoginScreen(mensajeAviso = avisoLogin)
        return
    }

    if (bloqueadoPorInactividad) {
        InactivityLockScreen(
            nombreUsuario = sesion.nombre,
            biometriaActiva = sessionManager.isBiometricEnabled(),
            onDesbloquearBiometria = onDesbloquearConBiometria,
            onCerrarSesion = onSolicitarCerrarSesion
        )
        return
    }

    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route ?: Rutas.PACIENTES
    var riesgoDetalleModal by remember { mutableStateOf<ResultadoRiesgoRecidiva?>(null) }
    var biometriaHabilitada by remember { mutableStateOf(sessionManager.isBiometricEnabled()) }

    val pantallasConDrawer = setOf(Rutas.PACIENTES, Rutas.RIESGO, Rutas.USUARIOS, Rutas.DOCUMENTACION, Rutas.AYUDA)
    val esPantallaRaiz = rutaActual in pantallasConDrawer

    val tituloActual = when {
        rutaActual == Rutas.PACIENTES -> "Pacientes"
        rutaActual == Rutas.RIESGO -> "Riesgo de recidiva"
        rutaActual == Rutas.USUARIOS -> "Usuarios"
        rutaActual == Rutas.DOCUMENTACION -> "Documentación"
        rutaActual == Rutas.AYUDA -> "Ayuda"
        rutaActual.startsWith("paciente/") -> "Ficha Clínica"
        rutaActual.startsWith("formulario/") -> "Formulario Oncológico"
        else -> stringResource(R.string.app_name)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = esPantallaRaiz,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_pink_ribbon),
                            contentDescription = "Cinta rosa",
                            modifier = Modifier.size(40.dp)
                        )
                        Column {
                            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium)
                            Text("${sesion.nombre} (${sesion.rol})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Pacientes") },
                    selected = rutaActual == Rutas.PACIENTES,
                    icon = { Icon(Icons.Default.People, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Rutas.PACIENTES) { popUpTo(Rutas.PACIENTES) { inclusive = true } }
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Riesgo de recidiva") },
                    selected = rutaActual == Rutas.RIESGO,
                    icon = { Icon(Icons.Default.Analytics, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Rutas.RIESGO) { launchSingleTop = true }
                    }
                )
                if (sesion.esAdministrador) {
                    NavigationDrawerItem(
                        label = { Text("Usuarios") },
                        selected = rutaActual == Rutas.USUARIOS,
                        icon = { Icon(Icons.Default.Group, contentDescription = null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(Rutas.USUARIOS) { launchSingleTop = true }
                        }
                    )
                }
                NavigationDrawerItem(
                    label = { Text("Documentación") },
                    selected = rutaActual == Rutas.DOCUMENTACION,
                    icon = { Icon(Icons.Default.Description, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Rutas.DOCUMENTACION) { launchSingleTop = true }
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Ayuda") },
                    selected = rutaActual == Rutas.AYUDA,
                    icon = { Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Rutas.AYUDA) { launchSingleTop = true }
                    }
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bloqueo biométrico", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = biometriaHabilitada,
                        onCheckedChange = { enabled ->
                            biometriaHabilitada = enabled
                            sessionManager.setBiometricEnabled(enabled)
                        }
                    )
                }

                NavigationDrawerItem(
                    label = { Text("Cerrar sesión") },
                    selected = false,
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            avisoLogin = null
                            authRepository.logout()
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(tituloActual) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    navigationIcon = {
                        if (esPantallaRaiz) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Abrir menú de navegación")
                            }
                        } else {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Rutas.PACIENTES,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Rutas.PACIENTES) {
                    PacientesScreen(
                        onVerDetalle = { id -> navController.navigate("paciente/$id") },
                        onAgregarPaciente = { navController.navigate("formulario/0") },
                        onEditarPaciente = { id -> navController.navigate("formulario/$id") }
                    )
                }
                composable(Rutas.RIESGO) {
                    RiesgoRecidivaScreen()
                }
                composable(Rutas.USUARIOS) {
                    if (sesion.esAdministrador) {
                        UsuariosScreen()
                    } else {
                        PacientesScreen(
                            onVerDetalle = { id -> navController.navigate("paciente/$id") },
                            onAgregarPaciente = { navController.navigate("formulario/0") },
                            onEditarPaciente = { id -> navController.navigate("formulario/$id") }
                        )
                    }
                }
                composable(Rutas.DOCUMENTACION) { DocumentacionScreen() }
                composable(Rutas.AYUDA) { AyudaScreen() }
                composable(
                    route = Rutas.DETALLE,
                    arguments = listOf(navArgument("pacienteId") { type = NavType.IntType })
                ) {
                    PacienteDetalleScreen(
                        onEditarPaciente = { id -> navController.navigate("formulario/$id") },
                        onVerDetalleRiesgo = { res -> riesgoDetalleModal = res }
                    )
                }
                composable(
                    route = Rutas.FORM,
                    arguments = listOf(navArgument("pacienteId") { type = NavType.IntType })
                ) {
                    PacienteFormScreen(
                        onGuardadoExito = { navController.popBackStack() }
                    )
                }
            }
        }
    }

    riesgoDetalleModal?.let { modal ->
        DetalleCalculoDialog(resultado = modal, onDismiss = { riesgoDetalleModal = null })
    }
}

@Composable
private fun InactivityLockScreen(
    nombreUsuario: String,
    biometriaActiva: Boolean,
    onDesbloquearBiometria: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            )
            Text(stringResource(R.string.inactivity_locked_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Sesión de $nombreUsuario protegida. ${stringResource(R.string.inactivity_locked_desc)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (biometriaActiva) {
                Button(
                    onClick = onDesbloquearBiometria,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Desbloquear con biometría")
                }
            }
            OutlinedButton(
                onClick = onCerrarSesion,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text("Volver al inicio de sesión")
            }
        }
    }
}
