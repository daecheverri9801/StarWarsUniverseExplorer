package com.example.starwarsuniverseexplorer.ui.screens.films

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.starwarsuniverseexplorer.di.AppContainer
import com.example.starwarsuniverseexplorer.ui.components.ErrorView
import com.example.starwarsuniverseexplorer.ui.components.InfoPill
import com.example.starwarsuniverseexplorer.ui.components.LoadingView
import com.example.starwarsuniverseexplorer.ui.components.SimpleTopBar
import com.example.starwarsuniverseexplorer.ui.state.UiState
import com.example.starwarsuniverseexplorer.viewmodel.FilmDetailViewModel
import com.example.starwarsuniverseexplorer.viewmodel.FilmDetailViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilmDetailScreen(
    filmId: Int,
    onBack: () -> Unit
) {
    val vm: FilmDetailViewModel = viewModel(factory = FilmDetailViewModelFactory(AppContainer.repository))
    val state by vm.uiState.collectAsState()
    val chars by vm.charactersState.collectAsState()

    LaunchedEffect(filmId) {
        if (filmId != -1) vm.loadFilm(filmId)
    }

    Scaffold(
        topBar = {
            SimpleTopBar(
                title = "Detalle película",
                showBack = true,
                onBack = onBack
            )
        }
    ) { padding ->
        when (val s = state) {
            is UiState.Loading -> LoadingView("Cargando detalle...")

            is UiState.Error -> ErrorView(
                message = s.message,
                detail = s.cause?.message,
                onRetry = { if (filmId != -1) vm.loadFilm(filmId) }
            )

            is UiState.Success -> {
                val f = s.data

                LazyColumn(
                    modifier = Modifier.padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // HERO
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalMovies,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.size(10.dp))
                                    Text(
                                        text = f.title.uppercase(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.semantics { heading() }
                                    )
                                }

                                Spacer(modifier = Modifier.size(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    InfoPill(
                                        icon = Icons.Filled.Badge,
                                        label = "EPISODIO",
                                        value = f.episodeId.toString(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    InfoPill(
                                        icon = Icons.Filled.CalendarMonth,
                                        label = "ESTRENO",
                                        value = f.releaseDate,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // FICHA
                    item {
                        SectionCardFilm(title = "Ficha", icon = Icons.Filled.TheaterComedy) {
                            DetailRowFilm(label = "Director", value = f.director)
                            DetailRowFilm(label = "Productor", value = f.producer)
                        }
                    }

                    // OPENING CRAWL
                    item {
                        SectionCardFilm(title = "Opening crawl", icon = Icons.Filled.RecordVoiceOver) {
                            Text(
                                text = f.openingCrawl,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }

                    // PERSONAJES
                    item {
                        SectionCardFilm(title = "Personajes", icon = Icons.Filled.PersonSearch) {
                            when {
                                chars.loadedNames.isEmpty() && chars.isLoading -> {
                                    LoadingView("Cargando personajes...")
                                }

                                chars.loadedNames.isEmpty() -> {
                                    Text(
                                        text = "No hay personajes para mostrar.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                else -> {
                                    chars.loadedNames.forEach { name ->
                                        Row(
                                            modifier = Modifier.padding(top = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.size(10.dp))
                                            Text("• $name", style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }

                            // Footer paginación personajes
                            when {
                                chars.error != null -> {
                                    Text(
                                        text = "Error: ${chars.error}",
                                        modifier = Modifier.padding(top = 12.dp)
                                    )
                                    Button(
                                        modifier = Modifier.padding(top = 8.dp),
                                        onClick = { vm.retryLoadCharacters() }
                                    ) { Text("Reintentar personajes") }
                                }

                                chars.isLoading -> {
                                    Text("Cargando más...", modifier = Modifier.padding(top = 12.dp))
                                }

                                chars.canLoadMore -> {
                                    Button(
                                        modifier = Modifier.padding(top = 12.dp),
                                        onClick = { vm.loadMoreCharacters() }
                                    ) { Text("Cargar más personajes") }
                                }

                                else -> {
                                    Text("Fin de personajes.", modifier = Modifier.padding(top = 12.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCardFilm(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.size(10.dp))
            content()
        }
    }
}

@Composable
private fun DetailRowFilm(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value.ifBlank { "unknown" },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.55f)
        )
    }
}
