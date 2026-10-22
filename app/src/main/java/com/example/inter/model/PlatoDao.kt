package com.example.inter.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PlatoDao {
    @Query("SELECT * FROM plato ORDER BY id DESC") suspend fun obtenerPlatos(): List<Plato>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertar(plato: Plato)
    @Delete suspend fun eliminar(plato: Plato)
}
