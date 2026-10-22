package com.example.inter.viewmodel

data class PlatoUIState(
    val nombre: String = "", val descripcion: String = "", val precio: String = "",
    val disponible: Boolean = true, val errores: PlatoErrores = PlatoErrores(), val mensaje: String? = null
)
