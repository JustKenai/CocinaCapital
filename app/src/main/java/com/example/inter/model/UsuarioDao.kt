package com.example.inter.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios ORDER BY id DESC") suspend fun obtenerUsuarios(): List<Usuario>
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertar(usuario: Usuario)
    @Delete suspend fun eliminar(usuario: Usuario)
}
