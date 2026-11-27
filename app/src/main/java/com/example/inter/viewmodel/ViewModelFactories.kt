package com.example.inter.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.inter.repository.PlatoRepository
import com.example.inter.repository.RestauranteRepository
import com.example.inter.repository.UsuarioRepository

class PlatoViewModelFactory(private val repository: PlatoRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlatoViewModel::class.java)) return PlatoViewModel(repository) as T
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}

class RestauranteViewModelFactory(private val repository: RestauranteRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RestauranteViewModel::class.java)) return RestauranteViewModel(repository) as T
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}

class UsuarioViewModelFactory(private val repository: UsuarioRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsuarioViewModel::class.java)) return UsuarioViewModel(repository) as T
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}