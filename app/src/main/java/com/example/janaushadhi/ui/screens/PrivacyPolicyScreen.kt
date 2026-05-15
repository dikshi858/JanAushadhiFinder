package com.example.janaushadhi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.janaushadhi.R

import com.example.janaushadhi.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.privacy_policy), fontWeight = FontWeight.Bold, color = MedicalBlueDark) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = MedicalBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(stringResource(R.string.privacy_policy), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MedicalBlueDark)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Welcome to Jan Aushadhi Finder. We are committed to protecting your personal information and your right to privacy.",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MedicalBlue
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "1. Information We Collect\n" +
                "We collect information that you provide to us such as name, email, and location to provide personalized services.\n\n" +
                "2. How We Use Your Information\n" +
                "We use your information to find nearby stores, set reminders, and improve our services.\n\n" +
                "3. Data Security\n" +
                "We implement appropriate security measures to protect your data.\n\n" +
                "4. Your Rights\n" +
                "You can request to update or delete your personal information at any time.",
                style = MaterialTheme.typography.bodyLarge,
                color = GrayText
            )
        }
    }
}
