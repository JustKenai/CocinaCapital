package com.example.inter.repository

import com.example.inter.model.Plato
import com.example.inter.model.PlatoDao
import com.example.inter.network.PlatoApi
import com.example.inter.network.RetrofitClient

class PlatoRepository(
    private val dao: PlatoDao? = null,
    private val api: PlatoApi = RetrofitClient.api
) {
    suspend fun obtenerPlatos(): List<Plato> {
        return api.buscarTodo()
    }

    suspend fun insertar(plato: Plato): Plato {
        return api.guardar(plato)
    }

    suspend fun eliminar(plato: Plato) {
        val response = api.eliminar(plato.id)
        if (!response.isSuccessful) {
            throw Exception("Error al eliminar plato: HTTP ${response.code()}")
        }
    }
}