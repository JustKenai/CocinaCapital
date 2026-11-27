package com.example.inter.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inter.model.Plato
import com.example.inter.repository.PlatoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlatoViewModel(private val repository: PlatoRepository) : ViewModel() {
    private val _estado = MutableStateFlow(PlatoUIState())
    val estado: StateFlow<PlatoUIState> = _estado.asStateFlow()

    private val _platos = MutableStateFlow<List<Plato>>(emptyList())
    val platos: StateFlow<List<Plato>> = _platos.asStateFlow()

    init {
        cargarPlatos()
    }

    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null), mensaje = null) }
    }

    fun onDescripcionChange(valor: String) {
        _estado.update { it.copy(descripcion = valor, errores = it.errores.copy(descripcion = null), mensaje = null) }
    }

    fun onPrecioChange(valor: String) {
        _estado.update { it.copy(precio = valor, errores = it.errores.copy(precio = null), mensaje = null) }
    }

    fun onDisponibleChange(valor: Boolean) {
        _estado.update { it.copy(disponible = valor) }
    }

    fun cargarPlatos() {
        viewModelScope.launch {
            try {
                _platos.value = repository.obtenerPlatos()
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = "Error de conexión al cargar platos: ${e.localizedMessage}") }
            }
        }
    }

    fun validarFormulario(): Boolean {
        val s = _estado.value
        val precio = s.precio.trim().replace(',', '.').toDoubleOrNull()
        val errores = PlatoErrores(
            nombre = if (s.nombre.isBlank()) "El nombre no puede estar vacío" else null,
            descripcion = if (s.descripcion.isBlank()) "La descripción no puede estar vacía" else null,
            precio = if (precio == null || precio <= 0) "Ingrese un precio mayor que cero" else null
        )
        _estado.update { it.copy(errores = errores) }
        return errores.nombre == null && errores.descripcion == null && errores.precio == null
    }

    fun guardarPlato() {
        if (!validarFormulario()) return
        val s = _estado.value
        viewModelScope.launch {
            try {
                repository.insertar(
                    Plato(
                        nombre = s.nombre.trim(),
                        descripcion = s.descripcion.trim(),
                        precio = s.precio.trim().replace(',', '.').toDouble(),
                        disponible = s.disponible
                    )
                )
                _platos.value = repository.obtenerPlatos()
                _estado.value = PlatoUIState(mensaje = "Plato guardado correctamente en el servidor.")
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = "No se pudo guardar el plato: ${e.localizedMessage}") }
            }
        }
    }

    fun eliminarPlato(plato: Plato) {
        viewModelScope.launch {
            try {
                repository.eliminar(plato)
                _platos.value = repository.obtenerPlatos()
                _estado.update { it.copy(mensaje = "Plato eliminado del servidor.") }
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = "No se pudo eliminar el plato: ${e.localizedMessage}") }
            }
        }
    }
}