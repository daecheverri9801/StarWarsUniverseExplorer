package com.example.starwarsuniverseexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.starwarsuniverseexplorer.data.repository.StarWarsRepository
import com.example.starwarsuniverseexplorer.ui.state.FilmCharactersState
import com.example.starwarsuniverseexplorer.ui.state.FilmDetailUiModel
import com.example.starwarsuniverseexplorer.ui.state.UiState
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FilmDetailViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<FilmDetailUiModel>>(UiState.Loading)
    val uiState: StateFlow<UiState<FilmDetailUiModel>> = _uiState.asStateFlow()

    private val _charactersState = MutableStateFlow(FilmCharactersState())
    val charactersState: StateFlow<FilmCharactersState> = _charactersState.asStateFlow()

    private var allCharacterUrls: List<String> = emptyList()
    private var loadedCount: Int = 0

    private val pageSize = 10

    fun loadFilm(id: Int) {
        _uiState.value = UiState.Loading
        _charactersState.value = FilmCharactersState()
        allCharacterUrls = emptyList()
        loadedCount = 0

        viewModelScope.launch {
            val result = repository.getFilmById(id)

            result.onSuccess { film ->
                allCharacterUrls = film.characters

                val uiModel = FilmDetailUiModel(
                    title = film.title,
                    episodeId = film.episodeId,
                    director = film.director,
                    producer = film.producer,
                    releaseDate = film.releaseDate,
                    openingCrawl = film.openingCrawl,
                    characterUrls = film.characters
                )

                _uiState.value = UiState.Success(uiModel)

                // Carga inicial de personajes (primer chunk)
                loadMoreCharacters()

            }.onFailure { error ->
                _uiState.value = UiState.Error(
                    message = "No se pudo cargar el detalle de la película.",
                    cause = error
                )
            }
        }
    }

    fun loadMoreCharacters() {
        val current = _charactersState.value
        if (current.isLoading || !current.canLoadMore) return

        val start = loadedCount
        val endExclusive = (loadedCount + pageSize).coerceAtMost(allCharacterUrls.size)
        if (start >= endExclusive) {
            _charactersState.value = current.copy(canLoadMore = false)
            return
        }

        val chunk = allCharacterUrls.subList(start, endExclusive)

        _charactersState.value = current.copy(isLoading = true, error = null)

        viewModelScope.launch {
            val deferreds = chunk.map { url ->
                async {
                    repository.getPersonByUrl(url).getOrNull()?.name ?: "Personaje desconocido"
                }
            }

            try {
                val names = deferreds.awaitAll()
                loadedCount = endExclusive

                val newList = current.loadedNames + names
                val canLoadMore = loadedCount < allCharacterUrls.size

                _charactersState.value = FilmCharactersState(
                    isLoading = false,
                    loadedNames = newList,
                    canLoadMore = canLoadMore,
                    error = null
                )
            } catch (e: Exception) {
                _charactersState.value = current.copy(
                    isLoading = false,
                    error = "Falló cargar personajes. Reintenta."
                )
            }
        }
    }

    fun retryLoadCharacters() {
        loadMoreCharacters()
    }
}
