package com.portosdev.geocapturecelya.presentation.navigation

import android.net.Uri

/**
 * Rutas atómicas de la aplicación.
 *
 * Se centralizan aquí para evitar strings sueltos y facilitar mantenimiento.
 */
sealed class ScreenRoutes(val route: String) {
    data object Splash : ScreenRoutes("splash")
    data object Login : ScreenRoutes("login")
    data object Register : ScreenRoutes("register")
    data object SetupLocation : ScreenRoutes("setup_location")
    data object Home : ScreenRoutes("home")
    data object Camera : ScreenRoutes("camera")

    data object Metadata : ScreenRoutes(
        "metadata/{imagePath}/{latitude}/{longitude}/{distanceMeters}",
    ) {
        const val ARG_IMAGE_PATH = "imagePath"
        const val ARG_LATITUDE = "latitude"
        const val ARG_LONGITUDE = "longitude"
        const val ARG_DISTANCE = "distanceMeters"

        fun createRoute(
            imagePath: String,
            latitude: Double,
            longitude: Double,
            distanceMeters: Int,
        ): String {
            return "metadata/${Uri.encode(imagePath)}/$latitude/$longitude/$distanceMeters"
        }
    }

    data object Detail : ScreenRoutes("detail/{evidenceId}") {
        const val ARG_EVIDENCE_ID = "evidenceId"

        fun createRoute(evidenceId: String): String = "detail/$evidenceId"
    }
}
