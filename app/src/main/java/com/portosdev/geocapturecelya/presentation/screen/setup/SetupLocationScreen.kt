package com.portosdev.geocapturecelya.presentation.screen.setup

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.portosdev.geocapturecelya.presentation.state.SetupLocationUiState
import com.portosdev.geocapturecelya.presentation.ui.theme.AccentGreen

@Composable
fun SetupLocationScreen(
    state: SetupLocationUiState,
    onBackClick: () -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onLoadCurrentLocation: () -> Unit,
    onConfirmLocation: () -> Unit,
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onPermissionResult,
    )

    LaunchedEffect(Unit) {
        val isGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        onPermissionResult(isGranted)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(AccentGreen.copy(alpha = 0.15f))
                .padding(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "100m",
                style = MaterialTheme.typography.headlineSmall,
                color = AccentGreen,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Configurar ubicación base",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (state.hasPermission) {
                "Tu ubicación actual será guardada como base para permitir capturas dentro de un radio de 100 metros."
            } else {
                "Primero necesitamos permiso de ubicación para obtener el punto base del usuario."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = state.currentLocationLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
        )

        state.errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                if (state.hasPermission) {
                    onLoadCurrentLocation()
                } else {
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(
                text = if (state.hasPermission) {
                    if (state.isLoading) "Obteniendo ubicación..." else "Actualizar ubicación actual"
                } else {
                    "Conceder permiso de ubicación"
                },
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onConfirmLocation,
            enabled = state.hasPermission && !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(
                text = if (state.isLoading) "Guardando base..." else "Confirmar ubicación base",
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(text = "Volver")
        }
    }
}
