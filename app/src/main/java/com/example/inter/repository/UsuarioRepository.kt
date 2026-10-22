package com.example.inter.repository

import com.example.inter.model.Usuario
import com.example.inter.model.UsuarioDao

class UsuarioRepository(private val dao: UsuarioDao) {
    suspend fun obtenerUsuarios() = dao.obtenerUsuarios()
    suspend fun insertar(usuario: Usuario) = dao.insertar(usuario)
    suspend fun eliminar(usuario: Usuario) = dao.eliminar(usuario)
}
