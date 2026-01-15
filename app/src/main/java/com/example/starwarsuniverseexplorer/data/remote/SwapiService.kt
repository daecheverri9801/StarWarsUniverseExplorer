package com.example.starwarsuniverseexplorer.data.remote

import com.example.starwarsuniverseexplorer.data.model.FilmDto
import com.example.starwarsuniverseexplorer.data.model.PersonDto
import com.example.starwarsuniverseexplorer.data.model.PlanetDto
import com.example.starwarsuniverseexplorer.data.model.StarshipDto
import com.example.starwarsuniverseexplorer.data.model.SwapiListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface SwapiService {

    // --- PEOPLE ---
    @GET("people/")
    suspend fun getPeople(@Query("page") page: Int = 1): SwapiListResponse<PersonDto>

    @GET("people/{id}/")
    suspend fun getPersonById(@Path("id") id: Int): PersonDto

    @GET
    suspend fun getPersonByUrl(@Url url: String): PersonDto

    // --- FILMS ---
    @GET("films/")
    suspend fun getFilms(): SwapiListResponse<FilmDto>

    @GET("films/{id}/")
    suspend fun getFilmById(@Path("id") id: Int): FilmDto

    @GET
    suspend fun getFilmByUrl(@Url url: String): FilmDto

    // --- PLANETS ---
    @GET("planets/")
    suspend fun getPlanets(@Query("page") page: Int = 1): SwapiListResponse<PlanetDto>

    @GET("planets/{id}/")
    suspend fun getPlanetById(@Path("id") id: Int): PlanetDto

    @GET
    suspend fun getPlanetByUrl(@Url url: String): PlanetDto

    // --- STARSHIPS ---
    @GET("starships/")
    suspend fun getStarships(@Query("page") page: Int = 1): SwapiListResponse<StarshipDto>

    @GET("starships/{id}/")
    suspend fun getStarshipById(@Path("id") id: Int): StarshipDto
}
