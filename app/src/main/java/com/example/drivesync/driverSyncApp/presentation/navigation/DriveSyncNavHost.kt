package com.example.drivesync.driverSyncApp.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.drivesync.driverSyncApp.presentation.authentication.AuthState
import com.example.drivesync.driverSyncApp.presentation.authentication.AuthViewModel
import com.example.drivesync.driverSyncApp.presentation.authentication.LoginPage
import com.example.drivesync.driverSyncApp.presentation.authentication.SignupPage
import com.example.drivesync.driverSyncApp.presentation.dashboard.VehicleDashboardScreen
import com.example.drivesync.driverSyncApp.presentation.details.VehicleDetailsScreen
import com.example.drivesync.driverSyncApp.presentation.profile.ProfileScreen

/** Route definitions for the app's screens. */
object DriveSyncDestinations {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val DASHBOARD = "dashboard"
    const val PROFILE = "profile"
    const val VEHICLE_ID_ARG = "vehicleId"
    const val VEHICLE_DETAILS = "vehicle/{$VEHICLE_ID_ARG}"

    fun vehicleDetails(vehicleId: String) = "vehicle/${Uri.encode(vehicleId)}"
}

/**
 * App navigation graph: Login / Signup -> Dashboard -> Vehicle details / Profile.
 *
 * Signed-in users start on the dashboard; everyone else starts on login.
 */
@Composable
fun DriveSyncNavHost(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()

    // Chosen once. After that, navigation moves between the auth screens and the app,
    // so the graph isn't rebuilt (and the back stack lost) when auth state changes.
    val startDestination = remember {
        if (authState is AuthState.Authenticated) DriveSyncDestinations.DASHBOARD
        else DriveSyncDestinations.LOGIN
    }

    // Replaces the whole back stack with the dashboard, so Back from the dashboard
    // exits the app instead of returning to login/signup.
    val enterApp: () -> Unit = {
        navController.navigate(DriveSyncDestinations.DASHBOARD) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(DriveSyncDestinations.LOGIN) {
            LoginPage(
                navigateToSignup = {
                    navController.navigate(DriveSyncDestinations.SIGNUP) { launchSingleTop = true }
                },
                onLoginSuccess = enterApp,
            )
        }

        composable(DriveSyncDestinations.SIGNUP) {
            SignupPage(
                navigateToLogin = {
                    // Go back to the existing login screen rather than stacking another one.
                    navController.navigate(DriveSyncDestinations.LOGIN) {
                        popUpTo(DriveSyncDestinations.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onSignupSuccess = enterApp,
            )
        }

        composable(DriveSyncDestinations.DASHBOARD) {
            VehicleDashboardScreen(
                onVehicleClick = { vehicleId ->
                    navController.navigate(DriveSyncDestinations.vehicleDetails(vehicleId)) {
                        // A quick double tap shouldn't stack two details screens.
                        launchSingleTop = true
                    }
                },
                onProfileClick = {
                    navController.navigate(DriveSyncDestinations.PROFILE) { launchSingleTop = true }
                },
            )
        }

        composable(
            route = DriveSyncDestinations.VEHICLE_DETAILS,
            arguments = listOf(
                navArgument(DriveSyncDestinations.VEHICLE_ID_ARG) { type = NavType.StringType }
            ),
        ) {
            VehicleDetailsScreen(onBack = { navController.navigateUp() })
        }

        composable(DriveSyncDestinations.PROFILE) {
            ProfileScreen(
                navigateBack = { navController.navigateUp() },
                onLogout = {
                    // Clear everything so Back can't return to signed-in screens.
                    navController.navigate(DriveSyncDestinations.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}
