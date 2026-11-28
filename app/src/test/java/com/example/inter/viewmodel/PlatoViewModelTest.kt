package com.example.inter.viewmodel

import com.example.inter.model.Plato
import com.example.inter.repository.PlatoRepository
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlatoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: PlatoRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        coEvery { repository.obtenerPlatos() } returns emptyList()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init carga platos desde el repositorio`() = runTest {
        val lista = listOf(Plato(1, "Ceviche", "Pescado", 10000.0, true))
        coEvery { repository.obtenerPlatos() } returns lista

        val viewModel = PlatoViewModel(repository)
        advanceUntilIdle()

        assertEquals(1, viewModel.platos.value.size)
        assertEquals("Ceviche", viewModel.platos.value[0].nombre)
    }

    @Test
    fun `cargarPlatos actualiza mensaje cuando ocurre error de red`() = runTest {
        coEvery { repository.obtenerPlatos() } throws RuntimeException("Timeout")

        val viewModel = PlatoViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.estado.value.mensaje?.contains("Error de conexión al cargar platos") == true)
    }

    @Test
    fun `validarFormulario detecta campos vacios y precio invalido`() = runTest {
        val viewModel = PlatoViewModel(repository)
        advanceUntilIdle()

        viewModel.onNombreChange("")
        viewModel.onDescripcionChange("   ")
        viewModel.onPrecioChange("0")

        val esValido = viewModel.validarFormulario()

        assertFalse(esValido)
        assertNotNull(viewModel.estado.value.errores.nombre)
        assertNotNull(viewModel.estado.value.errores.descripcion)
        assertNotNull(viewModel.estado.value.errores.precio)
    }

    @Test
    fun `guardarPlato inserta plato con coma decimal y limpia formulario`() = runTest {
        val viewModel = PlatoViewModel(repository)
        advanceUntilIdle()

        val platoGuardado = Plato(1, "Lomo", "Con papas", 12500.5, true)
        coEvery { repository.insertar(any()) } returns platoGuardado
        coEvery { repository.obtenerPlatos() } returns listOf(platoGuardado)

        viewModel.onNombreChange("Lomo")
        viewModel.onDescripcionChange("Con papas")
        viewModel.onPrecioChange("12500,5")
        viewModel.onDisponibleChange(true)

        viewModel.guardarPlato()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.insertar(match { it.nombre == "Lomo" && it.precio == 12500.5 })
        }
        assertEquals("", viewModel.estado.value.nombre)
        assertEquals("Plato guardado correctamente en el servidor.", viewModel.estado.value.mensaje)
        assertNull(viewModel.estado.value.errores.nombre)
    }

    @Test
    fun `eliminarPlato elimina y actualiza la lista`() = runTest {
        val plato = Plato(3, "Tarta", "Dulce", 4500.0, true)
        coEvery { repository.obtenerPlatos() } returnsMany listOf(listOf(plato), emptyList())

        val viewModel = PlatoViewModel(repository)
        advanceUntilIdle()

        viewModel.eliminarPlato(plato)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.eliminar(plato) }
        assertTrue(viewModel.platos.value.isEmpty())
        assertEquals("Plato eliminado del servidor.", viewModel.estado.value.mensaje)
    }
    @Test
    fun `guardarPlato y eliminarPlato manejan formulario invalido y errores de servidor`() = runTest {
        val viewModel = PlatoViewModel(repository)
        advanceUntilIdle()

        viewModel.guardarPlato()
        coVerify(exactly = 0) { repository.insertar(any()) }

        coEvery { repository.insertar(any()) } throws RuntimeException("Error HTTP 500")
        viewModel.onNombreChange("Sopa")
        viewModel.onDescripcionChange("Caliente")
        viewModel.onPrecioChange("5000")
        viewModel.guardarPlato()
        advanceUntilIdle()
        assertNotNull(viewModel.estado.value.mensaje)

        val plato = Plato(5, "Jugo", "Natural", 2000.0, true)
        coEvery { repository.eliminar(plato) } throws RuntimeException("Error al eliminar")
        viewModel.eliminarPlato(plato)
        advanceUntilIdle()
        assertNotNull(viewModel.estado.value.mensaje)
    }
}