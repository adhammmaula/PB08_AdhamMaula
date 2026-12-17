package com.example.tugasku_adhammaula_0102524001.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tugasku_adhammaula_0102524001.ui.auth.AuthScreen
import com.example.tugasku_adhammaula_0102524001.ui.auth.AuthState
import com.example.tugasku_adhammaula_0102524001.ui.auth.AuthViewModel
import com.example.tugasku_adhammaula_0102524001.ui.screens.DaftarTugasScreen
import com.example.tugasku_adhammaula_0102524001.ui.screens.DetailTugasScreen
import com.example.tugasku_adhammaula_0102524001.ui.screens.FormTugasScreen
import com.example.tugasku_adhammaula_0102524001.ui.screens.PostDetailScreen
import com.example.tugasku_adhammaula_0102524001.ui.screens.PostListScreen
import com.example.tugasku_adhammaula_0102524001.ui.screens.ProfileScreen
import com.example.tugasku_adhammaula_0102524001.ui.viewmodel.TugasViewModel

@Composable
fun AppNavigation(
    tugasViewModel: TugasViewModel,
    authViewModel: AuthViewModel
) {
    val navController = rememberNavController()
    val authState by authViewModel.authState.collectAsStateWithLifecycle()

    // Auth Gate: Jika SignedOut atau Error, kembalikan navigasi ke login & bersihkan backstack
    LaunchedEffect(authState) {
        if (authState is AuthState.SignedOut) {
            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val startRoute = if (authState is AuthState.SignedIn) "posts" else "login"

    NavHost(navController = navController, startDestination = startRoute) {

        // --- AUTH GRAPH (Public / Authentication Route) ---
        composable("login") {
            AuthScreen(
                authViewModel = authViewModel,
                onSignInSuccess = {
                    navController.navigate("posts") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // --- MAIN GRAPH (Protected Routes) ---
        composable("posts") {
            PostListScreen(
                onPostClick = { postId ->
                    navController.navigate("post_detail/$postId")
                },
                onNavigateToProfile = {
                    if (authState is AuthState.SignedIn) {
                        navController.navigate("profile")
                    } else {
                        navController.navigate("login")
                    }
                }
            )
        }

        composable(
            route = "post_detail/{postId}",
            arguments = listOf(navArgument("postId") { type = NavType.IntType })
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getInt("postId") ?: 1
            PostDetailScreen(
                postId = postId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Protected Area untuk NIM Digit 1: Profile / Account Screen
        composable("profile") {
            // Protected Navigation Guard: Jika SignedOut saat mencoba buka profile, redirect ke login
            if (authState !is AuthState.SignedIn) {
                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            } else {
                ProfileScreen(
                    authViewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        // --- Fitur TugasKu (Base Project) ---
        composable("daftar") {
            DaftarTugasScreen(
                viewModel = tugasViewModel,
                onNavigateToTambah = { navController.navigate("form/-1") },
                onNavigateToDetail = { id -> navController.navigate("detail/$id") }
            )
        }

        composable(
            route = "detail/{tugasId}",
            arguments = listOf(navArgument("tugasId") { type = NavType.IntType })
        ) { backStackEntry ->
            val tugasId = backStackEntry.arguments?.getInt("tugasId") ?: 0
            DetailTugasScreen(
                tugasId = tugasId,
                viewModel = tugasViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id -> navController.navigate("form/$id") }
            )
        }

        composable(
            route = "form/{tugasId}",
            arguments = listOf(navArgument("tugasId") { type = NavType.IntType })
        ) { backStackEntry ->
            val tugasId = backStackEntry.arguments?.getInt("tugasId") ?: -1
            FormTugasScreen(
                tugasId = if (tugasId == -1) null else tugasId,
                viewModel = tugasViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
