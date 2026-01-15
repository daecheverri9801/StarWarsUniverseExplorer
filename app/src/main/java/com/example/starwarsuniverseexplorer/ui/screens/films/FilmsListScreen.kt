package com.example.starwarsuniverseexplorer.ui.screens.films

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.starwarsuniverseexplorer.R
import com.example.starwarsuniverseexplorer.di.AppContainer
import com.example.starwarsuniverseexplorer.ui.components.ErrorView
import com.example.starwarsuniverseexplorer.ui.components.FilmCard
import com.example.starwarsuniverseexplorer.ui.components.LoadingView
import com.example.starwarsuniverseexplorer.ui.components.PullToRefreshBox
import com.example.starwarsuniverseexplorer.ui.state.UiState
import com.example.starwarsuniverseexplorer.viewmodel.FilmsViewModel
import com.example.starwarsuniverseexplorer.viewmodel.FilmsViewModelFactory
import com.example.starwarsuniverseexplorer.utils.extractSwapiId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilmsListScreen(
    onBack: () -> Unit,
    onOpenFilm: (Int) -> Unit
) {
    val vm: FilmsViewModel = viewModel(factory = FilmsViewModelFactory(AppContainer.repository))
    val state by vm.uiState.collectAsState()

    val isRefreshing = state is UiState.Loading

    // Si tu VM se llama distinto (loadFilms), conserva el tuyo.
    LaunchedEffect(Unit) { vm.loadFilms() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.starwars_logo),
                            contentDescription = "Logo de Star Wars",
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Películas")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a la pantalla anterior"
                        )
                    }
                }
            )
        }
    ) { padding ->

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { vm.loadFilms() },
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (val s = state) {
                is UiState.Loading -> LoadingView("Cargando películas...")

                is UiState.Error -> ErrorView(
                    message = s.message,
                    detail = s.cause?.message,
                    onRetry = { vm.loadFilms() }
                )

                is UiState.Success -> {
                    val films = s.data

                    if (films.isEmpty()) {
                        Text("No hay películas para mostrar.", modifier = Modifier.padding(16.dp))
                        return@PullToRefreshBox
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        items(films) { film ->
                            val id = film.url.extractSwapiId()
                            FilmCard(
                                film = film,
                                onClick = { if (id != -1) onOpenFilm(id) }
                            )
                            Divider(modifier = Modifier.padding(vertical = 10.dp))
                        }
                    }
                }
            }
        }
    }
}
