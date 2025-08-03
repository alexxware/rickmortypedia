package com.example.rickmortypedia.api

import com.example.rickmortypedia.model.ListaPersonajesModel
import com.example.rickmortypedia.model.Personaje
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

//aqui se declara la interfaz de retrofit
interface PersonajesApiInterface {

    @GET("character")
    suspend fun getPersonajes(): ListaPersonajesModel

    @GET("character")
    suspend fun getPersonajesPage(
        @Query("page") page: Int
    ): ListaPersonajesModel

    @GET("character/{id}")
    suspend fun getPersonaje(
        @Path("id") id: Int
    ): Personaje
}