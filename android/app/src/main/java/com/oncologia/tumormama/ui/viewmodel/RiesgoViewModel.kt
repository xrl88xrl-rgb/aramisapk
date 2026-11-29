package com.oncologia.tumormama.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oncologia.tumormama.data.repository.PacienteRepository
import com.oncologia.tumormama.domain.risk.CategoriaRiesgo
import com.oncologia.tumormama.domain.risk.RecurrenceRiskCalculator
import com.oncologia.tumormama.domain.risk.ResultadoRiesgoRecidiva
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject

data class RiesgoUiState(
    val cargando: Boolean = false,
    val resultados: List<ResultadoRiesgoRecidiva> = emptyList(),
    val conteoPorCategoria: Map<CategoriaRiesgo, Int> = emptyMap(),
    val filtroCategoria: CategoriaRiesgo? = null,
    val seleccionado: ResultadoRiesgoRecidiva? = null,
    val error: String? = null
) {
    val resultadosFiltrados: List<ResultadoRiesgoRecidiva>
        get() = if (filtroCategoria == null) resultados
        else resultados.filter { it.categoria == filtroCategoria }
}

@HiltViewModel
class RiesgoViewModel @Inject constructor(
    private val repository: PacienteRepository,
    private val riskCalculator: RecurrenceRiskCalculator
) : ViewModel() {

    private val _uiState = MutableStateFlow(RiesgoUiState())
    val uiState: StateFlow<RiesgoUiState> = _uiState.asStateFlow()

    init {
        cargarRiesgos()
    }

    fun cargarRiesgos(forzarRecarga: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            if (forzarRecarga) {
                repository.limpiarCache()
            }
            val listaResult = repository.obtenerPacientes()
            if (listaResult.isFailure) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = listaResult.exceptionOrNull()?.message ?: "Error al obtener cohorte."
                    )
                }
                return@launch
            }

            val resumenes = listaResult.getOrDefault(emptyList())
            val semaphore = Semaphore(4)
            val calculados = coroutineScope {
                resumenes.mapNotNull { it.id }.map { id ->
                    async {
                        semaphore.withPermit {
                            val det = repository.obtenerDetalle(id, forzarRecarga = forzarRecarga)
                            det.getOrNull()?.let { riskCalculator.calcular(it) }
                        }
                    }
                }.awaitAll().filterNotNull()
            }.sortedWith(
                compareBy<ResultadoRiesgoRecidiva> { it.categoria.prioridadOrden }
                    .thenByDescending { it.riesgoPorcentaje ?: -1.0 }
            )

            val conteo = CategoriaRiesgo.entries.associateWith { cat ->
                calculados.count { it.categoria == cat }
            }

            _uiState.update {
                it.copy(
                    cargando = false,
                    resultados = calculados,
                    conteoPorCategoria = conteo,
                    error = null
                )
            }
        }
    }

    fun seleccionarCategoriaFiltro(cat: CategoriaRiesgo?) {
        _uiState.update {
            it.copy(filtroCategoria = if (it.filtroCategoria == cat) null else cat)
        }
    }

    fun abrirDetalleCalculo(resultado: ResultadoRiesgoRecidiva) {
        _uiState.update { it.copy(seleccionado = resultado) }
    }

    fun cerrarDetalleCalculo() {
        _uiState.update { it.copy(seleccionado = null) }
    }
}
