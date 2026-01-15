package com.example.starwarsuniverseexplorer.ui.state

data class StarshipPagingState(
    val isLoadingMore: Boolean = false,
    val canLoadMore: Boolean = true,
    val currentPage: Int = 1,
    val loadMoreError: String? = null
)
