package com.example.janaushadhi.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.janaushadhi.domain.model.Store
import com.example.janaushadhi.domain.repository.StoreRepository
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class StoreItem(
    val store: Store,
    val distanceMeters: Float,
    val distanceText: String,
    val isOpen: Boolean,
    val statusText: String
)

@HiltViewModel
class StoreViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: StoreRepository
) : ViewModel() {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _userLocation = MutableStateFlow<LatLng?>(null)
    val userLocation: StateFlow<LatLng?> = _userLocation

    private val _isOpenNowFilter = MutableStateFlow(false)
    val isOpenNowFilter: StateFlow<Boolean> = _isOpenNowFilter

    private val _sortByRelevance = MutableStateFlow(true)
    val sortByRelevance: StateFlow<Boolean> = _sortByRelevance

    private val _isMapLoading = MutableStateFlow(false)
    val isMapLoading: StateFlow<Boolean> = _isMapLoading

    val storeItems: StateFlow<List<StoreItem>> = combine(
        repository.getAllStores().catch { emit(emptyList()) },
        _userLocation,
        _searchQuery,
        _isOpenNowFilter,
        _sortByRelevance
    ) { stores, location, query, openOnly, relevance ->
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val items = stores.map { store ->
            val dist = if (location != null) {
                repository.calculateDistance(location.latitude, location.longitude, store.latitude, store.longitude)
            } else 0f
            
            val isOpen = store.isOpen(hour, minute)
            val statusText = if (isOpen) "Open" else "Closed · Opens ${store.openingTime}"

            StoreItem(
                store = store,
                distanceMeters = dist,
                distanceText = formatDistance(dist),
                isOpen = isOpen,
                statusText = statusText
            )
        }

        var filtered = if (query.isBlank()) {
            items
        } else {
            items.filter { 
                it.store.name.contains(query, ignoreCase = true) || 
                it.store.address.contains(query, ignoreCase = true)
            }
        }

        if (openOnly) {
            filtered = filtered.filter { it.isOpen }
        }

        if (relevance) {
            filtered = filtered.sortedWith(compareByDescending<StoreItem> { it.store.rating }.thenBy { it.distanceMeters })
        } else {
            filtered = filtered.sortedBy { it.distanceMeters }
        }
        filtered
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            try {
                repository.refreshStores()
            } catch (e: Exception) {
                Log.e("StoreViewModel", "Refresh failed", e)
            }
        }
    }

    private fun formatDistance(meters: Float): String {
        return if (meters < 1000) {
            String.format(Locale.US, "%.1f m", meters)
        } else {
            String.format(Locale.US, "%.1f km", meters / 1000f)
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchUserLocation() {
        _isMapLoading.value = true
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    _userLocation.value = LatLng(location.latitude, location.longitude)
                }
                _isMapLoading.value = false
            }
            .addOnFailureListener {
                _isMapLoading.value = false
            }
    }

    fun toggleOpenNowFilter() {
        _isOpenNowFilter.value = !_isOpenNowFilter.value
    }

    fun setSortByRelevance(relevance: Boolean) {
        _sortByRelevance.value = relevance
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }
}
