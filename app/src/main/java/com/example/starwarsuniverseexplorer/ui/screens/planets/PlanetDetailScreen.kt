package com.example.starwarsuniverseexplorer.ui.screens.planets

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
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
import com.example.starwarsuniverseexplorer.viewmodel.PlanetDetailViewModel
import com.example.starwarsuniverseexplorer.viewmodel.PlanetDetailViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanetDetailScreen(
    planetId: Int,
    onBack: () -> Unit
) {
    val vm: PlanetDetailViewModel = viewModel(
        factory = PlanetDetailViewModelFactory(AppContainer.repository)
    )
    val state by vm.uiState.collectAsState()

    LaunchedEffect(planetId) {
        if (planetId != -1) vm.loadPlanet(planetId)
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
        when (val s = state) {
            is UiState.Loading -> LoadingView("Cargando detalle...")
            is UiState.Error -> ErrorView(
                message = s.message,
                detail = s.cause?.message,
                onRetry = { if (planetId != -1) vm.loadPlanet(planetId) }
            )
            is UiState.Success -> {
                val p = s.data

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
                                        imageVector = Icons.Filled.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.size(10.dp))
                                    Text(
                                        text = p.name.uppercase(),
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
                                        icon = Icons.Filled.WbSunny,
                                        label = "CLIMA",
                                        value = p.climate.ifBlank { "unknown" }.uppercase(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    InfoPill(
                                        icon = Icons.Filled.Terrain,
                                        label = "TERRENO",
                                        value = p.terrain.ifBlank { "unknown" }.uppercase(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // DATOS
                    item {
                        SectionCard(
                            title = "Datos",
                            icon = Icons.Filled.Public
                        ) {
                            DetailRow(label = "Gravedad", value = p.gravity)
                            DetailRow(label = "Diámetro", value = p.diameter)
                        }
                    }

                    // POBLACIÓN Y AGUA
                    item {
                        SectionCard(
                            title = "Habitabilidad",
                            icon = Icons.Filled.Groups
                        ) {
                            DetailRow(label = "Población", value = p.population)
                            DetailRow(label = "Agua superficial", value = p.surfaceWater, iconOverride = Icons.Filled.WaterDrop)
                        }
                    }

                    // TIEMPOS
                    item {
                        SectionCard(
                            title = "Ciclos",
                            icon = Icons.Filled.Schedule
                        ) {
                            DetailRow(label = "Rotación", value = p.rotationPeriod, iconOverride = Icons.Filled.RotateRight)
                            DetailRow(label = "Órbita", value = p.orbitalPeriod, iconOverride = Icons.Filled.Schedule)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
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
private fun DetailRow(
    label: String,
    value: String,
    iconOverride: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val icon = iconOverride ?: Icons.Filled.Public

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
