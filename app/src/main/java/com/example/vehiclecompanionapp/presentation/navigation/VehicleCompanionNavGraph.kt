package com.example.vehiclecompanionapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.vehiclecompanionapp.presentation.screens.favorites.FavoritesScreen
import com.example.vehiclecompanionapp.presentation.screens.garage.GarageScreen
import com.example.vehiclecompanionapp.presentation.screens.places.PlacesScreen

@Composable
fun VehicleCompanionNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Garage.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Garage Screen - Main vehicle list
        composable(route = Screen.Garage.route) {
            GarageScreen()
        }

        // Places Screen - Nearby places
        composable(route = Screen.Places.route) {
            PlacesScreen()
        }

        // Favorites Screen - Saved places
        composable(route = Screen.Favorites.route) {
            FavoritesScreen()
        }
    }
}
