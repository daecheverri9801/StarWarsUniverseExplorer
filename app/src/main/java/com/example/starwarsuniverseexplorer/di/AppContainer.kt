package com.example.starwarsuniverseexplorer.di

import com.example.starwarsuniverseexplorer.data.remote.RetrofitClient
import com.example.starwarsuniverseexplorer.data.repository.StarWarsRepository
import com.example.starwarsuniverseexplorer.data.repository.StarWarsRepositoryImpl

/**
 * Contenedor simple para crear dependencias una sola vez.
 * Esto evita crear Retrofit/Repository repetidamente.
 */
object AppContainer {
    val repository: StarWarsRepository by lazy {
        StarWarsRepositoryImpl(RetrofitClient.swapiService)
    }
}
