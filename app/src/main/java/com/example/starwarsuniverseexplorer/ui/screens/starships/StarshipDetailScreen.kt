package com.example.starwarsuniverseexplorer.ui.screens.starships

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import com.example.starwarsuniverseexplorer.ui.state.UiState
import com.example.starwarsuniverseexplorer.viewmodel.StarshipDetailViewModel
import com.example.starwarsuniverseexplorer.viewmodel.StarshipDetailViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StarshipDetailScreen(
    starshipId: Int,
    onBack: () -> Unit
) {
    val vm: StarshipDetailViewModel = viewModel(
        factory = StarshipDetailViewModelFactory(AppContainer.repository)
    )
    val state by vm.uiState.collectAsState()

    LaunchedEffect(starshipId) {
        if (starshipId != -1) vm.loadStarship(starshipId)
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
                        androidx.compose.material3.Text("Naves")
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
        when (val s = state) {
            is UiState.Loading -> LoadingView("Cargando detalle...")
            is UiState.Error -> ErrorView(
                message = s.message,
                detail = s.cause?.message,
                onRetry = { if (starshipId != -1) vm.loadStarship(starshipId) }
            )
            is UiState.Success -> {
                val ship = s.data

                LazyColumn(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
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
                                        imageVector = Icons.Filled.RocketLaunch,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.size(10.dp))
                                    Text(
                                        text = ship.name.uppercase(),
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
                                        icon = Icons.Filled.Style,
                                        label = "MODELO",
                                        value = ship.model.ifBlank { "unknown" }.uppercase(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    InfoPill(
                                        icon = Icons.Filled.Build,
                                        label = "CLASE",
                                        value = ship.starshipClass.ifBlank { "unknown" }.uppercase(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // IDENTIDAD
                    item {
                        SectionCardShip(title = "Identidad", icon = Icons.Filled.Badge) {
                            DetailRowShip(label = "Fabricante", value = ship.manufacturer, icon = Icons.Filled.Build)
                            DetailRowShip(label = "Costo", value = ship.costInCredits, icon = Icons.Filled.AttachMoney)
                        }
                    }

                    // CAPACIDAD
                    item {
                        SectionCardShip(title = "Capacidad", icon = Icons.Filled.Group) {
                            DetailRowShip(label = "Tripulación", value = ship.crew, icon = Icons.Filled.Group)
                            DetailRowShip(label = "Pasajeros", value = ship.passengers, icon = Icons.Filled.Group)
                            DetailRowShip(label = "Carga", value = ship.cargoCapacity, icon = Icons.Filled.Inventory2)
                            DetailRowShip(label = "Consumibles", value = ship.consumables, icon = Icons.Filled.LocalShipping)
                        }
                    }

                    // RENDIMIENTO
                    item {
                        SectionCardShip(title = "Rendimiento", icon = Icons.Filled.TrendingUp) {
                            DetailRowShip(label = "Velocidad", value = ship.maxAtmospheringSpeed, icon = Icons.Filled.Speed)
                            DetailRowShip(label = "Hiperimpulsor", value = ship.hyperdriveRating, icon = Icons.Filled.TrendingUp)
                            DetailRowShip(label = "MGLT", value = ship.mglt, icon = Icons.Filled.TrendingUp)
                            DetailRowShip(label = "Longitud", value = ship.length, icon = Icons.Filled.LocalShipping)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCardShip(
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
private fun DetailRowShip(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(10.dp))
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
