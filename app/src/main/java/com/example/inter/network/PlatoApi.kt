
package com.example.inter.network

import com.example.inter.model.Plato
import retrofit2.Response
import retrofit2.http.*

interface PlatoApi {

    @GET("api/plato")
    suspend fun buscarTodo(): List<Plato>

    @GET("api/plato/{id}")
    suspend fun buscarPorId(@Path("id") id: Int): Plato

    @POST("api/plato")
    suspend fun guardar(@Body plato: Plato): Plato

    @PUT("api/plato/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body plato: Plato): Plato

    @DELETE("api/plato/{id}")
    suspend fun eliminar(@Path("id") id: Int): Response<Unit>
}