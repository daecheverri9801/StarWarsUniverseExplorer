package com.example.starwarsuniverseexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.starwarsuniverseexplorer.data.model.PlanetDto
import com.example.starwarsuniverseexplorer.data.repository.StarWarsRepository
import com.example.starwarsuniverseexplorer.ui.state.PlanetPagingState
import com.example.starwarsuniverseexplorer.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlanetsViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<PlanetDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PlanetDto>>> = _uiState.asStateFlow()

    private val _pagingState = MutableStateFlow(PlanetPagingState())
    val pagingState: StateFlow<PlanetPagingState> = _pagingState.asStateFlow()

    private var allPlanets: MutableList<PlanetDto> = mutableListOf()
    private var currentQuery: String = ""

    fun loadFirstPage() {
        _uiState.value = UiState.Loading
        _pagingState.value = PlanetPagingState()
        allPlanets = mutableListOf()
        currentQuery = ""

        viewModelScope.launch {
            val result = repository.getPlanets(page = 1)
            result.onSuccess { response ->
                allPlanets.addAll(response.results)
                _pagingState.value = _pagingState.value.copy(
                    canLoadMore = response.next != null,
                    currentPage = 1,
                    loadMoreError = null
                )
                _uiState.value = UiState.Success(applyQuery(allPlanets, currentQuery))
            }.onFailure { e ->
                _uiState.value = UiState.Error("No se pudieron cargar los planetas.", e)
            }
        }
    }

    fun loadNextPage() {
        val paging = _pagingState.value
        if (paging.isLoadingMore || !paging.canLoadMore) return

        val nextPage = paging.currentPage + 1
        _pagingState.value = paging.copy(isLoadingMore = true, loadMoreError = null)

        viewModelScope.launch {
            val result = repository.getPlanets(page = nextPage)
            result.onSuccess { response ->
                allPlanets.addAll(response.results)
                _pagingState.value = _pagingState.value.copy(
                    isLoadingMore = false,
                    canLoadMore = response.next != null,
                    currentPage = nextPage,
                    loadMoreError = null
                )
                _uiState.value = UiState.Success(applyQuery(allPlanets, currentQuery))
            }.onFailure {
                _pagingState.value = _pagingState.value.copy(
                    isLoadingMore = false,
                    loadMoreError = "Falló cargar más planetas. Reintenta."
                )
            }
        }
    }

    fun retryLoadMore() = loadNextPage()

    fun search(query: String) {
        currentQuery = query.trim()
        _uiState.value = UiState.Success(applyQuery(allPlanets, currentQuery))
    }

    private fun applyQuery(list: List<PlanetDto>, query: String): List<PlanetDto> {
        if (query.isBlank()) return list
        return list.filter { it.name.contains(query, ignoreCase = true) }
    }
}
