package com.example.inter.viewmodel

import com.example.inter.model.Restaurante
import com.example.inter.repository.RestauranteRepository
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RestauranteViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: RestauranteRepository
    private lateinit var viewModel: RestauranteViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        coEvery { repository.obtenerRestaurantes() } returns emptyList()
        viewModel = RestauranteViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `guardarRestaurante valida campos obligatorios`() = runTest {
        advanceUntilIdle()

        viewModel.guardarRestaurante("", "Chilena", "Calle 1", "", "Desc", "", "", "", "")
        assertEquals("Ingresa el nombre del restaurante.", viewModel.mensaje.value)

        viewModel.guardarRestaurante("Local", "", "Calle 1", "", "Desc", "", "", "", "")
        assertEquals("Ingresa la categoría gastronómica.", viewModel.mensaje.value)

        viewModel.guardarRestaurante("Local", "Chilena", "", "", "Desc", "", "", "", "")
        assertEquals("Ingresa la dirección del restaurante.", viewModel.mensaje.value)
    }

    @Test
    fun `guardarRestaurante exige precio mayor a cero si hay promocion`() = runTest {
        advanceUntilIdle()

        viewModel.guardarRestaurante(
            nombre = "Burger House",
            categoria = "Hamburguesas",
            direccion = "Av. Italia 450",
            telefono = "987654321",
            descripcion = "Artesanales",
            menuDestacado = "Doble queso",
            promocion = "Combo viernes",
            precioPromocionTexto = "0",
            experiencia = "Terraza"
        )

        assertEquals("Ingresa un precio mayor que cero para la promoción.", viewModel.mensaje.value)
        coVerify(exactly = 0) { repository.insertar(any()) }
    }

    @Test
    fun `guardarRestaurante inserta correctamente cuando los datos son validos`() = runTest {
        advanceUntilIdle()

        viewModel.guardarRestaurante(
            nombre = "Burger House",
            categoria = "Hamburguesas",
            direccion = "Av. Italia 450",
            telefono = "987654321",
            descripcion = "Artesanales",
            menuDestacado = "Doble queso",
            promocion = "Combo viernes",
            precioPromocionTexto = "8990",
            experiencia = "Terraza"
        )
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.insertar(any()) }
        assertEquals("Restaurante guardado correctamente.", viewModel.mensaje.value)
    }

    @Test
    fun `eliminarRestaurante elimina y actualiza mensaje`() = runTest {
        advanceUntilIdle()
        val restaurante = Restaurante(1, "Local", "Cat", "Dir", "", "Desc", "", "", 0.0, "")

        viewModel.eliminarRestaurante(restaurante)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.eliminar(restaurante) }
        assertEquals("Restaurante eliminado.", viewModel.mensaje.value)
    }
}
