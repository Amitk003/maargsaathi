package com.techmania.maargdarshak.users.ui.screen.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.techmania.maargdarshak.R
import com.techmania.maargdarshak.users.navigation.Screen
import com.techmania.maargdarshak.users.ui.screen.home.HomeScreen
import com.techmania.maargdarshak.users.ui.screen.liveTracker.LiveTrackerScreen
import com.techmania.maargdarshak.users.ui.screen.shared.BottomNavBar
import com.techmania.maargdarshak.users.ui.screen.trips.MyTripsScreen

@Composable
fun MainScreen(
    // UPDATED: Accept the top-level NavController
    navController: NavController
) {
    // This is the controller for the BOTTOM BAR tabs only
    val bottomBarNavController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavBar(navController = bottomBarNavController) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = bottomBarNavController,
                startDestination = Screen.Home.route,
            ) {
                // UPDATED: Pass the top-level navController to each screen
                composable(Screen.Home.route) { HomeScreen(navController = navController) }
                composable(Screen.LiveTracker.route) { LiveTrackerScreen(navController = navController) }
                composable(Screen.MyTrips.route) { MyTripsScreen(navController = navController) }
                // composable(Screen.Settings.route) { SettingsScreen(navController = navController) }
            }
            FloatingActionButton(
                onClick = { navController.navigate(Screen.Chatbot.route) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 16.dp, end = 16.dp)
                    .size(60.dp),
                containerColor = Color.Transparent,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.chatbot1),
                    contentDescription = "Chatbot",
                    tint = Color.Unspecified
                )
            }
        }
    }
}