package com.example.janaushadhi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.janaushadhi.domain.model.Medicine
import com.example.janaushadhi.domain.repository.MedicineRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MedicineViewModel @Inject constructor(
    private val repository: MedicineRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _suggestions = MutableStateFlow<List<Medicine>>(emptyList())
    val suggestions = _suggestions.asStateFlow()

    private val _isShowingAll = MutableStateFlow(false)
    val isShowingAll = _isShowingAll.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    init {
        viewModelScope.launch {
            repository.refreshMedicines()
        }
    }

    val popularMedicines = repository.getPopularMedicines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val medicinesByCategory = _selectedCategory.flatMapLatest { category ->
        if (category == null) flowOf(emptyList())
        else repository.getMedicinesByCategory(category)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pagedMedicines: Flow<PagingData<Medicine>> = repository.getAllMedicinesPaged()
        .cachedIn(viewModelScope)

    val searchResults = searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.searchMedicines(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteMedicines = repository.getFavoriteMedicines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        updateSuggestions(query)
    }

    fun setShowAll(show: Boolean) {
        _isShowingAll.value = show
        if (show) {
            _selectedCategory.value = null
        }
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
        if (category != null) {
            _isShowingAll.value = false
        }
    }

    private fun updateSuggestions(query: String) {
        if (query.length >= 2) {
            viewModelScope.launch {
                _suggestions.value = repository.getSuggestions(query)
            }
        } else {
            _suggestions.value = emptyList()
        }
    }

    fun toggleFavorite(medicine: Medicine) {
        viewModelScope.launch {
            repository.toggleFavorite(medicine.id, !medicine.isFavorite)
        }
    }

    suspend fun getMedicineById(id: String): Medicine? {
        return repository.getMedicineById(id)
    }
}
