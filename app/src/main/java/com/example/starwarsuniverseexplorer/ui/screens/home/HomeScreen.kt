package com.example.starwarsuniverseexplorer.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.starwarsuniverseexplorer.R

@Composable
fun HomeScreen(
    onOpenPeople: () -> Unit,
    onOpenFilms: () -> Unit,
    onOpenPlanets: () -> Unit,
    onOpenStarships: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Star Wars Universe Explorer",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Logo centrado (res/drawable/starwars_logo.png)
        Image(
            painter = painterResource(id = R.drawable.starwars_logo),
            contentDescription = "Logo de Star Wars",
            modifier = Modifier.sizeIn(maxWidth = 260.dp, maxHeight = 120.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Selecciona una sección",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Cards grandes. Mismo ancho, buena lectura.
        HomeCategoryCard(
            title = "Personajes",
            subtitle = "Explora los héroes y villanos",
            icon = Icons.Filled.Person,
            onClick = onOpenPeople
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeCategoryCard(
            title = "Películas",
            subtitle = "Episodios, directores y más",
            icon = Icons.Filled.Movie,
            onClick = onOpenFilms
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeCategoryCard(
            title = "Planetas",
            subtitle = "Mundos, climas y población",
            icon = Icons.Filled.Public,
            onClick = onOpenPlanets
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeCategoryCard(
            title = "Naves",
            subtitle = "Modelos, clase y especificaciones",
            icon = Icons.Filled.RocketLaunch,
            onClick = onOpenStarships
        )
    }
}

@Composable
private fun HomeCategoryCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Abrir sección $title" }
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.size(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
