package com.example.inter.viewmodel

import androidx.lifecycle.ViewModel
import com.example.inter.repository.PlatoRepository
import com.example.inter.repository.RestauranteRepository
import com.example.inter.repository.UsuarioRepository
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelFactoriesTest {

    private val testDispatcher = StandardTestDispatcher()

    private class ViewModelFalso : ViewModel()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `factories crean instancias correctas de cada ViewModel`() {
        val platoVM = PlatoViewModelFactory(mockk(relaxed = true)).create(PlatoViewModel::class.java)
        val restVM = RestauranteViewModelFactory(mockk(relaxed = true)).create(RestauranteViewModel::class.java)
        val userVM = UsuarioViewModelFactory(mockk(relaxed = true)).create(UsuarioViewModel::class.java)

        assertTrue(platoVM is PlatoViewModel)
        assertTrue(restVM is RestauranteViewModel)
        assertTrue(userVM is UsuarioViewModel)
    }

    @Test
    fun `factories lanzan IllegalArgumentException ante clase desconocida`() {
        assertThrows(IllegalArgumentException::class.java) {
            PlatoViewModelFactory(mockk()).create(ViewModelFalso::class.java)
        }
        assertThrows(IllegalArgumentException::class.java) {
            RestauranteViewModelFactory(mockk()).create(ViewModelFalso::class.java)
        }
        assertThrows(IllegalArgumentException::class.java) {
            UsuarioViewModelFactory(mockk()).create(ViewModelFalso::class.java)
        }
    }
}
