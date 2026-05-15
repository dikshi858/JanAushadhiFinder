package com.example.janaushadhi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.janaushadhi.R
import com.example.janaushadhi.domain.model.Medicine
import com.example.janaushadhi.ui.components.MedicineCard
import com.example.janaushadhi.ui.theme.*
import com.example.janaushadhi.ui.viewmodel.MedicineViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onMedicineClick: (String) -> Unit,
    onCheckStock: (String, String) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    viewModel: MedicineViewModel = hiltViewModel()
) {
    val favorites by viewModel.favoriteMedicines.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.my_favorites), fontWeight = FontWeight.Bold, color = MedicalBlueDark) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = MedicalBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No favorite medicines yet", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(favorites) { medicine ->
                    MedicineCard(
                        medicine = medicine,
                        onClick = { onMedicineClick(medicine.id) },
                        onCheckStock = { onCheckStock(medicine.id, medicine.name) }
                    )
                }
            }
        }
    }
}
