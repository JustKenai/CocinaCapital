package com.example.inter.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface RestauranteDao {
    @Query("SELECT * FROM restaurantes ORDER BY nombre ASC") suspend fun obtenerRestaurantes(): List<Restaurante>
    @Query("SELECT * FROM restaurantes WHERE activo = 1 ORDER BY nombre ASC") suspend fun obtenerRestaurantesActivos(): List<Restaurante>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertar(restaurante: Restaurante)
    @Update suspend fun actualizar(restaurante: Restaurante)
    @Delete suspend fun eliminar(restaurante: Restaurante)
}
