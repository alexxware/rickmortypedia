package com.example.rickmortypedia.repository

import com.example.rickmortypedia.api.PersonajesApiInterface
import com.example.rickmortypedia.model.ListaPersonajesModel
import com.example.rickmortypedia.model.Personaje
import jakarta.inject.Inject

class PersonajesRepository @Inject constructor(
    private val personajesApi: PersonajesApiInterface
) {

    suspend fun getPersonajes(): ListaPersonajesModel {
        return personajesApi.getPersonajes()
    }

    suspend fun getPersonajesPage(page: Int = 1): ListaPersonajesModel {
        return personajesApi.getPersonajesPage(page)
    }

    suspend fun getPersonaje(id: Int): Personaje {
        return personajesApi.getPersonaje(id = id)
    }

}