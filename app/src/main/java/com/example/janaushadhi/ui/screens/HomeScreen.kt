package com.example.janaushadhi.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.example.janaushadhi.R
import com.example.janaushadhi.ui.components.MedicineCard
import com.example.janaushadhi.ui.navigation.Screen
import com.example.janaushadhi.ui.theme.*
import com.example.janaushadhi.ui.viewmodel.MedicineViewModel
import kotlinx.coroutines.delay
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: MedicineViewModel = hiltViewModel()
) {
    val tag = "HomeScreen"
    Log.d(tag, "HomeScreen composing")

    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val pagedMedicines = viewModel.pagedMedicines.collectAsLazyPagingItems()
    val suggestions by viewModel.suggestions.collectAsState()
    val popularMedicines by viewModel.popularMedicines.collectAsState()
    val isShowingAll by viewModel.isShowingAll.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val medicinesByCategory by viewModel.medicinesByCategory.collectAsState()

    val categoryLabels = mapOf(
        "BP" to stringResource(R.string.cat_bp),
        "Diabetes" to stringResource(R.string.cat_diabetes),
        "Fever" to stringResource(R.string.cat_fever),
        "Allergy" to stringResource(R.string.cat_allergy),
        "Pain Relief" to stringResource(R.string.cat_pain_relief),
        "Gastric" to stringResource(R.string.cat_gastric),
        "Antibiotics" to stringResource(R.string.cat_antibiotic)
    )

    val pullToRefreshState = rememberPullToRefreshState()
    if (pullToRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            viewModel.onSearchQueryChange(searchQuery)
            delay(1500)
            pullToRefreshState.endRefresh()
        }
    }

    Scaffold(
        topBar = {
            HomeTopBar(navController)
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .nestedScroll(pullToRefreshState.nestedScrollConnection)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                SearchSection(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    suggestions = suggestions,
                    onSuggestionClick = { med ->
                        viewModel.onSearchQueryChange(med.name)
                    }
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    if (searchQuery.isBlank()) {
                        if (!isShowingAll && selectedCategory == null) {
                            item {
                                SavingsBanner(navController)
                            }
                            
                            item {
                                CategorySection(
                                    selectedCategory = selectedCategory,
                                    onCategoryClick = { viewModel.selectCategory(it) }
                                )
                            }

                            item {
                                SectionHeader(stringResource(R.string.popular_medicines)) {
                                    viewModel.setShowAll(true)
                                }
                            }

                            items(popularMedicines, key = { it.id }) { medicine ->
                                MedicineCard(
                                    medicine = medicine,
                                    onClick = { 
                                        navController.navigate(Screen.MedicineDetails.route.replace("{medicineId}", medicine.id)) 
                                    },
                                    onCheckStock = {
                                        navController.navigate(
                                            Screen.StockSelection.route
                                                .replace("{medicineId}", medicine.id)
                                                .replace("{medicineName}", medicine.name)
                                        )
                                    }
                                )
                            }
                        } else if (selectedCategory != null) {
                            item {
                                val currentCategory = selectedCategory
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val label = if (currentCategory != null) categoryLabels[currentCategory] ?: currentCategory else ""
                                    Text(
                                        stringResource(R.string.category_label, label),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(onClick = { viewModel.selectCategory(null) }) {
                                        Text(stringResource(R.string.clear_filter))
                                    }
                                }
                            }

                            items(medicinesByCategory, key = { it.id }) { medicine ->
                                MedicineCard(
                                    medicine = medicine,
                                    onClick = { 
                                        navController.navigate(Screen.MedicineDetails.route.replace("{medicineId}", medicine.id)) 
                                    },
                                    onCheckStock = {
                                        navController.navigate(
                                            Screen.StockSelection.route
                                                .replace("{medicineId}", medicine.id)
                                                .replace("{medicineName}", medicine.name)
                                        )
                                    }
                                )
                            }
                        } else {
                            // Showing all (paged)
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        stringResource(R.string.all_medicines),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(onClick = { viewModel.setShowAll(false) }) {
                                        Text(stringResource(R.string.show_popular))
                                    }
                                }
                            }

                            items(
                                count = pagedMedicines.itemCount,
                                key = pagedMedicines.itemKey { it.id },
                                contentType = pagedMedicines.itemContentType { "medicine" }
                            ) { index ->
                                pagedMedicines[index]?.let { medicine ->
                                    MedicineCard(
                                        medicine = medicine,
                                        onClick = { 
                                            navController.navigate(Screen.MedicineDetails.route.replace("{medicineId}", medicine.id)) 
                                        },
                                        onCheckStock = {
                                            navController.navigate(
                                                Screen.StockSelection.route
                                                    .replace("{medicineId}", medicine.id)
                                                    .replace("{medicineName}", medicine.name)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            Text(
                                stringResource(R.string.search_results_for, searchQuery),
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        items(searchResults, key = { it.id }) { medicine ->
                            MedicineCard(
                                medicine = medicine,
                                onClick = { 
                                    navController.navigate(Screen.MedicineDetails.route.replace("{medicineId}", medicine.id)) 
                                },
                                onCheckStock = {
                                    navController.navigate(
                                        Screen.StockSelection.route
                                            .replace("{medicineId}", medicine.id)
                                            .replace("{medicineName}", medicine.name)
                                    )
                                }
                            )
                        }
                    }
                }
            }

            PullToRefreshContainer(
                state = pullToRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(navController: NavController) {
    CenterAlignedTopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MedicalServices, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MedicalBlueDark
                )
            }
        },
        actions = {
            IconButton(onClick = { navController.navigate(Screen.EmergencyContacts.route) }) {
                Icon(Icons.Default.Emergency, contentDescription = "Emergency", tint = Color.Red)
            }
            IconButton(onClick = { navController.navigate(Screen.Favorites.route) }) {
                Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = MedicalBlue)
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

@Composable
fun SearchSection(
    query: String,
    onQueryChange: (String) -> Unit,
    suggestions: List<com.example.janaushadhi.domain.model.Medicine>,
    onSuggestionClick: (com.example.janaushadhi.domain.model.Medicine) -> Unit
) {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    
    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    val speechIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
    }

    val speechListener = remember {
        object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    onQueryChange(matches[0])
                }
                isListening = false
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }

    DisposableEffect(Unit) {
        speechRecognizer.setRecognitionListener(speechListener)
        onDispose { speechRecognizer.destroy() }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            speechRecognizer.startListening(speechIntent)
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(if (isListening) stringResource(R.string.listening) else stringResource(R.string.search_medicines_hint)) },
            leadingIcon = { 
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = MedicalBlue)
                    }
                } else {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MedicalBlue)
                }
            },
            trailingIcon = {
                Row {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = null)
                        }
                    }
                    IconButton(onClick = { 
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            speechRecognizer.startListening(speechIntent)
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }) {
                        Icon(
                            if (isListening) Icons.Default.MicNone else Icons.Default.Mic, 
                            contentDescription = "Voice Search",
                            tint = if (isListening) Color.Red else MedicalBlue
                        )
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MedicalBlue,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        if (query.length >= 2 && suggestions.isNotEmpty()) {
            Card(
                modifier = Modifier.padding(top = 8.dp).fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column {
                    suggestions.take(5).forEach { med ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSuggestionClick(med) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(med.name, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(med.type, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavingsBanner(navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MedicalBlue)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.switch_to_generic),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    stringResource(R.string.save_up_to_80),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { navController.navigate(Screen.SavingsCalculator.route) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(stringResource(R.string.check_savings), color = MedicalBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            Icon(
                Icons.Default.Savings,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.size(80.dp)
            )
        }
    }
}

@Composable
fun CategorySection(
    selectedCategory: String?,
    onCategoryClick: (String) -> Unit
) {
    val categories = listOf(
        Triple("BP", Icons.Default.MonitorHeart, Color(0xFFE91E63)),
        Triple("Diabetes", Icons.Default.WaterDrop, Color(0xFF2196F3)),
        Triple("Fever", Icons.Default.Thermostat, Color(0xFFFF9800)),
        Triple("Allergy", Icons.Default.AcUnit, Color(0xFF9C27B0)),
        Triple("Pain Relief", Icons.Default.Healing, Color(0xFFF44336)),
        Triple("Gastric", Icons.Default.LocalDrink, Color(0xFF4CAF50)),
        Triple("Antibiotics", Icons.Default.Medication, Color(0xFF795548))
    )

    val categoryLabels = mapOf(
        "BP" to stringResource(R.string.cat_bp),
        "Diabetes" to stringResource(R.string.cat_diabetes),
        "Fever" to stringResource(R.string.cat_fever),
        "Allergy" to stringResource(R.string.cat_allergy),
        "Pain Relief" to stringResource(R.string.cat_pain_relief),
        "Gastric" to stringResource(R.string.cat_gastric),
        "Antibiotics" to stringResource(R.string.cat_antibiotic)
    )

    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        SectionHeader(stringResource(R.string.browse_categories))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(categories) { (id, icon, color) ->
                CategoryItem(
                    name = categoryLabels[id] ?: id,
                    icon = icon,
                    color = color,
                    isSelected = id == selectedCategory,
                    onClick = { onCategoryClick(id) }
                )
            }
        }
    }
}

@Composable
fun CategoryItem(
    name: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = RoundedCornerShape(20.dp),
            color = if (isSelected) color else color.copy(alpha = 0.1f),
            border = if (isSelected) null else BorderStroke(1.dp, color.copy(alpha = 0.2f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else color,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
            color = if (isSelected) color else Color.Unspecified
        )
    }
}

@Composable
fun SectionHeader(title: String, onSeeAll: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
        if (onSeeAll != null) {
            Text(
                stringResource(R.string.see_all),
                style = MaterialTheme.typography.labelMedium,
                color = MedicalBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onSeeAll() }
            )
        }
    }
}
