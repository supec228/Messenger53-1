package com.example.messenger53_1_supess.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.messenger53_1_supess.screen.Login.signIn.SignInScreen
import com.example.messenger53_1_supess.screen.Login.signUp.SignUpScreen
import com.example.messenger53_1_supess.screen.chat.Message.MessageScreen
import com.example.messenger53_1_supess.screen.profile.AboutAppScreen
import com.google.firebase.auth.FirebaseAuth

// ДОДЕЛАТЬ!!!
// isError в signupscreen


@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val start = if (currentUser != null) "app" else "login"

    NavHost(navController = navController, startDestination = start) {
        composable(route = "login") {
            SignInScreen(navController)
        }
        composable(route = "signup") {
            SignUpScreen(navController)
        }
        composable(route = "app") {
            AppScreen(navController)
        }
        composable(route = "chat/{channelId}", arguments = listOf(
            navArgument("channelId"){
                type = NavType.StringType
            }
        )) {
            val channelId = it.arguments?.getString("channelId") ?: ""
            MessageScreen(navController,channelId)
        }
        composable(route = "about_app") {
            AboutAppScreen(navController)
        }
    }
}