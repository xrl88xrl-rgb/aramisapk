package com.oncologia.tumormama.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oncologia.tumormama.domain.model.PacienteDetalle
import com.oncologia.tumormama.domain.risk.ResultadoRiesgoRecidiva
import com.oncologia.tumormama.ui.components.CollapsibleClinicalSection
import com.oncologia.tumormama.ui.components.ErrorStateView
import com.oncologia.tumormama.ui.components.LoadingStateView
import com.oncologia.tumormama.ui.util.PdfExporter
import com.oncologia.tumormama.ui.viewmodel.PacienteDetalleViewModel

@Composable
fun PacienteDetalleScreen(
    onEditarPaciente: (Int) -> Unit,
    onVerDetalleRiesgo: (ResultadoRiesgoRecidiva) -> Unit,
    viewModel: PacienteDetalleViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        when {
            state.cargando -> LoadingStateView("Cargando ficha clínica completa...")
            state.error != null || state.detalle == null -> {
                ErrorStateView(
                    mensaje = state.error ?: "No se pudo obtener la ficha.",
                    onRetry = { viewModel.cargarDetalle(forzar = true) }
                )
            }
            else -> {
                val p = state.detalle!!
                val riesgo = state.riesgo

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeaderPacienteCard(p, riesgo, onVerDetalleRiesgo)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { PdfExporter.exportarYCompartirFicha(context, p, riesgo) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Exportar PDF")
                        }
                        if (state.esAdministrador && p.id != null) {
                            OutlinedButton(
                                onClick = { onEditarPaciente(p.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Editar")
                            }
                        }
                    }

                    CollapsibleClinicalSection("Columnas Generadas por la BD (Solo Lectura)", initiallyExpanded = true) {
                        DatoClinicoRow("IMC", p.imc?.let { "$it kg/m²" })
                        DatoClinicoRow("Categoría de edad (edad_cat)", p.edadCat)
                        DatoClinicoRow("Tamaño US (tamano_t)", p.tamanoT?.let { "$it cm" })
                        DatoClinicoRow("Estadio clínico T (estadio_t)", p.estadioT)
                        DatoClinicoRow("Estadio patológico pT (pt_estadio)", p.ptEstadio)
                        DatoClinicoRow("Fecha de registro", p.fechaRegistro)
                    }

                    CollapsibleClinicalSection("1. Datos Generales", initiallyExpanded = true) {
                        DatoClinicoRow("Nombre completo", p.nombreCompleto)
                        DatoClinicoRow("Cirujano", p.cirujano)
                        DatoClinicoRow("Edad", p.edad?.let { "$it años" })
                        DatoClinicoRow("Peso / Talla", "${p.pesoKg ?: "-"} kg / ${p.tallaCm ?: "-"} cm")
                        DatoClinicoRow("Menopausia", p.menopausia)
                        DatoClinicoRow("Antecedente familiar de CA", p.antecedenteFamiliarCa)
                        DatoClinicoRow("Antecedentes clínicos", p.antecedentes)
                    }

                    CollapsibleClinicalSection("2. Clínica e Imagen", initiallyExpanded = false) {
                        DatoClinicoRow("Mama afectada", p.mamaAfectada)
                        DatoClinicoRow("Cuadrante afectado", p.cuadranteAfectado)
                        DatoClinicoRow("Multifocalidad", p.multifocalidad)
                        DatoClinicoRow("Estado ganglionar clínico", p.estadoGanglionarClinico)
                        DatoClinicoRow("Invasión local clínica", p.invasionLocalClinica)
                        DatoClinicoRow("Neoadyuvancia", p.neoadyuvancia)
                        DatoClinicoRow("BI-RADS US / MX", "${p.biradsUs ?: "-"} / ${p.biradsMx ?: "-"}")
                        DatoClinicoRow("Calcificaciones MX", p.calcificacionesMx)
                    }

                    CollapsibleClinicalSection("3. Ultrasonido Axilar y Tumoral", initiallyExpanded = false) {
                        DatoClinicoRow("US axilar", p.usAxilar)
                        DatoClinicoRow("Ganglios sospechosos", p.usGangliosSospechosos?.toString())
                        DatoClinicoRow("Grosor cortical", p.usGrosorCorticalMm?.let { "$it mm" })
                        DatoClinicoRow("Hilio graso / Forma", "${p.usHilioGraso ?: "-"} / ${p.usFormaGanglio ?: "-"}")
                        DatoClinicoRow("Diámetros US (corto × largo)", "${p.usDiametroCortoMm ?: "-"} × ${p.usDiametroLargoMm ?: "-"} mm")
                        DatoClinicoRow("PAAF / Trucut", "${p.paaf ?: "-"} / ${p.trucut ?: "-"}")
                        DatoClinicoRow("Descripción US", p.descripcionUs)
                    }

                    CollapsibleClinicalSection("4. Patología", initiallyExpanded = false) {
                        DatoClinicoRow("Tipo histológico", p.tipoHistologico)
                        DatoClinicoRow("Grado histológico", p.gradoHistologico)
                        DatoClinicoRow("Índice mitótico / Pleomorfismo / Diferenciación", "${p.indiceMitotico ?: "-"} / ${p.pleomorfismo ?: "-"} / ${p.diferenciacionGlandular ?: "-"}")
                        DatoClinicoRow("Necrosis / Inflamación", "${p.necrosisTumoral ?: "-"} / ${p.inflamacionLeucocitaria ?: "-"}")
                        DatoClinicoRow("Tamaño patológico (pt_tamano_mm)", p.ptTamanoMm?.let { "$it mm" })
                        DatoClinicoRow("Permeación linfática / vascular", "${p.permeacionLinfatica ?: "-"} / ${p.permeacionVascular ?: "-"}")
                        DatoClinicoRow("Invasión perineural / Extensión extracapsular", "${p.invasionPerineural ?: "-"} / ${p.extensionExtracapsular ?: "-"}")
                        DatoClinicoRow("Márgenes", p.margenes)
                    }

                    CollapsibleClinicalSection("5. Inmunohistoquímica", initiallyExpanded = false) {
                        DatoClinicoRow("IHQ resumen", p.ihq)
                        DatoClinicoRow("RE / RP", "${p.re ?: "-"}% / ${p.rp ?: "-"}%")
                        DatoClinicoRow("HER2 Score / FISH", "${p.her2Score ?: "-"} / ${p.her2Fish ?: "-"}")
                        DatoClinicoRow("Ki-67", p.ki67?.let { "$it%" })
                        DatoClinicoRow("Subtipo molecular", p.subtipoMolecular)
                    }

                    CollapsibleClinicalSection("6. Cirugía, Ganglios y Evolución", initiallyExpanded = false) {
                        DatoClinicoRow("Fecha de cirugía", p.fechaCirugia)
                        DatoClinicoRow("Técnica quirúrgica", p.tecQ)
                        DatoClinicoRow("Tipo cirugía mama", p.tipoCirugiaMama)
                        DatoClinicoRow("BGC realizada / Método", "${p.bgcRealizada ?: "-"} / ${p.bgcMetodo ?: "-"}")
                        DatoClinicoRow("BGC extraídos / positivos", "${p.bgcNExtraidos ?: "-"} / ${p.bgcNPositivos ?: "-"}")
                        DatoClinicoRow("BGC intraop / Metástasis", "${p.bgcIntraopResultado ?: "-"} / ${p.bgcTamanoMetastasis ?: "-"}")
                        DatoClinicoRow("Linfadenectomía / Método", "${p.linfadenectomia ?: "-"} / ${p.metodoConfirmacionGanglionar ?: "-"}")
                        DatoClinicoRow("Infiltración axilar", p.infiltracionGanglionarAxilar)
                        DatoClinicoRow("Ganglios resecados / infiltrados", "${p.totalGangliosResecados ?: "-"} / ${p.totalGangliosInfiltrados ?: "-"}")
                        DatoClinicoRow("Tratamiento oncológico", p.tratamientoOncologico)
                        DatoClinicoRow("Complicados / Detalle", "${p.complicados ?: "-"} / ${p.complicaciones ?: "-"}")
                        DatoClinicoRow("Recidiva / Estado vital / Sobrevida", "${p.recidivaTumoral ?: "-"} / ${p.estadoVital ?: "-"} / ${p.sobrevida ?: "-"} meses")
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderPacienteCard(
    p: PacienteDetalle,
    riesgo: ResultadoRiesgoRecidiva?,
    onVerDetalleRiesgo: (ResultadoRiesgoRecidiva) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = p.nombreCompleto,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "ID #${p.id ?: "-"} · ${p.edad ?: "-"} años · Mama ${p.mamaAfectada ?: "-"} (${p.cuadranteAfectado ?: "-"})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (riesgo != null) {
                OutlinedButton(
                    onClick = { onVerDetalleRiesgo(riesgo) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    val pct = riesgo.riesgoPorcentaje?.let { "${"%.1f".format(it)}%" } ?: "N/D"
                    Text("Riesgo 10 años: ${riesgo.categoria.etiqueta} ($pct) — Ver cálculo NPI")
                }
            }
        }
    }
}

@Composable
private fun DatoClinicoRow(etiqueta: String, valor: String?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
        )
        Text(
            text = valor?.takeIf { it.isNotBlank() } ?: "No registrado",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
