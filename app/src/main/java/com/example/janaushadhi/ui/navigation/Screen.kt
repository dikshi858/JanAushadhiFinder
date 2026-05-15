package com.example.janaushadhi.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.janaushadhi.R

sealed class Screen(val route: String, @StringRes val resourceId: Int, val icon: ImageVector) {
    object Splash : Screen("splash", R.string.app_name, Icons.Default.Info)
    object Home : Screen("home", R.string.home, Icons.Default.Home)
    object Prescription : Screen("prescription", R.string.savings, Icons.AutoMirrored.Filled.ListAlt)
    object Stores : Screen("stores", R.string.stores, Icons.Default.Store)
    object Awareness : Screen("awareness", R.string.health_awareness, Icons.Default.Info)
    object Reminders : Screen("reminders", R.string.reminders, Icons.Default.Notifications)
    object Profile : Screen("profile", R.string.profile, Icons.Default.Person)
    object MedicineDetails : Screen("medicine_details/{medicineId}", R.string.medicine_details, Icons.Default.Info)
    object Favorites : Screen("favorites", R.string.my_favorites, Icons.Default.Favorite)
    object PrivacyPolicy : Screen("privacy_policy", R.string.privacy_policy, Icons.Default.PrivacyTip)
    object HelpSupport : Screen("help_support", R.string.help_support, Icons.AutoMirrored.Filled.Help)
    object Consultation : Screen("consultation", R.string.doctor_consultation, Icons.Default.LocalHospital)
    object SavingsCalculator : Screen("savings_calculator", R.string.savings, Icons.Default.Calculate)
    object StockRequest : Screen("stock_request", R.string.app_name, Icons.Default.Inventory)
    object Login : Screen("login", R.string.app_name, Icons.AutoMirrored.Filled.Login)
    object Register : Screen("register", R.string.app_name, Icons.Default.AppRegistration)
    object StockSelection : Screen("stock_selection/{medicineId}/{medicineName}", R.string.check_stock, Icons.Default.Inventory)
    object EmergencyContacts : Screen("emergency_contacts", R.string.emergency_contacts, Icons.Default.Emergency)
}
