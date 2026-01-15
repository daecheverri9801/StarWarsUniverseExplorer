package com.example.starwarsuniverseexplorer.data.repository

import com.example.starwarsuniverseexplorer.data.model.FilmDto
import com.example.starwarsuniverseexplorer.data.model.PersonDto
import com.example.starwarsuniverseexplorer.data.model.PlanetDto
import com.example.starwarsuniverseexplorer.data.model.StarshipDto
import com.example.starwarsuniverseexplorer.data.model.SwapiListResponse
import com.example.starwarsuniverseexplorer.data.remote.SwapiService

class StarWarsRepositoryImpl(
    private val api: SwapiService
) : StarWarsRepository {

    private val filmCache = mutableMapOf<String, FilmDto>()
    private val planetCache = mutableMapOf<String, PlanetDto>()
    private val personCache = mutableMapOf<String, PersonDto>()

    override suspend fun getPeople(page: Int): Result<SwapiListResponse<PersonDto>> =
        try { Result.success(api.getPeople(page)) } catch (e: Exception) { Result.failure(e) }

    override suspend fun getPersonById(id: Int): Result<PersonDto> =
        try { Result.success(api.getPersonById(id)) } catch (e: Exception) { Result.failure(e) }

    override suspend fun getPersonByUrl(url: String): Result<PersonDto> =
        try {
            personCache[url]?.let { return Result.success(it) }
            val p = api.getPersonByUrl(url)
            personCache[url] = p
            Result.success(p)
        } catch (e: Exception) { Result.failure(e) }

    override suspend fun getFilms(): Result<SwapiListResponse<FilmDto>> =
        try { Result.success(api.getFilms()) } catch (e: Exception) { Result.failure(e) }

    override suspend fun getFilmById(id: Int): Result<FilmDto> =
        try { Result.success(api.getFilmById(id)) } catch (e: Exception) { Result.failure(e) }

    override suspend fun getFilmByUrl(url: String): Result<FilmDto> =
        try {
            filmCache[url]?.let { return Result.success(it) }
            val f = api.getFilmByUrl(url)
            filmCache[url] = f
            Result.success(f)
        } catch (e: Exception) { Result.failure(e) }

    override suspend fun getPlanets(page: Int): Result<SwapiListResponse<PlanetDto>> =
        try { Result.success(api.getPlanets(page)) } catch (e: Exception) { Result.failure(e) }

    override suspend fun getPlanetById(id: Int): Result<PlanetDto> =
        try { Result.success(api.getPlanetById(id)) } catch (e: Exception) { Result.failure(e) }

    override suspend fun getPlanetByUrl(url: String): Result<PlanetDto> =
        try {
            planetCache[url]?.let { return Result.success(it) }
            val p = api.getPlanetByUrl(url)
            planetCache[url] = p
            Result.success(p)
        } catch (e: Exception) { Result.failure(e) }

    override suspend fun getStarships(page: Int): Result<SwapiListResponse<StarshipDto>> =
        try { Result.success(api.getStarships(page)) } catch (e: Exception) { Result.failure(e) }

    override suspend fun getStarshipById(id: Int): Result<StarshipDto> =
        try { Result.success(api.getStarshipById(id)) } catch (e: Exception) { Result.failure(e) }
}
