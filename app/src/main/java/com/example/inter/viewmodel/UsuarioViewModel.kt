
package com.example.inter.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inter.model.Usuario
import com.example.inter.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsuarioViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    init {
        cargarUsuarios()
    }

    // CARGAR USUARIOS
    fun cargarUsuarios() {
        viewModelScope.launch {
            try {
                _usuarios.value = repository.obtenerUsuarios()
            } catch (e: Exception) {
                _mensaje.value = "No se pudieron cargar los usuarios."
            }
        }
    }

    // REGISTRO
    fun insertarUsuario(
        nombre: String,
        correo: String,
        contrasena: String
    ) {
        val nombreLimpio = nombre.trim()
        val correoLimpio = correo.trim()

        when {
            nombreLimpio.isBlank() ->
                _mensaje.value = "Ingresa el nombre."

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(correoLimpio).matches() ->
                _mensaje.value = "Ingresa un correo válido."

            contrasena.length < 4 ->
                _mensaje.value = "La contraseña debe tener al menos 4 caracteres."

            _usuarios.value.any {
                it.correo.equals(correoLimpio, ignoreCase = true)
            } ->
                _mensaje.value = "Ya existe un usuario con ese correo."

            else -> viewModelScope.launch {
                try {
                    repository.insertar(
                        Usuario(
                            nombre = nombreLimpio,
                            correo = correoLimpio,
                            contrasena = contrasena
                        )
                    )

                    cargarUsuarios()
                    _mensaje.value = "Usuario registrado correctamente."

                } catch (e: Exception) {
                    _mensaje.value = "No se pudo registrar el usuario."
                }
            }
        }
    }

    // INICIO DE SESIÓN
    fun iniciarSesion(correo: String, contrasena: String) {
        val correoLimpio = correo.trim()

        if (correoLimpio.isBlank() || contrasena.isBlank()) {
            _mensaje.value = "Completa el correo y la contraseña."
            return
        }

        viewModelScope.launch {
            try {
                val usuario = repository.iniciarSesion(
                    correoLimpio,
                    contrasena
                )

                if (usuario != null) {
                    _usuarioActual.value = usuario
                    _mensaje.value = "¡Bienvenido/a ${usuario.nombre}!"
                } else {
                    _mensaje.value = "Correo o contraseña incorrectos."
                }

            } catch (e: Exception) {
                _mensaje.value = "Error al iniciar sesión."
            }
        }
    }

    // RECUPERACIÓN DE CONTRASEÑA
    // Versión académica: requiere verificación adicional para producción.
    fun recuperarContrasena(
        correo: String,
        nuevaContrasena: String
    ) {
        val correoLimpio = correo.trim()

        when {
            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(correoLimpio).matches() ->
                _mensaje.value = "Ingresa un correo válido."

            nuevaContrasena.length < 4 ->
                _mensaje.value = "La contraseña debe tener al menos 4 caracteres."

            else -> viewModelScope.launch {
                try {
                    val usuario = repository.buscarPorCorreo(correoLimpio)

                    if (usuario == null) {
                        _mensaje.value = "No existe una cuenta con ese correo."
                    } else {
                        repository.actualizar(
                            usuario.copy(contrasena = nuevaContrasena)
                        )

                        cargarUsuarios()
                        _mensaje.value = "Contraseña actualizada correctamente."
                    }

                } catch (e: Exception) {
                    _mensaje.value = "No se pudo recuperar la contraseña."
                }
            }
        }
    }

    // MODIFICAR PERFIL
    fun modificarPerfil(
        usuario: Usuario,
        nombre: String,
        correo: String,
        nuevaContrasena: String
    ) {
        val nombreLimpio = nombre.trim()
        val correoLimpio = correo.trim()

        when {
            nombreLimpio.isBlank() ->
                _mensaje.value = "Ingresa tu nombre."

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(correoLimpio).matches() ->
                _mensaje.value = "Ingresa un correo válido."

            _usuarios.value.any {
                it.id != usuario.id &&
                        it.correo.equals(correoLimpio, ignoreCase = true)
            } ->
                _mensaje.value = "Ese correo ya pertenece a otro usuario."

            else -> viewModelScope.launch {
                try {
                    val usuarioActualizado = usuario.copy(
                        nombre = nombreLimpio,
                        correo = correoLimpio,
                        contrasena = if (nuevaContrasena.isBlank()) {
                            usuario.contrasena
                        } else {
                            nuevaContrasena
                        }
                    )

                    repository.actualizar(usuarioActualizado)

                    _usuarioActual.value = usuarioActualizado
                    cargarUsuarios()

                    _mensaje.value = "Perfil actualizado correctamente."

                } catch (e: Exception) {
                    _mensaje.value = "No se pudo actualizar el perfil."
                }
            }
        }
    }

    // CERRAR SESIÓN
    fun cerrarSesion() {
        _usuarioActual.value = null
        _mensaje.value = "Sesión cerrada."
    }

    // ELIMINAR USUARIO
    fun eliminarUsuario(usuario: Usuario) {
        viewModelScope.launch {
            try {
                repository.eliminar(usuario)

                if (_usuarioActual.value?.id == usuario.id) {
                    _usuarioActual.value = null
                }

                cargarUsuarios()
                _mensaje.value = "Usuario eliminado."

            } catch (e: Exception) {
                _mensaje.value = "No se pudo eliminar el usuario."
            }
        }
    }

    // LIMPIAR MENSAJES
    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
