package com.example.rickmortypedia.screens

import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickmortypedia.di.NetworkConnectivityObserver
import com.example.rickmortypedia.model.Personaje
import com.example.rickmortypedia.repository.PersonajesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class PersonajesViewModel @Inject constructor(
    private val repository: PersonajesRepository,
    application: Application
): ViewModel() {

    private val _state = MutableStateFlow(emptyList<Personaje>());
    val state: StateFlow<List<Personaje>> = _state

    private val _isLoading = MutableStateFlow(false);
    val isLoading: StateFlow<Boolean> = _isLoading;

    //estado para controlar la conexion de red
    private val _isNetworkAvailable = MutableStateFlow(true);
    val isNetworkAvailable: StateFlow<Boolean> = _isNetworkAvailable

    private val networkConnectivityObserver = NetworkConnectivityObserver(application)

    //numero de paginas
    private val _totalPages = MutableStateFlow(0);
    private var currentPage = 1;

    init {
        observeNetworkStatus()
        // Carga inicial solo si hay red (opcional, podrías querer cargar desde caché)
        if (_isNetworkAvailable.value) {
            viewModelScope.launch {
                _state.value = repository.getPersonajesPage().results
                _totalPages.value = repository.getPersonajes().info.pages
            }
        }
    }

    private fun observeNetworkStatus(){
        networkConnectivityObserver.observer()
            .onEach { isConnected ->
                _isNetworkAvailable.value = isConnected
                //si la conexion vuelve, intentar volver a cargar
                if(isConnected && !_isLoading.value && _state.value.isEmpty()){
                    //pagina current en 1
                    currentPage = 1
                    loadNextPage()
                }
            }
            .launchIn(viewModelScope)
    }

    fun loadNextPage(){
        if (_isLoading.value || !_isNetworkAvailable.value) return // No cargar si ya está cargando, es la última página o no hay red

        _isLoading.value = true
        viewModelScope.launch {
            try {
                if(currentPage < _totalPages.value){
                    _state.value += repository.getPersonajesPage(currentPage + 1).results
                    currentPage++
                }
            } catch (e: Exception) {
                //Manejar errores de la API (podrías tener un estado específico para errores)
                Log.e("PersonajesViewModel", "Error cargando personajes", e)
                // Si el error es por falta de red (aunque ya lo chequeamos antes, es una doble verificación)
                // podrías querer mostrar un mensaje específico.
            } finally {

                _isLoading.value = false

            }

        }
    }
}