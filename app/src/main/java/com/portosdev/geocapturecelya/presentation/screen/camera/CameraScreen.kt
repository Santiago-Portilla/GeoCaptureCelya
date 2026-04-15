package com.portosdev.geocapturecelya.presentation.screen.camera

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.portosdev.geocapturecelya.presentation.state.CameraUiState
import com.portosdev.geocapturecelya.presentation.ui.theme.DarkBackground
import com.portosdev.geocapturecelya.presentation.ui.theme.DarkSurface

@Composable
fun CameraScreen(
    state: CameraUiState,
    onBackClick: () -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onCameraPermissionResult: (Boolean) -> Unit,
    onValidateLocation: (Boolean) -> Unit,
    onImageCaptured: (Bitmap) -> Unit,
) {
    val context = LocalContext.current

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onLocationPermissionResult,
    )

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onCameraPermissionResult,
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) {
            onImageCaptured(bitmap)
        }
    }

    val hasLocationPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED

    val hasCameraPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED

    LaunchedEffect(Unit) {
        onLocationPermissionResult(hasLocationPermission)
        if (hasLocationPermission) {
            onValidateLocation(true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(DarkSurface, DarkBackground),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Button(
                onClick = onBackClick,
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(text = "Volver")
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = when {
                        state.isCheckingLocation -> "Validando ubicación..."
                        state.isInsideAllowedRadius -> "Estás dentro del radio permitido"
                        else -> "Estás fuera del radio permitido"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = state.distanceToBaseMeters?.let {
                        "Distancia actual: ${it}m de ${state.allowedRadiusMeters}m permitidos"
                    } ?: "Distancia pendiente de validar",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "Base: ${state.baseLocationLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Actual: ${state.currentLocationLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                state.errorMessage?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Column {
                Button(
                    onClick = {
                        if (hasLocationPermission) {
                            onValidateLocation(true)
                        } else {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(text = if (state.isCheckingLocation) "Validando..." else "Revalidar ubicación")
                }

                Button(
                    onClick = {
                        if (!state.isInsideAllowedRadius) return@Button

                        if (hasCameraPermission) {
                            cameraLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    enabled = state.isInsideAllowedRadius && !state.isSavingPhoto,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = if (state.isSavingPhoto) {
                            "Guardando captura..."
                        } else {
                            "Capturar evidencia"
                        },
                    )
                }
            }
        }
    }
}
