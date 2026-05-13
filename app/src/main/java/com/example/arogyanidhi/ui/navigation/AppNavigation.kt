package com.example.arogyanidhi.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.arogyanidhi.ui.screens.auth.LoginScreen
import com.example.arogyanidhi.ui.screens.quiz.QuizScreen
import com.example.arogyanidhi.ui.screens.hospitals.MapScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("quiz") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("quiz") {
            QuizScreen(
                onNavigateToHospitals = {
                    navController.navigate("hospitals")
                }
            )
        }
        composable("hospitals") {
            MapScreen()
        }
    }
}
