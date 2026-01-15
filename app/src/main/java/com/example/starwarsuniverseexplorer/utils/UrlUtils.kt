package com.example.starwarsuniverseexplorer.utils

/**
 * Extrae el ID numérico desde una URL de SWAPI.
 * Ejemplo: "https://swapi.dev/api/people/1/" -> 1
 */
fun String.extractSwapiId(): Int {
    val trimmed = this.trim().trimEnd('/')
    val lastSegment = trimmed.substringAfterLast('/')
    return lastSegment.toIntOrNull() ?: -1
}
