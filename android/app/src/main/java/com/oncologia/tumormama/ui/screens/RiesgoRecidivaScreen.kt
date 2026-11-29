package com.oncologia.tumormama.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oncologia.tumormama.domain.risk.CategoriaRiesgo
import com.oncologia.tumormama.domain.risk.ResultadoRiesgoRecidiva
import com.oncologia.tumormama.ui.components.EmptyStateView
import com.oncologia.tumormama.ui.components.ErrorStateView
import com.oncologia.tumormama.ui.components.LoadingStateView
import com.oncologia.tumormama.ui.viewmodel.RiesgoViewModel

@Composable
fun RiesgoRecidivaScreen(
    viewModel: RiesgoViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        when {
            state.cargando && state.resultados.isEmpty() -> {
                LoadingStateView("Calculando riesgo de recidiva a 10 años...")
            }
            state.error != null && state.resultados.isEmpty() -> {
                ErrorStateView(
                    mensaje = state.error ?: "Error en cálculo de riesgo",
                    onRetry = { viewModel.cargarRiesgos(forzarRecarga = true) }
                )
            }
            state.resultados.isEmpty() -> {
                EmptyStateView(
                    titulo = "Sin pacientes para estimar",
                    subtitulo = "Agregue pacientes al registro para visualizar la estratificación NPI + HR."
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ResumenCategoriasCard(
                            conteo = state.conteoPorCategoria,
                            total = state.resultados.size,
                            filtroActivo = state.filtroCategoria,
                            onSeleccionarCategoria = viewModel::seleccionarCategoriaFiltro
                        )
                    }

                    item {
                        Text(
                            text = ResultadoRiesgoRecidiva.DESCARGO_CLINICO,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    items(state.resultadosFiltrados, key = { it.pacienteId ?: it.nombreCompleto.hashCode() }) { r ->
                        PacienteRiesgoCard(r) { viewModel.abrirDetalleCalculo(r) }
                    }
                }
            }
        }
    }

    state.seleccionado?.let { seleccionado ->
        DetalleCalculoDialog(
            resultado = seleccionado,
            onDismiss = viewModel::cerrarDetalleCalculo
        )
    }
}

@Composable
private fun ResumenCategoriasCard(
    conteo: Map<CategoriaRiesgo, Int>,
    total: Int,
    filtroActivo: CategoriaRiesgo?,
    onSeleccionarCategoria: (CategoriaRiesgo) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Distribución de Riesgo a 10 Años (N=$total)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            CategoriaRiesgo.entries.forEach { cat ->
                val count = conteo[cat] ?: 0
                val fraction = if (total > 0) count.toFloat() / total else 0f
                val color = colorParaCategoria(cat)
                val selected = filtroActivo == cat

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.surfaceContainerHighest
                            else Color.Transparent
                        )
                        .clickable { onSeleccionarCategoria(cat) }
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(cat.etiqueta, style = MaterialTheme.typography.bodySmall)
                        Text("$count casos", style = MaterialTheme.typography.labelMedium, color = color)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PacienteRiesgoCard(
    r: ResultadoRiesgoRecidiva,
    onClick: () -> Unit
) {
    val color = colorParaCategoria(r.categoria)
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(r.nombreCompleto, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (r.npi != null) "NPI ${"%.2f".format(r.npi)} (${r.grupoNpi}) · ${r.subtipoUsado ?: "Subtipo N/D"}"
                    else "Faltan ${r.datosFaltantes.size} datos obligatorios",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = color.copy(alpha = 0.16f)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = r.riesgoPorcentaje?.let { "${"%.1f".format(it)}%" } ?: "N/D",
                        style = MaterialTheme.typography.titleMedium,
                        color = color
                    )
                    Text(
                        text = r.categoria.etiqueta,
                        style = MaterialTheme.typography.labelSmall,
                        color = color
                    )
                }
            }
        }
    }
}

@Composable
fun DetalleCalculoDialog(
    resultado: ResultadoRiesgoRecidiva,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Detalle del Cálculo — ${resultado.nombreCompleto}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Categoría: ${resultado.categoria.etiqueta}", style = MaterialTheme.typography.titleMedium)
                if (resultado.riesgoPorcentaje != null) {
                    Text("Riesgo ajustado a 10 años: ${"%.1f".format(resultado.riesgoPorcentaje)}%")
                    Text("Riesgo base NPI (10 años): ${"%.1f".format(resultado.riesgoBase10Anios)}%")
                    Text("NPI: ${"%.2f".format(resultado.npi)} (${resultado.grupoNpi})")
                    Text("Tamaño usado: ${"%.2f".format(resultado.tamanoUsadoCm)} cm · Ganglionar: ${resultado.estadioGanglionar} · Grado: ${resultado.gradoHistologicoUsado}${if (resultado.gradoFueDerivado) " (derivado)" else ""}")
                    Text("Subtipo: ${resultado.subtipoUsado ?: "No determinable"}${if (resultado.subtipoFueDerivado) " (derivado)" else ""}")
                    Text("Multiplicador aplicado: ${"%.2f".format(resultado.multiplicadorAplicado)}x (sin tope: ${"%.2f".format(resultado.multiplicadorSinTope)}x)")
                }

                if (resultado.factoresHr.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Factores con Hazard Ratio:", style = MaterialTheme.typography.labelMedium)
                    resultado.factoresHr.forEach { f ->
                        Text("• ${f.nombre} (${f.detalle}): HR ${f.hr}", style = MaterialTheme.typography.bodySmall)
                    }
                }

                if (resultado.datosFaltantes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Datos faltantes:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                    resultado.datosFaltantes.forEach { falta ->
                        Text("• $falta", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }

                if (resultado.advertencias.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Advertencias clínicas:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    resultado.advertencias.forEach { adv ->
                        Text("• $adv", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = resultado.descargoResponsabilidad,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
private fun colorParaCategoria(cat: CategoriaRiesgo): Color = when (cat) {
    CategoriaRiesgo.MUY_ALTO -> Color(0xFFFF6B8B)
    CategoriaRiesgo.ALTO -> Color(0xFFDB2777)
    CategoriaRiesgo.INTERMEDIO -> Color(0xFFF59E0B)
    CategoriaRiesgo.BAJO -> Color(0xFF81D1F0)
    CategoriaRiesgo.DATOS_INSUFICIENTES -> Color(0xFF8B9196)
}
