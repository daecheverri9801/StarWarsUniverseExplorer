package com.example.starwarsuniverseexplorer.ui.state

data class FilmCharactersState(
    val isLoading: Boolean = false,
    val loadedNames: List<String> = emptyList(),
    val canLoadMore: Boolean = true,
    val error: String? = null
)
