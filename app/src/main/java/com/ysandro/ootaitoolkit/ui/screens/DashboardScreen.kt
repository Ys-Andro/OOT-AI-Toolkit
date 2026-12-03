package com.ysandro.ootaitoolkit.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen(
    textureCount: Int,
    onOpenTextures: () -> Unit,
    onOpenPerformance: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "OOT AI TOOLKIT",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = "Tu laboratorio visual de Ocarina of Time 3D",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Prepara recursos, revisa imagenes y construye una biblioteca visual para Citra MMJ.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Biblioteca local", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = textureCount.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "imagenes importadas en este dispositivo",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onOpenTextures) {
                    Text("Abrir Texture Lab")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Motor de mejora IA", style = MaterialTheme.typography.titleMedium)
                Text(
                    "La arquitectura ya reserva el modulo de superresolucion. La version 0.1 todavia no incluye un modelo; las imagenes originales permanecen intactas.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Citra MMJ", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Integracion inicial mediante archivos. La aplicacion no cambia ajustes del emulador automaticamente.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(onClick = onOpenPerformance) {
                    Text("Ver perfiles graficos")
                }
            }
        }
    }
}
