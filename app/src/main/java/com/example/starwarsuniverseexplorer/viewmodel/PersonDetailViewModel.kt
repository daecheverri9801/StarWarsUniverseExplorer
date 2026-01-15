package com.example.starwarsuniverseexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.starwarsuniverseexplorer.data.repository.StarWarsRepository
import com.example.starwarsuniverseexplorer.ui.state.PersonDetailUiModel
import com.example.starwarsuniverseexplorer.ui.state.UiState
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PersonDetailViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PersonDetailUiModel>>(UiState.Loading)
    val uiState: StateFlow<UiState<PersonDetailUiModel>> = _uiState.asStateFlow()

    fun loadPerson(id: Int) {
        _uiState.value = UiState.Loading

        viewModelScope.launch {
            val personResult = repository.getPersonById(id)

            personResult.onSuccess { person ->

                // 1) Homeworld
                val homeworldDeferred = async {
                    repository.getPlanetByUrl(person.homeworld)
                        .getOrNull()
                        ?.name ?: "Desconocido"
                }

                // 2) Films (paralelo)
                val filmDeferreds = person.films.map { url ->
                    async {
                        repository.getFilmByUrl(url)
                            .getOrNull()
                            ?.title ?: "Película desconocida"
                    }
                }

                val homeworldName = homeworldDeferred.await()
                val filmTitles = filmDeferreds.awaitAll()

                val uiModel = PersonDetailUiModel(
                    name = person.name,
                    height = person.height,
                    mass = person.mass,
                    gender = person.gender,
                    birthYear = person.birthYear,
                    hairColor = person.hairColor,
                    eyeColor = person.eyeColor,
                    homeworldName = homeworldName,
                    filmTitles = filmTitles
                )

                _uiState.value = UiState.Success(uiModel)

            }.onFailure { error ->
                _uiState.value = UiState.Error(
                    message = "No se pudo cargar el detalle del personaje.",
                    cause = error
                )
            }
        }
    }
}
