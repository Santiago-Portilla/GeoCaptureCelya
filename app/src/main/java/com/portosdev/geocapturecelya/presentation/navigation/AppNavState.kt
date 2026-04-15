package com.portosdev.geocapturecelya.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

/**
 * Wrapper del [NavHostController] para encapsular reglas de navegación comunes.
 */
@Stable
class AppNavState(
    val navController: NavHostController,
) {
    @Composable
    fun currentRoute(): String? {
        val backStackEntry = navController.currentBackStackEntryAsState().value
        return backStackEntry?.destination?.route
    }

    @Composable
    fun shouldShowBackButton(): Boolean {
        val backStackEntry = navController.currentBackStackEntryAsState().value
        return backStackEntry?.destination?.hierarchy?.any { destination ->
            destination.route in setOf(
                ScreenRoutes.Register.route,
                ScreenRoutes.SetupLocation.route,
                ScreenRoutes.Camera.route,
                ScreenRoutes.Metadata.route,
            )
        } == true
    }

    fun navigateToAuth(clearBackStack: Boolean = false) {
        navController.navigate(Graph.AUTH) {
            launchSingleTop = true
            if (clearBackStack) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = true
                }
            }
        }
    }

    fun navigateToMain(clearBackStack: Boolean = false) {
        navController.navigate(Graph.MAIN) {
            launchSingleTop = true
            if (clearBackStack) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = true
                }
            }
        }
    }

    fun navigate(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun popBackStack() {
        navController.popBackStack()
    }
}

@Composable
fun rememberAppNavState(
    navController: NavHostController = rememberNavController(),
): AppNavState = remember(navController) {
    AppNavState(navController = navController)
}
