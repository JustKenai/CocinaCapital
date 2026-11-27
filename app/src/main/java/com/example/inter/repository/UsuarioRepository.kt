
package com.example.inter.repository

import com.example.inter.model.Usuario
import com.example.inter.model.UsuarioDao

class UsuarioRepository(private val dao: UsuarioDao) {

    suspend fun obtenerUsuarios() =
        dao.obtenerUsuarios()

    suspend fun insertar(usuario: Usuario) =
        dao.insertar(usuario)

    suspend fun eliminar(usuario: Usuario) =
        dao.eliminar(usuario)

    suspend fun buscarPorCorreo(correo: String): Usuario? =
        dao.buscarPorCorreo(correo)

    suspend fun iniciarSesion(
        correo: String,
        contrasena: String
    ): Usuario? =
        dao.iniciarSesion(correo, contrasena)

    suspend fun actualizar(usuario: Usuario) =
        dao.actualizar(usuario)
}


