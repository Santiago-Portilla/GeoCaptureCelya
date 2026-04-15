package com.portosdev.geocapturecelya.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.navArgument
import com.portosdev.geocapturecelya.presentation.screen.camera.CameraScreen
import com.portosdev.geocapturecelya.presentation.screen.detail.EvidenceDetailScreen
import com.portosdev.geocapturecelya.presentation.screen.home.HomeScreen
import com.portosdev.geocapturecelya.presentation.screen.login.LoginScreen
import com.portosdev.geocapturecelya.presentation.screen.metadata.EvidenceMetadataScreen
import com.portosdev.geocapturecelya.presentation.screen.register.RegisterScreen
import com.portosdev.geocapturecelya.presentation.screen.setup.SetupLocationScreen
import com.portosdev.geocapturecelya.presentation.screen.splash.SplashScreen
import com.portosdev.geocapturecelya.presentation.state.SplashDestination
import com.portosdev.geocapturecelya.presentation.viewmodel.CameraViewModel
import com.portosdev.geocapturecelya.presentation.viewmodel.EvidenceDetailViewModel
import com.portosdev.geocapturecelya.presentation.viewmodel.EvidenceMetadataViewModel
import com.portosdev.geocapturecelya.presentation.viewmodel.HomeViewModel
import com.portosdev.geocapturecelya.presentation.viewmodel.LoginViewModel
import com.portosdev.geocapturecelya.presentation.viewmodel.RegisterViewModel
import com.portosdev.geocapturecelya.presentation.viewmodel.SetupLocationViewModel
import com.portosdev.geocapturecelya.presentation.viewmodel.SplashViewModel

/**
 * Host principal de navegación.
 */
@Composable
fun NavGraph(
    appNavState: AppNavState = rememberAppNavState(),
) {
    NavHost(
        navController = appNavState.navController,
        route = Graph.ROOT,
        startDestination = ScreenRoutes.Splash.route,
    ) {
        composable(ScreenRoutes.Splash.route) {
            val viewModel: SplashViewModel = hiltViewModel()
            val state = viewModel.state

            LaunchedEffect(state.destination) {
                when (state.destination) {
                    SplashDestination.AUTH -> {
                        viewModel.consumeNavigation()
                        appNavState.navigateToAuth(clearBackStack = true)
                    }
                    SplashDestination.MAIN -> {
                        viewModel.consumeNavigation()
                        appNavState.navigateToMain(clearBackStack = true)
                    }
                    null -> Unit
                }
            }

            SplashScreen(state = state)
        }

        authNavGraph(appNavState = appNavState)
        mainNavGraph(appNavState = appNavState)
    }
}

private fun NavGraphBuilder.authNavGraph(
    appNavState: AppNavState,
) {
    navigation(
        route = Graph.AUTH,
        startDestination = ScreenRoutes.Login.route,
    ) {
        composable(ScreenRoutes.Login.route) {
            val viewModel: LoginViewModel = hiltViewModel()
            LoginScreen(
                state = viewModel.state,
                onEmailChange = viewModel::onEmailChange,
                onPasswordChange = viewModel::onPasswordChange,
                onLoginClick = viewModel::loginWithEmail,
                onGoogleIdTokenReceived = viewModel::loginWithGoogle,
                onRegisterClick = {
                    appNavState.navigate(ScreenRoutes.Register.route)
                },
                onLoginSuccessHandled = viewModel::onLoginSuccessConsumed,
                onLoginSuccessNavigate = {
                    appNavState.navigate(ScreenRoutes.SetupLocation.route)
                },
                onErrorHandled = viewModel::clearError,
            )
        }

        composable(ScreenRoutes.Register.route) {
            val viewModel: RegisterViewModel = hiltViewModel()
            RegisterScreen(
                state = viewModel.state,
                onFullNameChange = viewModel::onFullNameChange,
                onEmailChange = viewModel::onEmailChange,
                onPasswordChange = viewModel::onPasswordChange,
                onRegisterClick = viewModel::register,
                onLoginClick = appNavState::popBackStack,
                onRegisterSuccessHandled = viewModel::onRegisterSuccessConsumed,
                onRegisterSuccessNavigate = {
                    appNavState.navigate(ScreenRoutes.SetupLocation.route)
                },
                onErrorHandled = viewModel::clearError,
            )
        }

        composable(ScreenRoutes.SetupLocation.route) {
            val viewModel: SetupLocationViewModel = hiltViewModel()
            SetupLocationScreen(
                state = viewModel.state,
                onBackClick = appNavState::popBackStack,
                onPermissionResult = viewModel::onPermissionResult,
                onLoadCurrentLocation = viewModel::loadCurrentLocation,
                onConfirmLocation = {
                    viewModel.saveBaseLocation {
                        appNavState.navigateToMain(clearBackStack = true)
                    }
                },
            )
        }
    }
}

