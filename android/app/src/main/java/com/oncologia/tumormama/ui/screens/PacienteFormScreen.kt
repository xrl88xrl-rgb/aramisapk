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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oncologia.tumormama.domain.model.CatalogosClinicos
import com.oncologia.tumormama.domain.model.ColumnasCalculadasPreview
import com.oncologia.tumormama.domain.model.PacienteFormulario
import com.oncologia.tumormama.ui.components.ClinicalDropdownField
import com.oncologia.tumormama.ui.components.ClinicalSegmentedField
import com.oncologia.tumormama.ui.components.ClinicalTextField
import com.oncologia.tumormama.ui.components.LoadingStateView
import com.oncologia.tumormama.ui.viewmodel.PacienteFormViewModel
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val pasosWizard = listOf(
    "1. Generales",
    "2. Clínica",
    "3. Ultrasonido",
    "4. Patología",
    "5. IHQ",
    "6. Cirugía/Evol."
)

@Composable
fun PacienteFormScreen(
    onGuardadoExito: () -> Unit,
    viewModel: PacienteFormViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.guardadoExitoso) {
        if (state.guardadoExitoso) {
            onGuardadoExito()
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        if (state.cargandoInicial) {
            LoadingStateView("Cargando expediente para edición...")
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Progreso y pestañas del wizard
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (state.esEdicion) "Editar Registro" else "Nuevo Registro",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Paso ${state.pasoActual + 1} de 6",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (state.pasoActual + 1) / 6f },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            ScrollableTabRow(
                selectedTabIndex = state.pasoActual,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                edgePadding = 12.dp
            ) {
                pasosWizard.forEachIndexed { idx, titulo ->
                    Tab(
                        selected = state.pasoActual == idx,
                        onClick = { viewModel.irAPaso(idx) },
                        text = { Text(titulo) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PreviewColumnasBdCard(state.previewCalculado)

                if (state.errorGeneral != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = state.errorGeneral!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                when (state.pasoActual) {
                    0 -> Seccion1DatosGenerales(state.formulario, state.erroresCampo, viewModel::actualizarFormulario)
                    1 -> Seccion2ClinicaImagen(state.formulario, state.erroresCampo, viewModel::actualizarFormulario)
                    2 -> Seccion3Ultrasonido(state.formulario, viewModel::actualizarFormulario)
                    3 -> Seccion4Patologia(state.formulario, state.erroresCampo, viewModel::actualizarFormulario)
                    4 -> Seccion5Inmunohistoquimica(state.formulario, state.erroresCampo, viewModel::actualizarFormulario)
                    5 -> Seccion6CirugiaEvolucion(state.formulario, state.erroresCampo, viewModel::actualizarFormulario)
                }
            }

            // Navegación inferior del wizard
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.pasoActual > 0) {
                    OutlinedButton(
                        onClick = viewModel::pasoAnterior,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Anterior")
                    }
                }
                if (state.pasoActual < 5) {
                    Button(
                        onClick = viewModel::siguientePaso,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Siguiente")
                    }
                }
                Button(
                    onClick = viewModel::guardar,
                    enabled = !state.guardando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.pasoActual == 5) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    if (state.guardando) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Guardar")
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewColumnasBdCard(preview: ColumnasCalculadasPreview) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Vista previa calculada en BD (Solo lectura)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "IMC: ${preview.imc?.let { "$it kg/m²" } ?: "-"}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Edad cat: ${preview.edadCat ?: "-"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "tamano_t: ${preview.tamanoT?.let { "$it cm (${preview.estadioT ?: "-"})" } ?: "-"}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "pt_estadio: ${preview.ptEstadio ?: "-"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun Seccion1DatosGenerales(
    f: PacienteFormulario,
    errores: Map<String, String>,
    update: ((PacienteFormulario) -> PacienteFormulario) -> Unit
) {
    ClinicalTextField("Nombre*", f.nombre, { v -> update { it.copy(nombre = v) } }, maxLength = 100, error = errores["nombre"])
    ClinicalTextField("Apellidos*", f.apellidos, { v -> update { it.copy(apellidos = v) } }, maxLength = 150, error = errores["apellidos"])
    ClinicalTextField("Cirujano", f.cirujano, { v -> update { it.copy(cirujano = v) } }, maxLength = 100, error = errores["cirujano"])
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ClinicalTextField("Edad* (1-120)", f.edad, { v -> update { it.copy(edad = v) } }, keyboardType = KeyboardType.Number, error = errores["edad"], modifier = Modifier.weight(1f))
        ClinicalTextField("Peso (kg)", f.pesoKg, { v -> update { it.copy(pesoKg = v) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
        ClinicalTextField("Talla (cm)", f.tallaCm, { v -> update { it.copy(tallaCm = v) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
    }
    ClinicalSegmentedField("Menopausia", f.menopausia, CatalogosClinicos.menopausia, { v -> update { it.copy(menopausia = v) } })
    ClinicalSegmentedField("Antecedente familiar de cáncer", f.antecedenteFamiliarCa, CatalogosClinicos.siNoNoEvaluado, { v -> update { it.copy(antecedenteFamiliarCa = v) } })
    ClinicalTextField("Antecedentes", f.antecedentes, { v -> update { it.copy(antecedentes = v) } }, maxLength = 500, singleLine = false, error = errores["antecedentes"])
}

@Composable
private fun Seccion2ClinicaImagen(
    f: PacienteFormulario,
    errores: Map<String, String>,
    update: ((PacienteFormulario) -> PacienteFormulario) -> Unit
) {
    ClinicalSegmentedField("Mama afectada*", f.mamaAfectada, CatalogosClinicos.mamaAfectada, { v -> update { it.copy(mamaAfectada = v) } }, error = errores["mama_afectada"], allowDeselect = false)
    ClinicalDropdownField("Cuadrante afectado*", f.cuadranteAfectado, CatalogosClinicos.cuadranteAfectado, { v -> update { it.copy(cuadranteAfectado = v) } }, error = errores["cuadrante_afectado"], allowEmpty = false)
    ClinicalSegmentedField("Multifocalidad", f.multifocalidad, CatalogosClinicos.multifocalidad, { v -> update { it.copy(multifocalidad = v) } })
    ClinicalSegmentedField("Estado ganglionar clínico", f.estadoGanglionarClinico, CatalogosClinicos.estadoGanglionarClinico, { v -> update { it.copy(estadoGanglionarClinico = v) } })
    ClinicalDropdownField("Invasión local clínica", f.invasionLocalClinica, CatalogosClinicos.invasionLocalClinica, { v -> update { it.copy(invasionLocalClinica = v) } })
    ClinicalSegmentedField("Neoadyuvancia", f.neoadyuvancia, CatalogosClinicos.siNo, { v -> update { it.copy(neoadyuvancia = v) } })
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ClinicalTextField("BI-RADS US", f.biradsUs, { v -> update { it.copy(biradsUs = v) } }, maxLength = 10, error = errores["birads_us"], modifier = Modifier.weight(1f))
        ClinicalTextField("BI-RADS MX", f.biradsMx, { v -> update { it.copy(biradsMx = v) } }, maxLength = 10, error = errores["birads_mx"], modifier = Modifier.weight(1f))
    }
    ClinicalSegmentedField("Calcificaciones MX", f.calcificacionesMx, CatalogosClinicos.siNoNoEvaluado, { v -> update { it.copy(calcificacionesMx = v) } })
}

@Composable
private fun Seccion3Ultrasonido(
    f: PacienteFormulario,
    update: ((PacienteFormulario) -> PacienteFormulario) -> Unit
) {
    ClinicalSegmentedField("Ultrasonido axilar", f.usAxilar, CatalogosClinicos.usAxilar, { v -> update { it.copy(usAxilar = v) } })
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ClinicalTextField("Ganglios sospechosos", f.usGangliosSospechosos, { v -> update { it.copy(usGangliosSospechosos = v) } }, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
        ClinicalTextField("Grosor cortical (mm)", f.usGrosorCorticalMm, { v -> update { it.copy(usGrosorCorticalMm = v) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
    }
    ClinicalSegmentedField("Hilio graso", f.usHilioGraso, CatalogosClinicos.usHilioGraso, { v -> update { it.copy(usHilioGraso = v) } })
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ClinicalTextField("Diámetro corto (mm)", f.usDiametroCortoMm, { v -> update { it.copy(usDiametroCortoMm = v) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
        ClinicalTextField("Diámetro largo (mm)", f.usDiametroLargoMm, { v -> update { it.copy(usDiametroLargoMm = v) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
    }
    ClinicalDropdownField("Forma del ganglio", f.usFormaGanglio, CatalogosClinicos.usFormaGanglio, { v -> update { it.copy(usFormaGanglio = v) } })
    ClinicalTextField("Descripción US", f.descripcionUs, { v -> update { it.copy(descripcionUs = v) } }, singleLine = false)
    ClinicalSegmentedField("PAAF", f.paaf, CatalogosClinicos.siNoNoRealizado, { v -> update { it.copy(paaf = v) } })
    ClinicalSegmentedField("Trucut", f.trucut, CatalogosClinicos.siNoNoRealizado, { v -> update { it.copy(trucut = v) } })
}

@Composable
private fun Seccion4Patologia(
    f: PacienteFormulario,
    errores: Map<String, String>,
    update: ((PacienteFormulario) -> PacienteFormulario) -> Unit
) {
    ClinicalTextField("Tipo histológico", f.tipoHistologico, { v -> update { it.copy(tipoHistologico = v) } }, maxLength = 100, error = errores["tipo_histologico"])
    ClinicalSegmentedField("Grado histológico", f.gradoHistologico, CatalogosClinicos.gradoHistologico, { v -> update { it.copy(gradoHistologico = v) } })
    ClinicalSegmentedField("Índice mitótico", f.indiceMitotico, CatalogosClinicos.indiceMitotico, { v -> update { it.copy(indiceMitotico = v) } })
    ClinicalSegmentedField("Pleomorfismo", f.pleomorfismo, CatalogosClinicos.pleomorfismo, { v -> update { it.copy(pleomorfismo = v) } })
    ClinicalSegmentedField("Necrosis tumoral", f.necrosisTumoral, CatalogosClinicos.siNoNoEvaluado, { v -> update { it.copy(necrosisTumoral = v) } })
    ClinicalSegmentedField("Diferenciación glandular", f.diferenciacionGlandular, CatalogosClinicos.diferenciacionGlandular, { v -> update { it.copy(diferenciacionGlandular = v) } })
    ClinicalSegmentedField("Inflamación leucocitaria", f.inflamacionLeucocitaria, CatalogosClinicos.inflamacionLeucocitaria, { v -> update { it.copy(inflamacionLeucocitaria = v) } })
    ClinicalTextField("Tamaño patológico pt_tamano_mm", f.ptTamanoMm, { v -> update { it.copy(ptTamanoMm = v) } }, keyboardType = KeyboardType.Decimal, suffix = "mm")
    ClinicalSegmentedField("Permeación linfática", f.permeacionLinfatica, CatalogosClinicos.siNoNoEvaluado, { v -> update { it.copy(permeacionLinfatica = v) } })
    ClinicalSegmentedField("Permeación vascular", f.permeacionVascular, CatalogosClinicos.siNoNoEvaluado, { v -> update { it.copy(permeacionVascular = v) } })
    ClinicalSegmentedField("Invasión perineural", f.invasionPerineural, CatalogosClinicos.siNoNoEvaluado, { v -> update { it.copy(invasionPerineural = v) } })
    ClinicalSegmentedField("Extensión extracapsular", f.extensionExtracapsular, CatalogosClinicos.siNoNoEvaluado, { v -> update { it.copy(extensionExtracapsular = v) } })
    ClinicalSegmentedField("Márgenes quirúrgicos", f.margenes, CatalogosClinicos.margenes, { v -> update { it.copy(margenes = v) } })
}

@Composable
private fun Seccion5Inmunohistoquimica(
    f: PacienteFormulario,
    errores: Map<String, String>,
    update: ((PacienteFormulario) -> PacienteFormulario) -> Unit
) {
    ClinicalTextField("IHQ (resumen)", f.ihq, { v -> update { it.copy(ihq = v) } }, maxLength = 200, error = errores["ihq"])
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ClinicalTextField("RE (%)", f.re, { v -> update { it.copy(re = v) } }, keyboardType = KeyboardType.Decimal, error = errores["re"], modifier = Modifier.weight(1f))
        ClinicalTextField("RP (%)", f.rp, { v -> update { it.copy(rp = v) } }, keyboardType = KeyboardType.Decimal, error = errores["rp"], modifier = Modifier.weight(1f))
        ClinicalTextField("Ki-67 (%)", f.ki67, { v -> update { it.copy(ki67 = v) } }, keyboardType = KeyboardType.Decimal, error = errores["ki67"], modifier = Modifier.weight(1f))
    }
    ClinicalSegmentedField("HER2 Score", f.her2Score, CatalogosClinicos.her2Score, { v -> update { it.copy(her2Score = v) } })
    ClinicalSegmentedField("HER2 FISH", f.her2Fish, CatalogosClinicos.her2Fish, { v -> update { it.copy(her2Fish = v) } })
    ClinicalDropdownField("Subtipo molecular", f.subtipoMolecular, CatalogosClinicos.subtipoMolecular, { v -> update { it.copy(subtipoMolecular = v) } })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Seccion6CirugiaEvolucion(
    f: PacienteFormulario,
    errores: Map<String, String>,
    update: ((PacienteFormulario) -> PacienteFormulario) -> Unit
) {
    var mostrarDatePicker by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = f.fechaCirugia,
        onValueChange = {},
        readOnly = true,
        label = { Text("Fecha de cirugía (yyyy-MM-dd)") },
        trailingIcon = {
            IconButton(onClick = { mostrarDatePicker = true }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.CalendarMonth, contentDescription = "Seleccionar fecha de cirugía")
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
    )

    if (mostrarDatePicker) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val fecha = Instant.ofEpochMilli(millis)
                            .atOffset(ZoneOffset.UTC)
                            .toLocalDate()
                            .format(DateTimeFormatter.ISO_LOCAL_DATE)
                        update { it.copy(fechaCirugia = fecha) }
                    }
                    mostrarDatePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    ClinicalTextField("Técnica quirúrgica (tec_q)", f.tecQ, { v -> update { it.copy(tecQ = v) } }, maxLength = 200, error = errores["tec_q"])
    ClinicalSegmentedField("Tipo cirugía de mama", f.tipoCirugiaMama, CatalogosClinicos.tipoCirugiaMama, { v -> update { it.copy(tipoCirugiaMama = v) } })
    ClinicalSegmentedField("BGC realizada", f.bgcRealizada, CatalogosClinicos.bgcRealizada, { v -> update { it.copy(bgcRealizada = v) } })
    ClinicalSegmentedField("Método BGC", f.bgcMetodo, CatalogosClinicos.bgcMetodo, { v -> update { it.copy(bgcMetodo = v) } })
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ClinicalTextField("BGC extraídos", f.bgcNExtraidos, { v -> update { it.copy(bgcNExtraidos = v) } }, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
        ClinicalTextField("BGC positivos", f.bgcNPositivos, { v -> update { it.copy(bgcNPositivos = v) } }, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
    }
    ClinicalSegmentedField("BGC resultado intraoperatorio", f.bgcIntraopResultado, CatalogosClinicos.bgcIntraopResultado, { v -> update { it.copy(bgcIntraopResultado = v) } })
    ClinicalDropdownField("BGC tamaño metástasis", f.bgcTamanoMetastasis, CatalogosClinicos.bgcTamanoMetastasis, { v -> update { it.copy(bgcTamanoMetastasis = v) } })
    ClinicalSegmentedField("Ganglios palpables transop.", f.gangliosPalpablesTransop, CatalogosClinicos.siNo, { v -> update { it.copy(gangliosPalpablesTransop = v) } })
    ClinicalSegmentedField("Linfadenectomía", f.linfadenectomia, CatalogosClinicos.linfadenectomia, { v -> update { it.copy(linfadenectomia = v) } })
    ClinicalSegmentedField("Método confirmación ganglionar", f.metodoConfirmacionGanglionar, CatalogosClinicos.metodoConfirmacionGanglionar, { v -> update { it.copy(metodoConfirmacionGanglionar = v) } })
    ClinicalSegmentedField("Infiltración ganglionar axilar", f.infiltracionGanglionarAxilar, CatalogosClinicos.siNoNoEvaluado, { v -> update { it.copy(infiltracionGanglionarAxilar = v) } })
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ClinicalTextField("Total resecados", f.totalGangliosResecados, { v -> update { it.copy(totalGangliosResecados = v) } }, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
        ClinicalTextField("Total infiltrados", f.totalGangliosInfiltrados, { v -> update { it.copy(totalGangliosInfiltrados = v) } }, keyboardType = KeyboardType.Number, placeholder = "Vacío si desc.", modifier = Modifier.weight(1f))
    }
    ClinicalTextField("Tratamiento oncológico", f.tratamientoOncologico, { v -> update { it.copy(tratamientoOncologico = v) } }, maxLength = 300, singleLine = false, error = errores["tratamiento_oncologico"])
    ClinicalSegmentedField("Complicados", f.complicados, CatalogosClinicos.siNo, { v -> update { it.copy(complicados = v) } })
    ClinicalTextField("Complicaciones", f.complicaciones, { v -> update { it.copy(complicaciones = v) } }, maxLength = 500, singleLine = false, error = errores["complicaciones"])
    ClinicalSegmentedField("Recidiva tumoral", f.recidivaTumoral, CatalogosClinicos.recidivaTumoral, { v -> update { it.copy(recidivaTumoral = v) } })
    ClinicalSegmentedField("Estado vital", f.estadoVital, CatalogosClinicos.estadoVital, { v -> update { it.copy(estadoVital = v) } })
    ClinicalTextField("Sobrevida (meses)", f.sobrevida, { v -> update { it.copy(sobrevida = v) } }, keyboardType = KeyboardType.Number)
}
