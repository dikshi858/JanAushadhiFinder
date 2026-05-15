package com.example.janaushadhi.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.janaushadhi.R
import com.example.janaushadhi.domain.model.Store
import com.example.janaushadhi.ui.theme.*
import com.example.janaushadhi.ui.viewmodel.StoreItem
import com.example.janaushadhi.ui.viewmodel.StoreViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(onBack: (() -> Unit)? = null, viewModel: StoreViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val searchQuery by viewModel.searchQuery.collectAsState()
    val storeItems by viewModel.storeItems.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    val isLoading by viewModel.isMapLoading.collectAsState()
    val openNowFilter by viewModel.isOpenNowFilter.collectAsState()
    val sortByRelevance by viewModel.sortByRelevance.collectAsState()
    
    val pullToRefreshState = rememberPullToRefreshState()
    if (pullToRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            viewModel.fetchUserLocation()
            delay(1500)
            pullToRefreshState.endRefresh()
        }
    }

    var selectedStore by remember { mutableStateOf<Store?>(null) }
    
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(12.7916, 77.6916), 14f)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            viewModel.fetchUserLocation()
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        } else {
            viewModel.fetchUserLocation()
        }
    }

    LaunchedEffect(userLocation) {
        userLocation?.let {
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(it, 14f))
        }
    }

    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.PartiallyExpanded
        )
    )

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 350.dp,
        sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        sheetContainerColor = MaterialTheme.colorScheme.surface,
        sheetContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp)
                    .nestedScroll(pullToRefreshState.nestedScrollConnection)
            ) {
                StoreListSheet(
                    storeItems = storeItems,
                    openNowFilter = openNowFilter,
                    sortByRelevance = sortByRelevance,
                    onStoreClick = { item ->
                        selectedStore = item.store
                        scope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(LatLng(item.store.latitude, item.store.longitude), 16f))
                            scaffoldState.bottomSheetState.partialExpand()
                        }
                    },
                    onToggleOpenNow = { viewModel.toggleOpenNowFilter() },
                    onSortChange = { viewModel.setSortByRelevance(it) }
                )
                
                PullToRefreshContainer(
                    state = pullToRefreshState,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = userLocation != null,
                ),
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = false,
                    zoomControlsEnabled = false,
                    mapToolbarEnabled = false
                )
            ) {
                storeItems.forEach { item ->
                    val store = item.store
                    Marker(
                        state = rememberMarkerState(position = LatLng(store.latitude, store.longitude)),
                        title = store.name,
                        icon = BitmapDescriptorFactory.defaultMarker(
                            if (selectedStore?.id == store.id) BitmapDescriptorFactory.HUE_AZURE 
                            else BitmapDescriptorFactory.HUE_RED
                        ),
                        onClick = {
                            selectedStore = store
                            scope.launch {
                                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(LatLng(store.latitude, store.longitude), 15f))
                            }
                            true
                        }
                    )
                }
            }

            // Floating My Location Button
            FloatingActionButton(
                onClick = { viewModel.fetchUserLocation() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 370.dp, end = 16.dp),
                containerColor = Color.White,
                contentColor = MedicalBlue,
                shape = CircleShape
            ) {
                Icon(if (userLocation != null) Icons.Default.MyLocation else Icons.Default.LocationSearching, contentDescription = null)
            }

            // Top Search Bar (Google Maps Style)
            Surface(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = MedicalBlue)
                        }
                    } else {
                        IconButton(onClick = { /* Menu */ }) {
                            Icon(Icons.Default.Menu, contentDescription = null, tint = Color.Gray)
                        }
                    }
                    TextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        placeholder = { Text(stringResource(R.string.search_location_placeholder), fontSize = 16.sp, color = Color.Gray) },
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        singleLine = true
                    )
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = null)
                        }
                    } else {
                        IconButton(onClick = { /* User Profile */ }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreListSheet(
    storeItems: List<StoreItem>,
    openNowFilter: Boolean,
    sortByRelevance: Boolean,
    onStoreClick: (StoreItem) -> Unit,
    onToggleOpenNow: () -> Unit,
    onSortChange: (Boolean) -> Unit
) {
    Column {
        // Handle Bar
        Box(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
            Surface(modifier = Modifier.width(36.dp).height(4.dp), color = Color.LightGray.copy(alpha = 0.5f), shape = CircleShape) {}
        }

        // Sheet Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                stringResource(R.string.stores),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium
            )
            IconButton(onClick = { /* Close sheet */ }) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cancel))
            }
        }

        // Filter Chips Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                InputChip(
                    selected = false,
                    onClick = { /* More filters */ },
                    label = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                )
            }
            
            item {
                InputChip(
                    selected = false,
                    onClick = { onSortChange(!sortByRelevance) },
                    label = { Text(if (sortByRelevance) stringResource(R.string.relevance) else stringResource(R.string.distance)) },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                )
            }

            item {
                FilterChip(
                    selected = openNowFilter,
                    onClick = onToggleOpenNow,
                    label = { Text(stringResource(R.string.open_now)) },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MedicalBlueLight,
                        selectedLabelColor = MedicalBlue
                    ),
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = openNowFilter, borderColor = Color.LightGray.copy(alpha = 0.5f))
                )
            }
            
            item {
                Text(
                    stringResource(R.string.more_filters),
                    style = MaterialTheme.typography.labelLarge, 
                    color = MedicalBlue,
                    modifier = Modifier.padding(start = 8.dp).clickable { }
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 12.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))

        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(storeItems) { item ->
                StoreItemCard(item, onClick = { onStoreClick(item) })
                HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.3f))
            }
        }
    }
}

