package com.oncologia.tumormama.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oncologia.tumormama.data.local.SessionManager
import com.oncologia.tumormama.data.repository.PacienteRepository
import com.oncologia.tumormama.domain.model.PacienteDetalle
import com.oncologia.tumormama.domain.risk.RecurrenceRiskCalculator
import com.oncologia.tumormama.domain.risk.ResultadoRiesgoRecidiva
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PacienteDetalleUiState(
    val cargando: Boolean = true,
    val detalle: PacienteDetalle? = null,
    val riesgo: ResultadoRiesgoRecidiva? = null,
    val error: String? = null,
    val esAdministrador: Boolean = false
)

@HiltViewModel
class PacienteDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: PacienteRepository,
    private val riskCalculator: RecurrenceRiskCalculator,
    sessionManager: SessionManager
) : ViewModel() {

    private val pacienteId: Int = checkNotNull(savedStateHandle["pacienteId"])

    private val _uiState = MutableStateFlow(
        PacienteDetalleUiState(esAdministrador = sessionManager.sesion.value.esAdministrador)
    )
    val uiState: StateFlow<PacienteDetalleUiState> = _uiState.asStateFlow()

    init {
        cargarDetalle()
    }

    fun cargarDetalle(forzar: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            val result = repository.obtenerDetalle(pacienteId, forzarRecarga = forzar)
            _uiState.update { current ->
                if (result.isSuccess) {
                    val detalle = result.getOrThrow()
                    current.copy(
                        cargando = false,
                        detalle = detalle,
                        riesgo = riskCalculator.calcular(detalle),
                        error = null
                    )
                } else {
                    current.copy(
                        cargando = false,
                        error = result.exceptionOrNull()?.message ?: "Error al cargar el expediente."
                    )
                }
            }
        }
    }
}
