package com.example.starwarsuniverseexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.starwarsuniverseexplorer.data.model.StarshipDto
import com.example.starwarsuniverseexplorer.data.repository.StarWarsRepository
import com.example.starwarsuniverseexplorer.ui.state.StarshipPagingState
import com.example.starwarsuniverseexplorer.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StarshipsViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<StarshipDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<StarshipDto>>> = _uiState.asStateFlow()

    private val _pagingState = MutableStateFlow(StarshipPagingState())
    val pagingState: StateFlow<StarshipPagingState> = _pagingState.asStateFlow()

    private var allStarships: MutableList<StarshipDto> = mutableListOf()
    private var currentQuery: String = ""

    fun loadFirstPage() {
        _uiState.value = UiState.Loading
        _pagingState.value = StarshipPagingState()
        allStarships = mutableListOf()
        currentQuery = ""

        viewModelScope.launch {
            val result = repository.getStarships(page = 1)
            result.onSuccess { response ->
                allStarships.addAll(response.results)
                _pagingState.value = _pagingState.value.copy(
                    canLoadMore = response.next != null,
                    currentPage = 1,
                    loadMoreError = null
                )
                _uiState.value = UiState.Success(applyQuery(allStarships, currentQuery))
            }.onFailure { e ->
                _uiState.value = UiState.Error("No se pudieron cargar las naves.", e)
            }
        }
    }

    fun loadNextPage() {
        val paging = _pagingState.value
        if (paging.isLoadingMore || !paging.canLoadMore) return

        val nextPage = paging.currentPage + 1
        _pagingState.value = paging.copy(isLoadingMore = true, loadMoreError = null)

        viewModelScope.launch {
            val result = repository.getStarships(page = nextPage)
            result.onSuccess { response ->
                allStarships.addAll(response.results)
                _pagingState.value = _pagingState.value.copy(
                    isLoadingMore = false,
                    canLoadMore = response.next != null,
                    currentPage = nextPage,
                    loadMoreError = null
                )
                _uiState.value = UiState.Success(applyQuery(allStarships, currentQuery))
            }.onFailure {
                _pagingState.value = _pagingState.value.copy(
                    isLoadingMore = false,
                    loadMoreError = "Falló cargar más naves. Reintenta."
                )
            }
        }
    }

    fun retryLoadMore() = loadNextPage()

    fun search(query: String) {
        currentQuery = query.trim()
        _uiState.value = UiState.Success(applyQuery(allStarships, currentQuery))
    }

    private fun applyQuery(list: List<StarshipDto>, query: String): List<StarshipDto> {
        if (query.isBlank()) return list
        return list.filter { it.name.contains(query, ignoreCase = true) }
    }
}
