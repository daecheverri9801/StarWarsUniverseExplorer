package com.example.starwarsuniverseexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.starwarsuniverseexplorer.data.model.FilmDto
import com.example.starwarsuniverseexplorer.data.repository.StarWarsRepository
import com.example.starwarsuniverseexplorer.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FilmsViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<FilmDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<FilmDto>>> = _uiState.asStateFlow()

    fun loadFilms() {
        _uiState.value = UiState.Loading

        viewModelScope.launch {
            val result = repository.getFilms()

            result.onSuccess { response ->
                _uiState.value = UiState.Success(response.results)
            }.onFailure { error ->
                _uiState.value = UiState.Error(
                    message = "No se pudieron cargar las películas.",
                    cause = error
                )
            }
        }
    }
}
