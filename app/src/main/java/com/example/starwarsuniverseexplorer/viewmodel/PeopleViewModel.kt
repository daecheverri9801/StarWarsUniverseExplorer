package com.example.starwarsuniverseexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.starwarsuniverseexplorer.data.model.PersonDto
import com.example.starwarsuniverseexplorer.data.repository.StarWarsRepository
import com.example.starwarsuniverseexplorer.ui.state.PeoplePagingState
import com.example.starwarsuniverseexplorer.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeopleViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<PersonDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PersonDto>>> = _uiState.asStateFlow()

    private val _pagingState = MutableStateFlow(PeoplePagingState())
    val pagingState: StateFlow<PeoplePagingState> = _pagingState.asStateFlow()

    private var allPeople: MutableList<PersonDto> = mutableListOf()
    private var currentQuery: String = ""

    fun loadFirstPage() {
        _uiState.value = UiState.Loading
        _pagingState.value = PeoplePagingState(isLoadingMore = false, canLoadMore = true, currentPage = 1, loadMoreError = null)
        allPeople = mutableListOf()
        currentQuery = ""

        viewModelScope.launch {
            val result = repository.getPeople(page = 1)

            result.onSuccess { response ->
                allPeople.addAll(response.results)
                _pagingState.value = _pagingState.value.copy(
                    canLoadMore = (response.next != null),
                    currentPage = 1,
                    loadMoreError = null
                )
                _uiState.value = UiState.Success(applyQuery(allPeople, currentQuery))
            }.onFailure { error ->
                _uiState.value = UiState.Error(
                    message = "No se pudieron cargar los personajes.",
                    cause = error
                )
            }
        }
    }

    fun loadNextPage() {
        val paging = _pagingState.value
        if (paging.isLoadingMore || !paging.canLoadMore) return

        val nextPage = paging.currentPage + 1
        _pagingState.value = paging.copy(isLoadingMore = true, loadMoreError = null)

        viewModelScope.launch {
            val result = repository.getPeople(page = nextPage)

            result.onSuccess { response ->
                allPeople.addAll(response.results)
                _pagingState.value = _pagingState.value.copy(
                    isLoadingMore = false,
                    canLoadMore = (response.next != null),
                    currentPage = nextPage,
                    loadMoreError = null
                )
                _uiState.value = UiState.Success(applyQuery(allPeople, currentQuery))
            }.onFailure { error ->
                _pagingState.value = _pagingState.value.copy(
                    isLoadingMore = false,
                    loadMoreError = "Falló cargar más. Reintenta."
                )
            }
        }
    }

    fun retryLoadMore() {
        // vuelve a intentar la página siguiente
        loadNextPage()
    }

    fun search(query: String) {
        currentQuery = query.trim()
        _uiState.value = UiState.Success(applyQuery(allPeople, currentQuery))
    }

    private fun applyQuery(list: List<PersonDto>, query: String): List<PersonDto> {
        if (query.isBlank()) return list
        return list.filter { it.name.contains(query, ignoreCase = true) }
    }
}
