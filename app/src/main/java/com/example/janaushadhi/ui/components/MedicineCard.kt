package com.example.janaushadhi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.janaushadhi.R
import com.example.janaushadhi.domain.model.Medicine
import com.example.janaushadhi.ui.navigation.Screen
import com.example.janaushadhi.ui.theme.*

@Composable
fun MedicineCard(medicine: Medicine, onClick: () -> Unit, onCheckStock: () -> Unit = {}) {
    val context = LocalContext.current
    
    // SAFE locale detection
    val currentLang = remember(context) {
        try {
            val locales = context.resources.configuration.locales
            if (!locales.isEmpty) locales[0].language else "en"
        } catch (e: Exception) {
            "en"
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(60.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        when(medicine.type) {
                            "Tablet" -> "💊"
                            "Syrup" -> "🧪"
                            "Injection" -> "💉"
                            else -> "📦"
                        },
                        fontSize = 32.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        medicine.name,
                        style = MaterialTheme.typography.titleMedium, 
                        fontWeight = FontWeight.Bold, 
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (medicine.availability == "In Stock") {
                        Surface(color = MedicalGreen.copy(alpha = 0.1f), shape = CircleShape) {
                            Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
                                Text(stringResource(R.string.in_stock), style = MaterialTheme.typography.labelSmall, color = MedicalGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Text(medicine.genericName, style = MaterialTheme.typography.bodySmall, color = GrayText)
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    Icon(Icons.Default.Store, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        stringResource(R.string.nearby_stores) + ": 5", // Simulated
                        style = MaterialTheme.typography.labelSmall,
                        color = MedicalBlue
                    )
                }

                Text(medicine.manufacturer, style = MaterialTheme.typography.labelSmall, color = GrayText.copy(alpha = 0.7f))
                
                Spacer(modifier = Modifier.height(12.dp))

                // Price Comparison Layout
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(stringResource(R.string.branded_price), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text("₹${medicine.brandedPrice}", style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp), color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(stringResource(R.string.janaushadhi_price), style = MaterialTheme.typography.labelSmall, color = MedicalGreen)
                        Text("₹${medicine.price}", style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp), color = MedicalGreen, fontWeight = FontWeight.ExtraBold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Price Progress Bar
                val progress = if (medicine.brandedPrice > 0) (medicine.price / medicine.brandedPrice).toFloat() else 0f
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.LightGray.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(MedicalGreen)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Savings, contentDescription = null, tint = MedicalGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${stringResource(R.string.you_save)} ₹${medicine.savings}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MedicalGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(color = MedicalGreen, shape = RoundedCornerShape(12.dp)) {
                        Text(
                            stringResource(R.string.save_percent, medicine.savingsPercentage),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onCheckStock,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MedicalGreen.copy(alpha = 0.3f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MedicalGreen)
                ) {
                    Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.check_stock), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
