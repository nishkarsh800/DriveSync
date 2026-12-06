package com.example.drivesync.driverSyncApp.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.drivesync.driverSyncApp.presentation.dashboard.VehicleDashboardScreen
import com.example.drivesync.driverSyncApp.presentation.details.VehicleDetailsScreen

/** Route definitions for the app's screens. */
object DriveSyncDestinations {
    const val DASHBOARD = "dashboard"
    const val VEHICLE_ID_ARG = "vehicleId"
    const val VEHICLE_DETAILS = "vehicle/{$VEHICLE_ID_ARG}"

    fun vehicleDetails(vehicleId: String) = "vehicle/${Uri.encode(vehicleId)}"
}

/** App navigation graph: Dashboard -> Vehicle details. */
@Composable
fun DriveSyncNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = DriveSyncDestinations.DASHBOARD,
    ) {
        composable(DriveSyncDestinations.DASHBOARD) {
            VehicleDashboardScreen(
                onVehicleClick = { vehicleId ->
                    navController.navigate(DriveSyncDestinations.vehicleDetails(vehicleId)) {
                        // A quick double tap shouldn't stack two details screens.
                        launchSingleTop = true
                    }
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
    }
}
