package com.portosdev.geocapturecelya.presentation.screen.detail

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.portosdev.geocapturecelya.presentation.state.EvidenceDetailUiState
import java.io.File

@Composable
fun EvidenceDetailScreen(
    state: EvidenceDetailUiState,
    onBackClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        OutlinedButton(
            onClick = onBackClick,
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(text = "Volver")
        }

        when {
            state.isLoading -> {
                Text(text = "Cargando detalle...", style = MaterialTheme.typography.bodyLarge)
            }

            state.errorMessage != null -> {
                Text(text = state.errorMessage, color = MaterialTheme.colorScheme.error)
            }

            state.evidence != null -> {
                val bitmap = remember(state.evidence.photoUri) {
                    val file = File(state.evidence.photoUri)
                    if (file.exists()) BitmapFactory.decodeFile(state.evidence.photoUri) else null
                }

                Text(text = state.evidence.title, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = state.evidence.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                )

                if (bitmap != null) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = state.evidence.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }

                InfoCard(
                    title = "Descripción",
                    value = state.evidence.description.ifBlank { "Sin descripción" },
                )

                InfoCard(
                    title = "Ubicación registrada",
                    value = "Lat ${"%.5f".format(state.latitude)} • Lng ${"%.5f".format(state.longitude)}",
                )

                InfoCard(
                    title = "Distancia respecto a la base",
                    value = "${state.distanceToBaseMeters} metros",
                )

                InfoCard(
                    title = "Estado de sincronización",
                    value = if (state.evidence.isSynced) "Sincronizada" else "Pendiente de sincronizar",
                )
            }
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    value: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
