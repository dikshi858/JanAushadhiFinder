package com.example.janaushadhi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.janaushadhi.data.local.MedicineStockEntity
import com.example.janaushadhi.domain.repository.StockRepository
import com.example.janaushadhi.domain.repository.StoreRepository
import com.example.janaushadhi.domain.model.Store
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockViewModel @Inject constructor(
    private val stockRepository: StockRepository,
    private val storeRepository: StoreRepository
) : ViewModel() {

    private val _stockRequests = MutableStateFlow<List<MedicineStockEntity>>(emptyList())
    val stockRequests = _stockRequests.asStateFlow()

    private val _nearbyStores = MutableStateFlow<List<Store>>(emptyList())
    val nearbyStores = _nearbyStores.asStateFlow()

    private val _isRequesting = MutableStateFlow(false)
    val isRequesting = _isRequesting.asStateFlow()

    private val _requestSuccess = MutableSharedFlow<String>()
    val requestSuccess = _requestSuccess.asSharedFlow()

    init {
        viewModelScope.launch {
            stockRepository.getAllStock().collect {
                _stockRequests.value = it
            }
        }
        
        viewModelScope.launch {
            storeRepository.getAllStores().collect {
                _nearbyStores.value = it
            }
        }
    }

    fun requestStock(medicineId: String, medicineName: String, storeId: String, storeName: String) {
        viewModelScope.launch {
            _isRequesting.value = true
            stockRepository.requestStock(medicineId, medicineName, storeId, storeName)
            _isRequesting.value = false
            _requestSuccess.emit("Stock request sent to $storeName")
        }
    }
}