private fun NavGraphBuilder.mainNavGraph(
    appNavState: AppNavState,
) {
    navigation(
        route = Graph.MAIN,
        startDestination = ScreenRoutes.Home.route,
    ) {
        composable(ScreenRoutes.Home.route) {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                state = viewModel.state.value,
                onSearchChange = viewModel::onSearchChange,
                onOpenCameraClick = {
                    appNavState.navigate(ScreenRoutes.Camera.route)
                },
                onEvidenceClick = { evidenceId ->
                    appNavState.navigate(ScreenRoutes.Detail.createRoute(evidenceId))
                },
                onRetrySyncClick = viewModel::retrySync,
                onLogoutClick = viewModel::logout,
                onSyncMessageHandled = viewModel::consumeSyncMessage,
                onLogoutHandled = viewModel::consumeLogoutCompleted,
                onNavigateToLogin = {
                    appNavState.navigateToAuth(clearBackStack = true)
                },
            )
        }

        composable(ScreenRoutes.Camera.route) {
            val viewModel: CameraViewModel = hiltViewModel()
            CameraScreen(
                state = viewModel.state,
                onBackClick = appNavState::popBackStack,
                onLocationPermissionResult = { isGranted ->
                    if (isGranted) viewModel.clearError()
                },
                onCameraPermissionResult = { isGranted ->
                    if (!isGranted) viewModel.clearError()
                },
                onValidateLocation = viewModel::checkCurrentLocation,
                onImageCaptured = { bitmap ->
                    viewModel.saveCapturedPhoto(bitmap) { imagePath, latitude, longitude, distanceMeters ->
                        appNavState.navigate(
                            ScreenRoutes.Metadata.createRoute(
                                imagePath = imagePath,
                                latitude = latitude,
                                longitude = longitude,
                                distanceMeters = distanceMeters,
                            ),
                        )
                    }
                },
            )
        }

        composable(
            route = ScreenRoutes.Metadata.route,
            arguments = listOf(
                navArgument(ScreenRoutes.Metadata.ARG_IMAGE_PATH) { type = NavType.StringType },
                navArgument(ScreenRoutes.Metadata.ARG_LATITUDE) { type = NavType.StringType },
                navArgument(ScreenRoutes.Metadata.ARG_LONGITUDE) { type = NavType.StringType },
                navArgument(ScreenRoutes.Metadata.ARG_DISTANCE) { type = NavType.StringType },
            ),
        ) {
            val viewModel: EvidenceMetadataViewModel = hiltViewModel()
            EvidenceMetadataScreen(
                state = viewModel.state,
                onBackClick = appNavState::popBackStack,
                onTitleChange = viewModel::onTitleChange,
                onDescriptionChange = viewModel::onDescriptionChange,
                onSaveClick = viewModel::saveEvidence,
                onSaveSuccessHandled = viewModel::consumeSaveSuccess,
                onNavigateHome = {
                    appNavState.navigateToMain(clearBackStack = true)
                },
            )
        }

        composable(
            route = ScreenRoutes.Detail.route,
            arguments = listOf(
                navArgument(ScreenRoutes.Detail.ARG_EVIDENCE_ID) { type = NavType.StringType },
            ),
        ) {
            val viewModel: EvidenceDetailViewModel = hiltViewModel()
            EvidenceDetailScreen(
                state = viewModel.state.value,
                onBackClick = appNavState::popBackStack,
            )
        }
    }
}
