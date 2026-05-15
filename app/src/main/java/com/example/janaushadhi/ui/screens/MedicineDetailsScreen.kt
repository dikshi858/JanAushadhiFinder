package com.example.janaushadhi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.janaushadhi.R
import com.example.janaushadhi.domain.model.Medicine
import com.example.janaushadhi.ui.navigation.Screen
import com.example.janaushadhi.ui.theme.*
import com.example.janaushadhi.ui.viewmodel.MedicineViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailsScreen(
    navController: NavController,
    medicineId: String,
    viewModel: MedicineViewModel = hiltViewModel()'['
) {
    var medicine by remember { mutableStateOf<Medicine?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val currentLang = remember(context) {
        try {
            val locales = context.resources.configuration.locales
            if (!locales.isEmpty) locales[0].language else "en"
        } catch (e: Exception) {
            "en"
        }
    }

    LaunchedEffect(medicineId) {
        medicine = viewModel.getMedicineById(medicineId)
        isLoading = false
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.medicine_details), fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                        Text(stringResource(R.string.stay_healthy), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back), tint = MedicalBlue)
                    }
                },
                actions = {
                    medicine?.let { med ->
                        IconButton(onClick = { viewModel.toggleFavorite(med) }) {
                            Icon(
                                imageVector = if (med.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = stringResource(R.string.my_favorites),
                                tint = if (med.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MedicalBlue)
            }
        } else {
            medicine?.let { med ->
                val typeLocalized = when(med.type) {
                    "Tablet" -> stringResource(R.string.type_tablet)
                    "Syrup" -> stringResource(R.string.type_syrup)
                    "Injection" -> stringResource(R.string.type_injection)
                    "Capsule" -> stringResource(R.string.type_capsule)
                    "Ointment" -> stringResource(R.string.type_ointment)
                    "Cream" -> stringResource(R.string.type_cream)
                    "Drops" -> stringResource(R.string.type_drops)
                    "Powder" -> stringResource(R.string.type_powder)
                    "Inhaler" -> stringResource(R.string.type_inhaler)
                    "Ayurvedic" -> stringResource(R.string.type_ayurvedic)
                    else -> med.type
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(MaterialTheme.colorScheme.background)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Header Info Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        border = BorderStroke(1.dp, MedicalBlue.copy(alpha = 0.05f))
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = med.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                    color = MedicalBlueDark
                                )
                                Surface(
                                    color = MedicalBlueLight,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        typeLocalized,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MedicalBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = med.genericName,
                                style = MaterialTheme.typography.titleMedium,
                                color = GrayText
                            )
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            // Price Comparison Section
                            PriceComparisonSection(med)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Savings Summary Card
                    SavingsSummaryCard(med)

                    Spacer(modifier = Modifier.height(24.dp))

                    // Clinical Details
                    Text(
                        "Clinical Information",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MedicalBlueDark,
                        modifier = Modifier.padding(bottom = 16.dp, start = 8.dp)
                    )

                    ClinicalDetailSection(stringResource(R.string.usage), med.getLocalizedUsage(currentLang), Icons.Default.Info)
                    ClinicalDetailSection(stringResource(R.string.dosage), med.dosage, Icons.AutoMirrored.Filled.MenuBook)
                    ClinicalDetailSection(stringResource(R.string.side_effects), med.sideEffects, Icons.Default.ReportProblem)
                    ClinicalDetailSection(stringResource(R.string.manufacturer), med.manufacturer, Icons.Default.Business)
                    ClinicalDetailSection(stringResource(R.string.availability), med.availability, Icons.Default.CheckCircle)

                    Button(
                        onClick = { 
                            navController.navigate(
                                Screen.StockSelection.route
                                    .replace("{medicineId}", med.id)
                                    .replace("{medicineName}", med.name)
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp).padding(top = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen),
                        border = BorderStroke(1.dp, MedicalGreen.copy(alpha = 0.1f))
                    ) {
                        Icon(Icons.Default.Inventory, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(stringResource(R.string.check_stock), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = { navController.navigate("stores") },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                    ) {
                        Icon(Icons.Default.NearMe, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(stringResource(R.string.find_in_stores), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            } ?: Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.information_not_available))
            }
        }
    }
}

@Composable
fun PriceComparisonSection(med: Medicine) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            PriceItem(stringResource(R.string.branded_price), med.brandedPrice, Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))
            PriceItem(stringResource(R.string.janaushadhi_price), med.price, MedicalGreen)
        }
        
        // Circular Savings Indicator
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.fillMaxSize(),
                color = Color.LightGray.copy(alpha = 0.2f),
                strokeWidth = 10.dp,
                trackColor = Color.Transparent,
                strokeCap = StrokeCap.Round
            )
            CircularProgressIndicator(
                progress = { (med.savingsPercentage / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxSize(),
                color = MedicalGreen,
                strokeWidth = 10.dp,
                strokeCap = StrokeCap.Round
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${med.savingsPercentage}%", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = MedicalGreen)
                Text(stringResource(R.string.savings), fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PriceItem(label: String, price: Double, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = color.copy(alpha = 0.8f))
        Text("₹$price", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = color)
    }
}

@Composable
fun SavingsSummaryCard(med: Medicine) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MedicalGreenLight.copy(alpha = 0.4f)),
        border = BorderStroke(1.dp, MedicalGreen.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = MedicalGreen
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Savings, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(stringResource(R.string.you_save), style = MaterialTheme.typography.labelSmall, color = MedicalGreen, fontWeight = FontWeight.Bold)
                    Text(
                        "₹${med.savings}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MedicalGreen
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MedicalGreen.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                SavingsStat(
                    label = stringResource(R.string.monthly_savings),
                    amount = med.savings * 3,
                    modifier = Modifier.weight(1f)
                )
                SavingsStat(
                    label = stringResource(R.string.yearly_savings),
                    amount = (med.savings / 10) * 365,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun SavingsStat(label: String, amount: Double, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = GrayText, fontWeight = FontWeight.Medium)
        Text("₹${String.format("%.2f", amount)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MedicalGreen)
    }
}

@Composable
fun ClinicalDetailSection(title: String, content: String, icon: ImageVector) {
    Row(modifier = Modifier.padding(bottom = 24.dp).fillMaxWidth()) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(10.dp),
            color = MedicalBlueLight.copy(alpha = 0.5f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MedicalBlueDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 24.sp,
                color = GrayText
            )
        }
    }
}
