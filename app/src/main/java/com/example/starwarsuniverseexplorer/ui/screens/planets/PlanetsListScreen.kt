package com.example.starwarsuniverseexplorer.ui.screens.planets

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.starwarsuniverseexplorer.di.AppContainer
import com.example.starwarsuniverseexplorer.ui.components.ErrorView
import com.example.starwarsuniverseexplorer.ui.components.LoadingView
import com.example.starwarsuniverseexplorer.ui.components.PlanetCard
import com.example.starwarsuniverseexplorer.ui.components.PullToRefreshBox
import com.example.starwarsuniverseexplorer.ui.state.UiState
import com.example.starwarsuniverseexplorer.viewmodel.PlanetsViewModel
import com.example.starwarsuniverseexplorer.viewmodel.PlanetsViewModelFactory
import com.example.starwarsuniverseexplorer.utils.extractSwapiId
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanetsListScreen(
    onBack: () -> Unit,
    onOpenPlanet: (Int) -> Unit
) {
    val vm: PlanetsViewModel = viewModel(factory = PlanetsViewModelFactory(AppContainer.repository))
    val state by vm.uiState.collectAsState()
    val paging by vm.pagingState.collectAsState()

    var query by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Refresh visual (mientras está cargando la primera página)
    val isRefreshing = state is UiState.Loading

    LaunchedEffect(Unit) { vm.loadFirstPage() }

    // Auto-load next page
    LaunchedEffect(listState) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val total = layout.totalItemsCount
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: 0
            Pair(total, lastVisible)
        }
            .map { (total, lastVisible) -> total > 0 && lastVisible >= total - 3 }
            .distinctUntilChanged()
            .collectLatest { shouldLoad ->
                if (shouldLoad) vm.loadNextPage()
            }
    }

    Scaffold(
        topBar = {
            androidx.compose.material3.CenterAlignedTopAppBar(
                title = {
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(
                                id = com.example.starwarsuniverseexplorer.R.drawable.starwars_logo
                            ),
                            contentDescription = "Logo de Star Wars",
                            modifier = androidx.compose.ui.Modifier.size(26.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.width(10.dp))
                        androidx.compose.material3.Text("Planetas")
                    }
                },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a la pantalla anterior"
                        )
                    }
                }
            )
        }

    ) { padding ->

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                query = ""
                vm.loadFirstPage()
            },
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it; vm.search(it) },
                    modifier = Modifier.padding(16.dp),
                    label = { Text("Buscar planeta") },
                    singleLine = true
                )

                when (val s = state) {
                    is UiState.Loading -> {
                        LoadingView("Cargando planetas...")
                    }

                    is UiState.Error -> {
                        ErrorView(
                            message = s.message,
                            detail = s.cause?.message,
                            onRetry = { vm.loadFirstPage() }
                        )
                    }

                    is UiState.Success -> {
                        val planets = s.data

                        if (planets.isEmpty()) {
                            Text(
                                text = if (query.isBlank()) "No hay planetas para mostrar."
                                else "Sin resultados para \"$query\".",
                                modifier = Modifier.padding(16.dp)
                            )
                            return@PullToRefreshBox
                        }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            items(planets) { planet ->
                                val id = planet.url.extractSwapiId()
                                PlanetCard(
                                    planet = planet,
                                    onClick = { if (id != -1) onOpenPlanet(id) }
                                )
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                            }

                            item {
                                when {
                                    paging.isLoadingMore -> LoadingView("Cargando más...")
                                    paging.loadMoreError != null -> {
                                        Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                            Text(paging.loadMoreError ?: "Error")
                                            Button(
                                                modifier = Modifier.padding(top = 8.dp),
                                                onClick = { vm.retryLoadMore() }
                                            ) { Text("Reintentar") }
                                        }
                                    }
                                    !paging.canLoadMore -> Text(
                                        text = "No hay más planetas.",
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
