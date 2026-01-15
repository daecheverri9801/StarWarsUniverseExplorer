package com.example.starwarsuniverseexplorer.data.repository

import com.example.starwarsuniverseexplorer.data.model.FilmDto
import com.example.starwarsuniverseexplorer.data.model.PersonDto
import com.example.starwarsuniverseexplorer.data.model.PlanetDto
import com.example.starwarsuniverseexplorer.data.model.StarshipDto
import com.example.starwarsuniverseexplorer.data.model.SwapiListResponse

interface StarWarsRepository {
    suspend fun getPeople(page: Int = 1): Result<SwapiListResponse<PersonDto>>
    suspend fun getPersonById(id: Int): Result<PersonDto>
    suspend fun getPersonByUrl(url: String): Result<PersonDto>

    suspend fun getFilms(): Result<SwapiListResponse<FilmDto>>
    suspend fun getFilmById(id: Int): Result<FilmDto>
    suspend fun getFilmByUrl(url: String): Result<FilmDto>

    suspend fun getPlanets(page: Int = 1): Result<SwapiListResponse<PlanetDto>>
    suspend fun getPlanetById(id: Int): Result<PlanetDto>
    suspend fun getPlanetByUrl(url: String): Result<PlanetDto>

    suspend fun getStarships(page: Int = 1): Result<SwapiListResponse<StarshipDto>>
    suspend fun getStarshipById(id: Int): Result<StarshipDto>
}
