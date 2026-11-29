package com.oncologia.tumormama.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DocumentacionScreen() {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(
                "1. Inicio de Sesión y Seguridad",
                "Ingrese con su usuario hospitalario, contraseña y el rol exacto registrado en el sistema (Administrador o Usuario). La sesión PHP se mantiene cifrada en EncryptedSharedPreferences mediante cookie PHPSESSID sobre HTTPS. Tras 5 minutos de inactividad, la aplicación bloquea el acceso automáticamente."
            )
            InfoCard(
                "2. Gestión de Pacientes",
                "Todos los usuarios autenticados pueden consultar la cohorte, inspeccionar fichas clínicas, exportar a PDF y crear nuevos registros mediante el asistente de 6 secciones. Solo el rol Administrador puede editar expedientes existentes o eliminar registros."
            )
            InfoCard(
                "3. Modelo de Riesgo de Recidiva (NPI + HR)",
                "Calcula el Índice Pronóstico de Nottingham (NPI = 0,2 × tamaño en cm + estadio ganglionar + grado histológico) interpolando el riesgo base a 10 años y aplicando Hazard Ratios por subtipo molecular, Ki-67 > 30%, invasión linfovascular, extensión extracapsular, márgenes y edad joven, con multiplicador limitado a 3,0 y tope de 95%."
            )
            InfoCard(
                "4. Administración de Usuarios",
                "Disponible únicamente para Administradores. Garantiza integridad de cuentas impidiendo eliminar o degradar al usuario en sesión y asegurando al menos un Administrador y un Usuario activos."
            )
        }
    }
}

@Composable
fun AyudaScreen() {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(
                "Recomendaciones de Captura Clínica",
                "• Complete siempre los campos obligatorios (*) en Datos Generales y Clínica e Imagen.\n• Para ganglios infiltrados, deje el campo vacío si el dato es desconocido; registre 0 únicamente cuando se confirmó ausencia de infiltración.\n• Si falta pt_tamano_mm, el algoritmo de riesgo usará el tamaño derivado del ultrasonido mostrando una advertencia."
            )
            InfoCard(
                "Columnas Generadas Automáticamente",
                "Los campos imc, edad_cat, tamano_t, estadio_t, pt_estadio y fecha_registro son calculados en solo lectura por la base de datos MariaDB/MySQL y nunca se envían en guardar.php."
            )
            InfoCard(
                "Aviso Clínico",
                "Estimación de apoyo e investigación; no sustituye el juicio clínico ni la decisión del Comité Multidisciplinar de Tumores."
            )
        }
    }
}

@Composable
private fun InfoCard(titulo: String, cuerpo: String) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
            Text(cuerpo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
