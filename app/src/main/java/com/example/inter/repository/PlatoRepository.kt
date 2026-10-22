package com.example.inter.repository

import com.example.inter.model.Plato
import com.example.inter.model.PlatoDao

class PlatoRepository(private val dao: PlatoDao) {
    suspend fun obtenerPlatos() = dao.obtenerPlatos()
    suspend fun insertar(plato: Plato) = dao.insertar(plato)
    suspend fun eliminar(plato: Plato) = dao.eliminar(plato)
}
