package com.example.starwarsuniverseexplorer.data.model

import com.google.gson.annotations.SerializedName

data class PlanetDto(
    @SerializedName("name") val name: String,
    @SerializedName("rotation_period") val rotationPeriod: String,
    @SerializedName("orbital_period") val orbitalPeriod: String,
    @SerializedName("diameter") val diameter: String,
    @SerializedName("climate") val climate: String,
    @SerializedName("gravity") val gravity: String,
    @SerializedName("terrain") val terrain: String,
    @SerializedName("surface_water") val surfaceWater: String,
    @SerializedName("population") val population: String,
    @SerializedName("url") val url: String
)
