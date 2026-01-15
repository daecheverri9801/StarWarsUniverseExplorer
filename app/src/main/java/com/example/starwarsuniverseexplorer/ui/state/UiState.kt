package com.example.starwarsuniverseexplorer.ui.state

/**
 * Estado de UI genérico para cualquier pantalla:
 * - Loading: cargando datos
 * - Success: datos listos
 * - Error: ocurrió un problema
 */
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(
        val message: String,
        val cause: Throwable? = null
    ) : UiState<Nothing>()
}
