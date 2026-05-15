package com.example.janaushadhi.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.janaushadhi.R
import com.example.janaushadhi.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsultationScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.doctor_consultation), fontWeight = FontWeight.Bold, color = MedicalBlueDark) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = MedicalBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        stringResource(R.string.free_consultation),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MedicalBlueDark
                    )
                    Text(
                        stringResource(R.string.consultation_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrayText
                    )
                }
            }

            item {
                ClinicalConsultationCard(
                    title = stringResource(R.string.voice_call_consultation),
                    description = stringResource(R.string.voice_desc),
                    icon = Icons.Default.Call,
                    buttonText = stringResource(R.string.call_doctor),
                    color = MedicalBlue,
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:18001808080"))
                        context.startActivity(intent)
                    }
                )
            }

            item {
                ClinicalConsultationCard(
                    title = stringResource(R.string.whatsapp_chat),
                    description = stringResource(R.string.whatsapp_desc),
                    icon = Icons.AutoMirrored.Filled.Chat,
                    buttonText = stringResource(R.string.start_chat),
                    color = Color(0xFF25D366),
                    onClick = {
                        val uri = Uri.parse("https://wa.me/911234567890?text=Hello, I need a consultation.")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        context.startActivity(intent)
                    }
                )
            }

            item {
                ClinicalConsultationCard(
                    title = stringResource(R.string.emergency_help),
                    description = stringResource(R.string.emergency_desc),
                    icon = Icons.Default.Warning,
                    buttonText = stringResource(R.string.emergency_call),
                    color = RedError,
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:102"))
                        context.startActivity(intent)
                    }
                )
            }
        }
    }
}

@Composable
fun ClinicalConsultationCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    buttonText: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = color.copy(alpha = 0.1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium, color = GrayText)
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = color)
            ) {
                Text(buttonText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
