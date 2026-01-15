package com.example.starwarsuniverseexplorer.ui.state

data class FilmDetailUiModel(
    val title: String,
    val episodeId: Int,
    val director: String,
    val producer: String,
    val releaseDate: String,
    val openingCrawl: String,

    // Relaciones
    val characterUrls: List<String> // guardamos URLs para lazy loading
)
