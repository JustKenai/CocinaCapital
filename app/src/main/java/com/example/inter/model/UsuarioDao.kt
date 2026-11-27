package com.example.inter.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface UsuarioDao {

    @Query("SELECT * FROM usuarios ORDER BY id DESC")
    suspend fun obtenerUsuarios(): List<Usuario>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: Usuario)

    @Delete
    suspend fun eliminar(usuario: Usuario)

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): Usuario?

    @Query("""
        SELECT * FROM usuarios
        WHERE correo = :correo AND contrasena = :contrasena
        LIMIT 1
    """)
    suspend fun iniciarSesion(
        correo: String,
        contrasena: String
    ): Usuario?

    @Update
    suspend fun actualizar(usuario: Usuario)
}
