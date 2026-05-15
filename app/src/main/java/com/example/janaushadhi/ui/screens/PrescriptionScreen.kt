package com.example.janaushadhi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.janaushadhi.R
import com.example.janaushadhi.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrescriptionScreen(onBack: () -> Unit) {
    var items by remember { mutableStateOf(initialPrescriptionItems) }
    
    val totalBrand = items.sumOf { it.brandPrice }
    val totalGeneric = items.sumOf { it.genericPrice }
    val totalSavings = totalBrand - totalGeneric

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.prescription_savings), fontWeight = FontWeight.Bold, color = MedicalBlueDark) },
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
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (items.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Savings, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("No items in your prescription", color = Color.Gray)
                            }
                        }
                    }
                } else {
                    items(items) { item ->
                        PrescriptionItemCard(item, onDelete = { items = items.filter { it.name != item.name } })
                    }

                    item {
                        SavingsSummaryCard(totalBrand, totalGeneric, totalSavings)
                    }
                }

                item {
                    InfoNoteCard()
                }
            }

            if (items.isNotEmpty()) {
                Button(
                    onClick = { items = emptyList() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RedError.copy(alpha = 0.1f), contentColor = RedError)
                ) {
                    Text("CLEAR ALL", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PrescriptionItemCard(item: PrescriptionItem, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MedicalBlue.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = MedicalBlue.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("💊", fontSize = 24.sp)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MedicalBlueDark)
                Text(item.composition, style = MaterialTheme.typography.bodySmall, color = GrayText)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("₹${item.brandPrice}", color = Color.Gray, style = MaterialTheme.typography.bodySmall.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough))
                Text("₹${item.genericPrice}", color = MedicalGreen, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = RedError.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun SavingsSummaryCard(brand: Int, generic: Int, savings: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MedicalGreenLight.copy(alpha = 0.4f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, MedicalGreen.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total Monthly Savings", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MedicalGreen)
                Text("₹$savings", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.headlineMedium, color = MedicalGreen)
            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MedicalGreen.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total MRP (Branded)", style = MaterialTheme.typography.bodyMedium, color = GrayText)
                Text("₹$brand", style = MaterialTheme.typography.bodyMedium, color = RedError, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Generic Price", style = MaterialTheme.typography.bodyMedium, color = GrayText)
                Text("₹$generic", style = MaterialTheme.typography.bodyMedium, color = MedicalGreen, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun InfoNoteCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MedicalBlueLight.copy(alpha = 0.3f),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MedicalBlue.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MedicalBlue)
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                "Generic medicines are safe, effective and approved by health experts worldwide.",
                style = MaterialTheme.typography.bodySmall,
                color = MedicalBlueDark
            )
        }
    }
}

data class PrescriptionItem(
    val name: String,
    val composition: String,
    val brandPrice: Int,
    val genericPrice: Int
)

val initialPrescriptionItems = listOf(
    PrescriptionItem("Crocin 650", "Paracetamol 650mg", 100, 20),
    PrescriptionItem("Dolo 650", "Paracetamol 650mg", 120, 24),
    PrescriptionItem("Brufen 400", "Ibuprofen 400mg", 150, 30),
    PrescriptionItem("Azithral 500", "Azithromycin 500mg", 300, 60)
)
