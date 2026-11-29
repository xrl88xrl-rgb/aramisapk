package com.oncologia.tumormama.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oncologia.tumormama.data.repository.PacienteRepository
import com.oncologia.tumormama.domain.model.ColumnasCalculadas
import com.oncologia.tumormama.domain.model.ColumnasCalculadasPreview
import com.oncologia.tumormama.domain.model.PacienteFormulario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PacienteFormUiState(
    val pasoActual: Int = 0, // 0..5 (6 secciones del punto 3)
    val formulario: PacienteFormulario = PacienteFormulario(),
    val previewCalculado: ColumnasCalculadasPreview = ColumnasCalculadasPreview(),
    val cargandoInicial: Boolean = false,
    val guardando: Boolean = false,
    val erroresCampo: Map<String, String> = emptyMap(),
    val errorGeneral: String? = null,
    val guardadoExitoso: Boolean = false
) {
    val esEdicion: Boolean get() = formulario.id != null
}

@HiltViewModel
class PacienteFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: PacienteRepository
) : ViewModel() {

    private val pacienteIdArg: Int? = savedStateHandle.get<Int>("pacienteId")?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(PacienteFormUiState())
    val uiState: StateFlow<PacienteFormUiState> = _uiState.asStateFlow()

    init {
        if (pacienteIdArg != null) {
            cargarParaEdicion(pacienteIdArg)
        }
    }

    private fun cargarParaEdicion(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoInicial = true, errorGeneral = null) }
            val result = repository.obtenerDetalle(id, forzarRecarga = true)
            _uiState.update { current ->
                if (result.isSuccess) {
                    val form = PacienteFormulario.fromDetalle(result.getOrThrow())
                    current.copy(
                        cargandoInicial = false,
                        formulario = form,
                        previewCalculado = ColumnasCalculadas.calcularDesdeFormulario(form)
                    )
                } else {
                    current.copy(
                        cargandoInicial = false,
                        errorGeneral = result.exceptionOrNull()?.message ?: "No se pudo cargar el paciente."
                    )
                }
            }
        }
    }

    fun actualizarFormulario(transform: (PacienteFormulario) -> PacienteFormulario) {
        _uiState.update { current ->
            val actualizado = transform(current.formulario)
            current.copy(
                formulario = actualizado,
                previewCalculado = ColumnasCalculadas.calcularDesdeFormulario(actualizado),
                erroresCampo = validar(actualizado, soloParcial = true),
                errorGeneral = null
            )
        }
    }

    fun irAPaso(paso: Int) {
        _uiState.update { it.copy(pasoActual = paso.coerceIn(0, 5)) }
    }

    fun siguientePaso() {
        val paso = _uiState.value.pasoActual
        if (paso == 0) {
            val errs = validarPaso1(_uiState.value.formulario)
            if (errs.isNotEmpty()) {
                _uiState.update { it.copy(erroresCampo = errs) }
                return
            }
        }
        if (paso == 1) {
            val errs = validarPaso2(_uiState.value.formulario)
            if (errs.isNotEmpty()) {
                _uiState.update { it.copy(erroresCampo = errs) }
                return
            }
        }
        _uiState.update { it.copy(pasoActual = (paso + 1).coerceAtMost(5)) }
    }

    fun pasoAnterior() {
        _uiState.update { it.copy(pasoActual = (it.pasoActual - 1).coerceAtLeast(0)) }
    }

    fun guardar() {
        val form = _uiState.value.formulario
        val errores = validar(form, soloParcial = false)
        if (errores.isNotEmpty()) {
            val primerPasoConError = when {
                errores.keys.any { it in listOf("nombre", "apellidos", "edad", "cirujano", "antecedentes") } -> 0
                errores.keys.any { it in listOf("mama_afectada", "cuadrante_afectado", "birads_us", "birads_mx") } -> 1
                else -> _uiState.value.pasoActual
            }
            _uiState.update {
                it.copy(
                    erroresCampo = errores,
                    pasoActual = primerPasoConError,
                    errorGeneral = "Revise los campos obligatorios o fuera de rango."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, errorGeneral = null) }
            val result = repository.guardarPaciente(form)
            _uiState.update { current ->
                if (result.isSuccess) {
                    current.copy(guardando = false, guardadoExitoso = true)
                } else {
                    current.copy(
                        guardando = false,
                        errorGeneral = result.exceptionOrNull()?.message ?: "Error al guardar."
                    )
                }
            }
        }
    }

    private fun validarPaso1(f: PacienteFormulario): Map<String, String> = buildMap {
        if (f.nombre.isBlank()) put("nombre", "El nombre es obligatorio")
        else if (f.nombre.length > 100) put("nombre", "Máximo 100 caracteres")

        if (f.apellidos.isBlank()) put("apellidos", "Los apellidos son obligatorios")
        else if (f.apellidos.length > 150) put("apellidos", "Máximo 150 caracteres")

        val edadInt = f.edad.trim().toIntOrNull()
        if (edadInt == null || edadInt !in 1..120) put("edad", "Edad válida entre 1 y 120 años")

        if (f.cirujano.length > 100) put("cirujano", "Máximo 100 caracteres")
        if (f.antecedentes.length > 500) put("antecedentes", "Máximo 500 caracteres")
    }

    private fun validarPaso2(f: PacienteFormulario): Map<String, String> = buildMap {
        if (f.mamaAfectada.isBlank()) put("mama_afectada", "Seleccione la mama afectada")
        if (f.cuadranteAfectado.isBlank()) put("cuadrante_afectado", "Seleccione el cuadrante")
        if (f.biradsUs.length > 10) put("birads_us", "Máximo 10 caracteres")
        if (f.biradsMx.length > 10) put("birads_mx", "Máximo 10 caracteres")
    }

    private fun validar(f: PacienteFormulario, soloParcial: Boolean): Map<String, String> = buildMap {
        if (!soloParcial) {
            putAll(validarPaso1(f))
            putAll(validarPaso2(f))
        }
        fun validarPorcentaje(campo: String, valor: String) {
            if (valor.isNotBlank()) {
                val d = valor.trim().replace(",", ".").toDoubleOrNull()
                if (d == null || d < 0.0 || d > 100.0) {
                    put(campo, "Porcentaje entre 0 y 100")
                }
            }
        }
        validarPorcentaje("re", f.re)
        validarPorcentaje("rp", f.rp)
        validarPorcentaje("ki67", f.ki67)

        if (f.tipoHistologico.length > 100) put("tipo_histologico", "Máximo 100 caracteres")
        if (f.ihq.length > 200) put("ihq", "Máximo 200 caracteres")
        if (f.tecQ.length > 200) put("tec_q", "Máximo 200 caracteres")
        if (f.tratamientoOncologico.length > 300) put("tratamiento_oncologico", "Máximo 300 caracteres")
        if (f.complicaciones.length > 500) put("complicaciones", "Máximo 500 caracteres")
    }
}
