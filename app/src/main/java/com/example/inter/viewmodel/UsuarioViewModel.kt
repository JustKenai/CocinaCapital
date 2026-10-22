package com.example.inter.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inter.model.Usuario
import com.example.inter.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsuarioViewModel(private val repository: UsuarioRepository) : ViewModel() {
    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()
    init { cargarUsuarios() }
    fun cargarUsuarios() { viewModelScope.launch { _usuarios.value = repository.obtenerUsuarios() } }
    fun insertarUsuario(nombre: String, correo: String, contrasena: String) {
        when {
            nombre.isBlank() -> _mensaje.value = "Ingresa el nombre."
            !android.util.Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() -> _mensaje.value = "Ingresa un correo válido."
            contrasena.length < 4 -> _mensaje.value = "La contraseña debe tener al menos 4 caracteres para esta demostración."
            _usuarios.value.any { it.correo.equals(correo.trim(), ignoreCase = true) } -> _mensaje.value = "Ya existe un usuario con ese correo."
            else -> viewModelScope.launch {
                try {
                    repository.insertar(Usuario(nombre = nombre.trim(), correo = correo.trim(), contrasena = contrasena))
                    _usuarios.value = repository.obtenerUsuarios()
                    _mensaje.value = "Usuario guardado correctamente."
                } catch (_: Exception) { _mensaje.value = "No se pudo guardar. Revisa si el correo ya está registrado." }
            }
        }
    }
    fun eliminarUsuario(usuario: Usuario) { viewModelScope.launch { repository.eliminar(usuario); _usuarios.value = repository.obtenerUsuarios(); _mensaje.value = "Usuario eliminado." } }
}