@Composable
fun StoreItemCard(item: StoreItem, onClick: () -> Unit) {
    val store = item.store
    val context = LocalContext.current
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Text(
            text = store.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Normal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 2.dp)
        ) {
            if (store.rating > 0) {
                Text("${store.rating} ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                Text(" (${store.reviewCount}) · ", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            } else {
                Text("${stringResource(R.string.no_reviews)} · ", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
            Text(store.type, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
        
        // Dynamic status/distance line
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
            val statusColor = if (item.isOpen) Color(0xFF1B5E20) else Color(0xFFC62828)
            
            Surface(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = if (item.isOpen) stringResource(R.string.open) else stringResource(R.string.closed),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = if (item.isOpen) stringResource(R.string.closes_at, store.closingTime) else stringResource(R.string.opens_at, store.openingTime),
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            
            Text(" · ", color = Color.Gray)
            
            val distanceText = if (item.distanceMeters < 1000) {
                stringResource(R.string.meters_away, item.distanceMeters.toInt())
            } else {
                stringResource(R.string.km_away, item.distanceMeters / 1000f)
            }
            Text(distanceText, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        
        if (store.rating > 0) {
            Text(
                store.locality, 
                style = MaterialTheme.typography.bodyMedium, 
                color = Color.Gray,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // Simulated Stock Overview
        Column(modifier = Modifier.padding(top = 12.dp)) {
            Text(
                stringResource(R.string.stock_level),
                style = MaterialTheme.typography.labelSmall,
                color = MedicalBlueDark,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(3) { index ->
                    val medNames = listOf("Paracetamol", "Azithromycin", "Metformin")
                    val levels = listOf(85, 20, 0)
                    val colors = listOf(MedicalGreen, Color(0xFFFFB300), Color.Red)
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(medNames[index], style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = levels[index] / 100f,
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                            color = colors[index],
                            trackColor = colors[index].copy(alpha = 0.1f)
                        )
                    }
                }
            }
        }

        if (store.topReview != null) {
            Row(
                modifier = Modifier.padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.AccountCircle, 
                    contentDescription = null, 
                    tint = Color(0xFFB0BEC5), 
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "\"${store.topReview}\"", 
                    style = MaterialTheme.typography.bodyMedium, 
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.alpha(0.8f)
                )
            }
        }

        // Action Buttons Row
        LazyRow(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                StoreActionButton(
                    icon = Icons.Outlined.Directions,
                    label = stringResource(R.string.navigate),
                    onClick = {
                        val gmmIntentUri = Uri.parse("google.navigation:q=${store.latitude},${store.longitude}")
                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                            setPackage("com.google.android.apps.maps")
                        }
                        try { context.startActivity(mapIntent) } catch (e: Exception) {}
                    }
                )
            }
            if (store.phone.isNotBlank() && store.rating > 0) {
                item {
                    StoreActionButton(
                        icon = Icons.Outlined.Call,
                        label = stringResource(R.string.call),
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${store.phone}"))
                            try { context.startActivity(intent) } catch (e: Exception) {}
                        }
                    )
                }
            }
            item {
                StoreActionButton(
                    icon = Icons.Outlined.Share,
                    label = stringResource(R.string.share),
                    onClick = {
                        val sendIntent: Intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "${store.name}\n${store.address}")
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, null))
                    }
                )
            }
            item {
                StoreActionButton(
                    icon = if (store.isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    label = stringResource(R.string.save_label),
                    onClick = { /* Save logic */ }
                )
            }
            item {
                StoreActionButton(
                    icon = Icons.Default.Inventory,
                    label = stringResource(R.string.check_stock),
                    onClick = { /* Check stock logic */ }
                )
            }
        }
    }
}

@Composable
fun StoreActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.height(36.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.7f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MedicalBlue)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Normal)
    }
}
