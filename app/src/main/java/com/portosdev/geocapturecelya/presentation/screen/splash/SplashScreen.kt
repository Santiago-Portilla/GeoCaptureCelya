package com.portosdev.geocapturecelya.presentation.screen.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.portosdev.geocapturecelya.presentation.state.SplashUiState
import com.portosdev.geocapturecelya.presentation.ui.theme.AccentGreen
import com.portosdev.geocapturecelya.presentation.ui.theme.DarkBackground
import com.portosdev.geocapturecelya.presentation.ui.theme.DarkSurface

@Composable
fun SplashScreen(
    state: SplashUiState,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(DarkBackground, DarkSurface),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "GeoCapture",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Evidencias en su lugar",
                style = MaterialTheme.typography.titleMedium,
                color = AccentGreen,
            )
            Spacer(modifier = Modifier.height(24.dp))
            if (state.isLoading) {
                CircularProgressIndicator(color = AccentGreen)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Validando sesión...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                )
            }
        }
    }
}
