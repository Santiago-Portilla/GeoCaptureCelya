package com.portosdev.geocapturecelya.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada global de Hilt.
 *
 * Se encarga de inicializar el grafo de dependencias de la aplicación.
 */
@HiltAndroidApp
class GeoCaptureApplication: Application() {
}