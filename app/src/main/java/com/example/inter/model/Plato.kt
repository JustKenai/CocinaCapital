package com.example.inter.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plato")
data class Plato(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val disponible: Boolean
)
