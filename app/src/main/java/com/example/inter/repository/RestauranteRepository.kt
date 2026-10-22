package com.example.inter.repository

import com.example.inter.model.Restaurante
import com.example.inter.model.RestauranteDao

class RestauranteRepository(private val dao: RestauranteDao) {
    suspend fun obtenerRestaurantes() = dao.obtenerRestaurantes()
    suspend fun insertar(restaurante: Restaurante) = dao.insertar(restaurante)
    suspend fun actualizar(restaurante: Restaurante) = dao.actualizar(restaurante)
    suspend fun eliminar(restaurante: Restaurante) = dao.eliminar(restaurante)
}
