package com.example.rickmortypedia.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickmortypedia.model.Personaje
import com.example.rickmortypedia.repository.PersonajesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class DetailsCharacterViewModel @Inject constructor(
    private val repository: PersonajesRepository,
    savedStateHandle: SavedStateHandle
): ViewModel() {

    private val _personaje = MutableStateFlow<Personaje?>(null)
    val personaje: StateFlow<Personaje?> = _personaje

    init {
        val id = savedStateHandle.get<Int>("idCharacter") ?: throw IllegalArgumentException("Falta idCharacter en nav args")
        viewModelScope.launch {
            _personaje.value = repository.getPersonaje(id = id)
        }
    }
}