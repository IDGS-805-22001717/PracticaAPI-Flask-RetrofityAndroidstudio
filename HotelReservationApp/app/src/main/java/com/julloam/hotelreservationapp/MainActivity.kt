package com.julloam.hotelreservationapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.julloam.hotelreservationapp.ui.screens.AddReservationScreen
import com.julloam.hotelreservationapp.ui.screens.EditReservationScreen
import com.julloam.hotelreservationapp.ui.screens.HomeScreen
import com.julloam.hotelreservationapp.ui.theme.HotelReservationAppTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HotelReservationAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Navigation()
                }
            }
        }
    }
}

@Composable
fun Navigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(navController = navController)
        }

        composable("add_reservation") {
            AddReservationScreen(navController = navController)
        }

        composable(
            route = "edit_reservation/{reservationId}",
            arguments = listOf(
                navArgument("reservationId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val reservationId = backStackEntry.arguments?.getInt("reservationId")
            EditReservationScreen(
                navController = navController,
                reservationId = reservationId
            )
        }
    }
}