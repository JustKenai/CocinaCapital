package com.example.inter.viewmodel

import com.example.inter.model.Usuario
import com.example.inter.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: UsuarioRepository
    private lateinit var viewModel: UsuarioViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        coEvery { repository.obtenerUsuarios() } returns emptyList()
        viewModel = UsuarioViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cargarUsuarios actualiza lista y maneja excepcion`() = runTest {
        val lista = listOf(Usuario(1, "Carlos", "carlos@test.cl", "1234"))
        coEvery { repository.obtenerUsuarios() } returns lista

        viewModel.cargarUsuarios()
        advanceUntilIdle()
        assertEquals(lista, viewModel.usuarios.value)

        coEvery { repository.obtenerUsuarios() } throws RuntimeException("Error BD")
        viewModel.cargarUsuarios()
        advanceUntilIdle()
        assertEquals("No se pudieron cargar los usuarios.", viewModel.mensaje.value)
    }

    @Test
    fun `insertarUsuario valida campos y registra o maneja errores`() = runTest {
        advanceUntilIdle()

        viewModel.insertarUsuario("   ", "carlos@test.cl", "1234")
        assertEquals("Ingresa el nombre.", viewModel.mensaje.value)

        viewModel.insertarUsuario("Carlos", "correo-invalido", "1234")
        assertEquals("Ingresa un correo válido.", viewModel.mensaje.value)

        viewModel.insertarUsuario("Carlos", "carlos@test.cl", "123")
        assertEquals("La contraseña debe tener al menos 4 caracteres.", viewModel.mensaje.value)

        // Registro exitoso
        viewModel.insertarUsuario("María", "maria@test.cl", "abcd")
        advanceUntilIdle()
        coVerify(exactly = 1) {
            repository.insertar(match { it.nombre == "María" && it.correo == "maria@test.cl" })
        }
        assertEquals("Usuario registrado correctamente.", viewModel.mensaje.value)

        // Correo duplicado
        coEvery { repository.obtenerUsuarios() } returns listOf(
            Usuario(1, "María", "maria@test.cl", "abcd")
        )
        viewModel.cargarUsuarios()
        advanceUntilIdle()

        viewModel.insertarUsuario("Otra", "MARIA@test.cl", "9999")
        assertEquals("Ya existe un usuario con ese correo.", viewModel.mensaje.value)

        // Error al insertar
        coEvery { repository.insertar(any()) } throws RuntimeException("Error BD")
        viewModel.insertarUsuario("Pedro", "pedro@test.cl", "1234")
        advanceUntilIdle()
        assertEquals("No se pudo registrar el usuario.", viewModel.mensaje.value)
    }

    @Test
    fun `iniciarSesion valida campos vacios credenciales y errores`() = runTest {
        advanceUntilIdle()

        viewModel.iniciarSesion("", "1234")
        assertEquals("Completa el correo y la contraseña.", viewModel.mensaje.value)

        val usuario = Usuario(1, "María", "maria@test.cl", "abcd")
        coEvery { repository.iniciarSesion("maria@test.cl", "abcd") } returns usuario
        viewModel.iniciarSesion("maria@test.cl", "abcd")
        advanceUntilIdle()
        assertEquals(usuario, viewModel.usuarioActual.value)
        assertEquals("¡Bienvenido/a María!", viewModel.mensaje.value)

        coEvery { repository.iniciarSesion("maria@test.cl", "mal") } returns null
        viewModel.iniciarSesion("maria@test.cl", "mal")
        advanceUntilIdle()
        assertEquals("Correo o contraseña incorrectos.", viewModel.mensaje.value)

        coEvery { repository.iniciarSesion("error@test.cl", "1234") } throws RuntimeException("Fallo")
        viewModel.iniciarSesion("error@test.cl", "1234")
        advanceUntilIdle()
        assertEquals("Error al iniciar sesión.", viewModel.mensaje.value)
    }

    @Test
    fun `recuperarContrasena valida actualiza clave o maneja errores`() = runTest {
        advanceUntilIdle()

        viewModel.recuperarContrasena("mal-correo", "1234")
        assertEquals("Ingresa un correo válido.", viewModel.mensaje.value)

        viewModel.recuperarContrasena("pedro@test.cl", "12")
        assertEquals("La contraseña debe tener al menos 4 caracteres.", viewModel.mensaje.value)

        coEvery { repository.buscarPorCorreo("no@test.cl") } returns null
        viewModel.recuperarContrasena("no@test.cl", "1234")
        advanceUntilIdle()
        assertEquals("No existe una cuenta con ese correo.", viewModel.mensaje.value)

        val pedro = Usuario(2, "Pedro", "pedro@test.cl", "1111")
        coEvery { repository.buscarPorCorreo("pedro@test.cl") } returns pedro
        viewModel.recuperarContrasena("pedro@test.cl", "2222")
        advanceUntilIdle()
        coVerify(exactly = 1) { repository.actualizar(pedro.copy(contrasena = "2222")) }
        assertEquals("Contraseña actualizada correctamente.", viewModel.mensaje.value)

        coEvery { repository.buscarPorCorreo("pedro@test.cl") } throws RuntimeException("Fallo")
        viewModel.recuperarContrasena("pedro@test.cl", "3333")
        advanceUntilIdle()
        assertEquals("No se pudo recuperar la contraseña.", viewModel.mensaje.value)
    }

    @Test
    fun `modificarPerfil valida campos actualiza perfil y maneja errores`() = runTest {
        val ana = Usuario(1, "Ana", "ana@test.cl", "claveSecreta")
        val otro = Usuario(2, "Luis", "luis@test.cl", "9999")
        coEvery { repository.obtenerUsuarios() } returns listOf(ana, otro)
        viewModel.cargarUsuarios()
        advanceUntilIdle()

        viewModel.modificarPerfil(ana, "  ", "ana@test.cl", "")
        assertEquals("Ingresa tu nombre.", viewModel.mensaje.value)

        viewModel.modificarPerfil(ana, "Ana", "correo-mal", "")
        assertEquals("Ingresa un correo válido.", viewModel.mensaje.value)

        viewModel.modificarPerfil(ana, "Ana", "LUIS@test.cl", "")
        assertEquals("Ese correo ya pertenece a otro usuario.", viewModel.mensaje.value)

        // Actualizar manteniendo contraseña
        viewModel.modificarPerfil(ana, "Ana Pérez", "ana@test.cl", "")
        advanceUntilIdle()
        coVerify(exactly = 1) {
            repository.actualizar(ana.copy(nombre = "Ana Pérez", contrasena = "claveSecreta"))
        }
        assertEquals("Ana Pérez", viewModel.usuarioActual.value?.nombre)
        assertEquals("Perfil actualizado correctamente.", viewModel.mensaje.value)

        // Actualizar cambiando contraseña
        viewModel.modificarPerfil(ana, "Ana Pérez", "ana@test.cl", "nueva123")
        advanceUntilIdle()
        coVerify(exactly = 1) {
            repository.actualizar(ana.copy(nombre = "Ana Pérez", contrasena = "nueva123"))
        }

        // Error al actualizar
        coEvery { repository.actualizar(any()) } throws RuntimeException("Error BD")
        viewModel.modificarPerfil(ana, "Ana Error", "ana@test.cl", "")
        advanceUntilIdle()
        assertEquals("No se pudo actualizar el perfil.", viewModel.mensaje.value)
    }

    @Test
    fun `cerrarSesion eliminarUsuario y limpiarMensaje funcionan correctamente`() = runTest {
        advanceUntilIdle()
        val ana = Usuario(1, "Ana", "ana@test.cl", "1234")
        val otro = Usuario(2, "Luis", "luis@test.cl", "5678")

        coEvery { repository.iniciarSesion("ana@test.cl", "1234") } returns ana
        viewModel.iniciarSesion("ana@test.cl", "1234")
        advanceUntilIdle()

        // Eliminar otro usuario mantiene sesión actual
        viewModel.eliminarUsuario(otro)
        advanceUntilIdle()
        assertEquals(ana, viewModel.usuarioActual.value)
        assertEquals("Usuario eliminado.", viewModel.mensaje.value)

        // Eliminar usuario actual limpia sesión
        viewModel.eliminarUsuario(ana)
        advanceUntilIdle()
        assertNull(viewModel.usuarioActual.value)

        // Error al eliminar
        coEvery { repository.eliminar(ana) } throws RuntimeException("Error")
        viewModel.eliminarUsuario(ana)
        advanceUntilIdle()
        assertEquals("No se pudo eliminar el usuario.", viewModel.mensaje.value)

        // Cerrar sesión y limpiar mensaje
        viewModel.cerrarSesion()
        assertEquals("Sesión cerrada.", viewModel.mensaje.value)
        viewModel.limpiarMensaje()
        assertNull(viewModel.mensaje.value)
    }
}