package com.example.inter.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inter.model.Restaurante
import com.example.inter.repository.RestauranteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RestauranteViewModel(private val repository: RestauranteRepository) : ViewModel() {
    private val _restaurantes = MutableStateFlow<List<Restaurante>>(emptyList())
    val restaurantes: StateFlow<List<Restaurante>> = _restaurantes.asStateFlow()
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()
    init { cargarRestaurantes() }
    fun cargarRestaurantes() { viewModelScope.launch { _restaurantes.value = repository.obtenerRestaurantes() } }

    fun guardarRestaurante(nombre: String, categoria: String, direccion: String, telefono: String, descripcion: String,
        menuDestacado: String, promocion: String, precioPromocionTexto: String, experiencia: String) {
        val precio = precioPromocionTexto.trim().replace(',', '.').toDoubleOrNull()
        when {
            nombre.isBlank() -> _mensaje.value = "Ingresa el nombre del restaurante."
            categoria.isBlank() -> _mensaje.value = "Ingresa la categoría gastronómica."
            direccion.isBlank() -> _mensaje.value = "Ingresa la dirección del restaurante."
            descripcion.isBlank() -> _mensaje.value = "Ingresa una descripción."
            promocion.isNotBlank() && (precio == null || precio <= 0.0) -> _mensaje.value = "Ingresa un precio mayor que cero para la promoción."
            precio != null && precio < 0.0 -> _mensaje.value = "El precio no puede ser negativo."
            else -> viewModelScope.launch {
                repository.insertar(Restaurante(nombre = nombre.trim(), categoria = categoria.trim(), direccion = direccion.trim(), telefono = telefono.trim(),
                    descripcion = descripcion.trim(), menuDestacado = menuDestacado.trim(), promocion = promocion.trim(),
                    precioPromocion = precio ?: 0.0, experiencia = experiencia.trim(), activo = true))
                _restaurantes.value = repository.obtenerRestaurantes()
                _mensaje.value = "Restaurante guardado correctamente."
            }
        }
    }
    fun eliminarRestaurante(restaurante: Restaurante) { viewModelScope.launch { repository.eliminar(restaurante); _restaurantes.value = repository.obtenerRestaurantes(); _mensaje.value = "Restaurante eliminado." } }
}
