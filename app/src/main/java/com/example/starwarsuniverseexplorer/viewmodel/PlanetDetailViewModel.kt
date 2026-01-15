package com.example.starwarsuniverseexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.starwarsuniverseexplorer.data.model.PlanetDto
import com.example.starwarsuniverseexplorer.data.repository.StarWarsRepository
import com.example.starwarsuniverseexplorer.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlanetDetailViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PlanetDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<PlanetDto>> = _uiState.asStateFlow()

    fun loadPlanet(id: Int) {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.getPlanetById(id)
            result.onSuccess { _uiState.value = UiState.Success(it) }
                .onFailure { _uiState.value = UiState.Error("No se pudo cargar el planeta.", it) }
        }
    }
}
