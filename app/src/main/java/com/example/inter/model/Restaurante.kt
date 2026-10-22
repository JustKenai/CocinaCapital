package com.example.inter.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurantes")
data class Restaurante(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val categoria: String,
    val direccion: String,
    val telefono: String,
    val descripcion: String,
    val menuDestacado: String,
    val promocion: String,
    val precioPromocion: Double,
    val experiencia: String,
    val activo: Boolean = true
)
