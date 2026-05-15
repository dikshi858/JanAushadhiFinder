package com.example.janaushadhi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.janaushadhi.R
import com.example.janaushadhi.ui.theme.*
import com.example.janaushadhi.ui.viewmodel.AuthViewModel
import com.example.janaushadhi.ui.viewmodel.LanguageViewModel
import com.example.janaushadhi.ui.viewmodel.ProfileViewModel
import com.example.janaushadhi.ui.viewmodel.ThemeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    themeViewModel: ThemeViewModel, 
    languageViewModel: LanguageViewModel,
    profileViewModel: ProfileViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
    onFavoritesClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit = {},
    onHelpSupportClick: () -> Unit = {},
    onSavingsCalculatorClick: () -> Unit = {},
    onStockRequestClick: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    onLogout: () -> Unit
) {
    val isDarkMode by themeViewModel.isDarkMode.collectAsState()
    val currentLanguage by languageViewModel.currentLanguage.collectAsState()
    val user by authViewModel.currentUser.collectAsState()
    
    // Defensive name/email handling
    val name = user?.name ?: "Guest User"
    val email = user?.email ?: "guest@janaushadhi.com"
    
    var showEditDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.profile), fontWeight = FontWeight.Bold, color = MedicalBlueDark) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = MedicalBlue)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ClinicalProfileCard(name, email, onEditClick = { showEditDialog = true })
            }

            item {
                Text(
                    stringResource(R.string.settings),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GrayText,
                    modifier = Modifier.padding(top = 8.dp, start = 8.dp)
                )
            }

            item {
                MedicalSettingsItem(
                    title = stringResource(R.string.check_savings), 
                    icon = Icons.Default.Calculate,
                    color = MedicalBlue,
                    onClick = onSavingsCalculatorClick
                )
            }

            item {
                MedicalSettingsItem(
                    title = stringResource(R.string.stock_request), 
                    icon = Icons.Default.Inventory,
                    color = Color(0xFF673AB7),
                    onClick = onStockRequestClick
                )
            }

            item {
                MedicalSettingsItem(
                    title = stringResource(R.string.my_favorites), 
                    icon = Icons.Default.Favorite,
                    color = Color(0xFFE91E63),
                    onClick = onFavoritesClick
                )
            }

            item {
                MedicalSettingsItem(
                    title = stringResource(R.string.dark_mode),
                    icon = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                    color = MedicalBlue,
                    trailing = {
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { themeViewModel.toggleTheme() }
                        )
                    }
                )
            }

            item {
                MedicalSettingsItem(
                    title = stringResource(R.string.language),
                    icon = Icons.Default.Language,
                    color = MedicalGreen,
                    trailing = {
                        Text(
                            text = when(currentLanguage) {
                                "hi" -> "हिंदी (Hindi)"
                                "kn" -> "ಕನ್ನಡ (Kannada)"
                                "te" -> "తెలుగు (Telugu)"
                                "ta" -> "தமிழ் (Tamil)"
                                else -> "English"
                            },
                            color = MedicalBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    },
                    onClick = { showLanguageDialog = true }
                )
            }

            item {
                MedicalSettingsItem(
                    title = stringResource(R.string.privacy_policy), 
                    icon = Icons.Default.PrivacyTip,
                    color = GrayText,
                    onClick = onPrivacyPolicyClick
                )
            }

            item {
                MedicalSettingsItem(
                    title = stringResource(R.string.help_support), 
                    icon = Icons.Default.HelpOutline,
                    color = GrayText,
                    onClick = onHelpSupportClick
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        authViewModel.logout()
                        onLogout()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(stringResource(R.string.logout), fontWeight = FontWeight.Bold)
                }
            }
        }

        if (showLanguageDialog) {
            LanguageDialog(
                currentLanguage = currentLanguage,
                onDismiss = { showLanguageDialog = false },
                onLanguageSelected = { 
                    languageViewModel.changeLanguage(it)
                    showLanguageDialog = false
                }
            )
        }

        if (showEditDialog) {
            EditProfileDialog(
                currentName = name,
                currentEmail = email,
                onDismiss = { showEditDialog = false },
                onConfirm = { newName, newEmail ->
                    profileViewModel.updateProfile(newName, newEmail)
                    showEditDialog = false
                }
            )
        }
    }
}

@Composable
fun LanguageDialog(currentLanguage: String, onDismiss: () -> Unit, onLanguageSelected: (String) -> Unit) {
    val languages = listOf(
        "en" to "English",
        "hi" to "हिंदी (Hindi)",
        "kn" to "ಕನ್ನಡ (Kannada)",
        "te" to "తెలుగు (Telugu)",
        "ta" to "தமிழ் (Tamil)"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.language), fontWeight = FontWeight.Bold) },
        text = {
            Column {
                languages.forEach { (code, name) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLanguageSelected(code) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = code == currentLanguage, onClick = { onLanguageSelected(code) })
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(name, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun EditProfileDialog(currentName: String, currentEmail: String, onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var name by remember { mutableStateOf(currentName) }
    var email by remember { mutableStateOf(currentEmail) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name, 
                    onValueChange = { name = it }, 
                    label = { Text(stringResource(R.string.medicine_name)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email, 
                    onValueChange = { email = it }, 
                    label = { Text(stringResource(R.string.email_label)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, email) }, shape = RoundedCornerShape(12.dp)) { 
                Text(stringResource(R.string.save)) 
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
fun ClinicalProfileCard(name: String, email: String, onEditClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color.White.copy(alpha = 0.3f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                IconButton(
                    onClick = onEditClick,
                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit_profile), tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Surface(
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ProfileStatItem(stringResource(R.string.health_id), "JH-10293")
                    VerticalDivider(color = Color.White.copy(alpha = 0.2f), modifier = Modifier.height(24.dp))
                    ProfileStatItem(stringResource(R.string.status), stringResource(R.string.active))
                }
            }
        }
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun MedicalSettingsItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth().then(
            if (onClick != null) Modifier.clickable { onClick() } else Modifier
        ),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.05f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = color.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (trailing != null) {
                trailing()
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.LightGray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
