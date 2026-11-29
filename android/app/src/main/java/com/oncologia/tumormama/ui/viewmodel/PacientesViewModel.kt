package com.oncologia.tumormama.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oncologia.tumormama.data.local.SessionManager
import com.oncologia.tumormama.data.repository.PacienteRepository
import com.oncologia.tumormama.domain.model.PacienteResumen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PacientesUiState(
    val pacientes: List<PacienteResumen> = emptyList(),
    val consultaBusqueda: String = "",
    val cargando: Boolean = false,
    val refrescando: Boolean = false,
    val error: String? = null,
    val mensajeSnackbar: String? = null,
    val esAdministrador: Boolean = false
) {
    val pacientesFiltrados: List<PacienteResumen>
        get() {
            val q = consultaBusqueda.trim().lowercase()
            if (q.isEmpty()) return pacientes
            return pacientes.filter { p ->
                listOfNotNull(
                    p.id?.toString(),
                    p.nombreCompleto,
                    p.edad?.toString(),
                    p.edadCat,
                    p.mamaAfectada,
                    p.cuadranteAfectado,
                    p.estadioT,
                    p.tamanoT?.toString(),
                    p.her2Score,
                    p.estadoVital,
                    p.recidivaTumoral,
                    p.fechaRegistro
                ).any { it.lowercase().contains(q) }
            }
        }
}

@HiltViewModel
class PacientesViewModel @Inject constructor(
    private val repository: PacienteRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PacientesUiState(esAdministrador = sessionManager.sesion.value.esAdministrador)
    )
    val uiState: StateFlow<PacientesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.sesion.collect { sesion ->
                _uiState.update { it.copy(esAdministrador = sesion.esAdministrador) }
            }
        }
        cargarPacientes()
    }

    fun cargarPacientes(esRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                if (esRefresh) it.copy(refrescando = true, error = null)
                else it.copy(cargando = true, error = null)
            }
            val result = repository.obtenerPacientes()
            _uiState.update { current ->
                if (result.isSuccess) {
                    current.copy(
                        pacientes = result.getOrDefault(emptyList()),
                        cargando = false,
                        refrescando = false,
                        error = null
                    )
                } else {
                    current.copy(
                        cargando = false,
                        refrescando = false,
                        error = result.exceptionOrNull()?.message ?: "Error al cargar pacientes."
                    )
                }
            }
        }
    }

    fun onBusquedaChanged(query: String) {
        _uiState.update { it.copy(consultaBusqueda = query) }
    }

    fun eliminarPaciente(id: Int) {
        viewModelScope.launch {
            val res = repository.eliminarPaciente(id)
            if (res.isSuccess) {
                _uiState.update {
                    it.copy(
                        pacientes = it.pacientes.filterNot { p -> p.id == id },
                        mensajeSnackbar = res.getOrNull() ?: "Paciente eliminado."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(mensajeSnackbar = res.exceptionOrNull()?.message ?: "Error al eliminar.")
                }
            }
        }
    }

    fun limpiarSnackbar() {
        _uiState.update { it.copy(mensajeSnackbar = null) }
    }
}
