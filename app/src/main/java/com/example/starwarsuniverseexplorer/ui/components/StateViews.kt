package com.example.starwarsuniverseexplorer.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LoadingView(message: String = "Cargando...") {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(message)
    }
}

@Composable
fun ErrorView(
    message: String,
    detail: String? = null,
    onRetry: (() -> Unit)? = null
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Error: $message")
        if (!detail.isNullOrBlank()) {
            Text("Detalle: $detail", modifier = Modifier.padding(top = 8.dp))
        }
        if (onRetry != null) {
            Button(
                modifier = Modifier.padding(top = 12.dp),
                onClick = onRetry
            ) {
                Text("Reintentar")
            }
        }
    }
}
