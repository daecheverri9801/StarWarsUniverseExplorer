package com.example.starwarsuniverseexplorer.data.model

import com.google.gson.annotations.SerializedName

/**
 * Respuesta genérica de SWAPI para listas paginadas.
 * Ejemplo: /people, /films, /planets
 */
data class SwapiListResponse<T>(
    @SerializedName("count") val count: Int,
    @SerializedName("next") val next: String?,
    @SerializedName("previous") val previous: String?,
    @SerializedName("results") val results: List<T>
)
