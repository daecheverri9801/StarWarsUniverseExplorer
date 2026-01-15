package com.example.starwarsuniverseexplorer.ui.state

data class PersonDetailUiModel(
    val name: String,
    val height: String,
    val mass: String,
    val gender: String,
    val birthYear: String,
    val hairColor: String,
    val eyeColor: String,
    val homeworldName: String,          // Resuelto desde URL
    val filmTitles: List<String>        // Resuelto desde URLs
)
