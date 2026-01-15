package com.example.starwarsuniverseexplorer.ui.navigation

object Routes {
    const val HOME = "home"

    const val PEOPLE_LIST = "people_list"
    const val PERSON_DETAIL = "person_detail/{personId}"
    fun personDetail(personId: Int) = "person_detail/$personId"

    const val FILMS_LIST = "films_list"
    const val FILM_DETAIL = "film_detail/{filmId}"
    fun filmDetail(filmId: Int) = "film_detail/$filmId"

    const val PLANETS_LIST = "planets_list"
    const val PLANET_DETAIL = "planet_detail/{planetId}"
    fun planetDetail(planetId: Int) = "planet_detail/$planetId"

    const val STARSHIPS_LIST = "starships_list"
    const val STARSHIP_DETAIL = "starship_detail/{starshipId}"
    fun starshipDetail(starshipId: Int) = "starship_detail/$starshipId"
}
