package com.kanika.swipeproductapplication.viewmodel

// file: ProductListViewModel.kt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kanika.swipeproductapplication.data.local.ProductEntity
import com.kanika.swipeproductapplication.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first // Added for clean initial state handling
import kotlinx.coroutines.launch

/**
 * ViewModel for the Product Listing Screen (Screen 1).
 */
class ProductListViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    // Internal holder for the flow of products from the local repository (Source of Truth)
    // NOTE: This flow automatically updates when the repository's data changes.
    private val _allProducts = repository.getProducts()

    // State flow for the user's search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // State flow for the UI state that is observed by the screen
    private val _uiState = MutableStateFlow<ProductListState>(ProductListState.Loading)
    val uiState: StateFlow<ProductListState> = _uiState

    init {
        // --- CRITICAL FIX: Trigger Network Fetch Separately ---
        // Launch the network operation once. This fetches data from the API and
        // saves it to the local database/repository.
        viewModelScope.launch {
            repository.getProducts()
        }

        // Combine the local product list with the search query to produce the final UI state
        viewModelScope.launch {
            _allProducts.combine(_searchQuery) { products, query ->

                val filteredList = filterProducts(products, query)

                // Determine the final state based on the filtered list and the current search query
                when {
                    filteredList.isEmpty() && query.isBlank() -> ProductListState.Empty // No data in DB, not searching
                    filteredList.isEmpty() && query.isNotBlank() -> ProductListState.Empty // Search returned no results
                    else -> ProductListState.Success(filteredList)
                }
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    /**
     * Updates the search query, triggering the list filtering.
     */
    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    /**
     * Performs case-insensitive filtering on product name and type.
     */
    private fun filterProducts(products: List<ProductEntity>, query: String): List<ProductEntity> {
        return if (query.isBlank()) {
            products
        } else {
            val lowerCaseQuery = query.lowercase()
            products.filter { product ->
                product.productName.lowercase().contains(lowerCaseQuery) ||
                        product.productType.lowercase().contains(lowerCaseQuery)
            }
        }
    }
}