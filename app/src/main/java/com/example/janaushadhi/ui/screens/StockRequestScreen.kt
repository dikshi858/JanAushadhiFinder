package com.example.janaushadhi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.janaushadhi.R
import com.example.janaushadhi.data.local.MedicineStockEntity
import com.example.janaushadhi.ui.theme.*
import com.example.janaushadhi.ui.viewmodel.StockViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockRequestScreen(
    navController: NavController,
    viewModel: StockViewModel = hiltViewModel()
) {
    val stockRequests by viewModel.stockRequests.collectAsState()
    
    val pullToRefreshState = rememberPullToRefreshState()
    if (pullToRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            delay(1500)
            pullToRefreshState.endRefresh()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.stock_request), fontWeight = FontWeight.Bold, color = MedicalBlueDark) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = MedicalBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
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
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            color = MedicalBlueLight.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                "History of your stock availability requests to nearby stores.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MedicalBlueDark,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    if (stockRequests.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No requests yet", color = Color.Gray)
                            }
                        }
                    } else {
                        items(stockRequests.reversed()) { request ->
                            StockRequestCard(request = request)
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

@Composable
fun StockRequestCard(request: MedicineStockEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MedicalBlue.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(12.dp),
                color = MedicalBlue.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Inventory, contentDescription = null, tint = MedicalBlue)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(request.medicineName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                Text(request.storeName, style = MaterialTheme.typography.bodySmall, color = MedicalBlue)
                val date = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(request.updatedTime))
                Text(date, style = MaterialTheme.typography.labelSmall, color = GrayText.copy(alpha = 0.7f))
            }

            StockStatusBadge(status = request.stockStatus)
        }
    }
}

@Composable
fun StockStatusBadge(status: String) {
    val color = when (status) {
        "In Stock" -> MedicalGreen
        "Limited Stock" -> Color(0xFFFFA000)
        "Out of Stock" -> Color.Red
        "Available Tomorrow" -> MedicalBlue
        else -> Color.Gray
    }

    val translatedStatus = when (status) {
        "In Stock" -> stringResource(R.string.in_stock)
        "Limited Stock" -> stringResource(R.string.limited_stock)
        "Out of Stock" -> stringResource(R.string.out_of_stock)
        "Available Tomorrow" -> stringResource(R.string.available_tomorrow)
        else -> status
    }

    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = translatedStatus,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
