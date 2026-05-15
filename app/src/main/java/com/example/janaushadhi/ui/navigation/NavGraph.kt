package com.example.janaushadhi.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.janaushadhi.ui.screens.*
import com.example.janaushadhi.ui.viewmodel.LanguageViewModel
import com.example.janaushadhi.ui.viewmodel.ThemeViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    themeViewModel: ThemeViewModel,
    languageViewModel: LanguageViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        composable(Screen.Prescription.route) {
            PrescriptionScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Stores.route) {
            StoreScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Awareness.route) {
            AwarenessScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Reminders.route) {
            ReminderScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                themeViewModel = themeViewModel,
                languageViewModel = languageViewModel,
                onFavoritesClick = { navController.navigate(Screen.Favorites.route) },
                onPrivacyPolicyClick = { navController.navigate(Screen.PrivacyPolicy.route) },
                onHelpSupportClick = { navController.navigate(Screen.HelpSupport.route) },
                onSavingsCalculatorClick = { navController.navigate(Screen.SavingsCalculator.route) },
                onStockRequestClick = { navController.navigate(Screen.StockRequest.route) },
                onBack = { navController.popBackStack() },
                onLogout = { 
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Screen.MedicineDetails.route,
            arguments = listOf(navArgument("medicineId") { type = NavType.StringType })
        ) { backStackEntry ->
            val medicineId = backStackEntry.arguments?.getString("medicineId") ?: ""
            MedicineDetailsScreen(navController, medicineId)
        }
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onMedicineClick = { id -> 
                    navController.navigate(Screen.MedicineDetails.route.replace("{medicineId}", id))
                },
                onCheckStock = { id, name ->
                    navController.navigate(
                        Screen.StockSelection.route
                            .replace("{medicineId}", id)
                            .replace("{medicineName}", name)
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.PrivacyPolicy.route) {
            PrivacyPolicyScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.HelpSupport.route) {
            HelpSupportScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Consultation.route) {
            ConsultationScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }
        composable(Screen.SavingsCalculator.route) {
            SavingsCalculatorScreen(navController)
        }
        composable(Screen.StockRequest.route) {
            StockRequestScreen(navController)
        }
        composable(
            route = Screen.StockSelection.route,
            arguments = listOf(
                navArgument("medicineId") { type = NavType.StringType },
                navArgument("medicineName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val medicineId = backStackEntry.arguments?.getString("medicineId") ?: ""
            val medicineName = backStackEntry.arguments?.getString("medicineName") ?: ""
            StockSelectionScreen(navController, medicineId, medicineName)
        }
    }
}
