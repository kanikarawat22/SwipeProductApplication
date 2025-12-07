package com.kanika.swipeproductapplication.viewmodel

import com.kanika.swipeproductapplication.data.local.ProductEntity

// file: ProductListState.kt

/**
 * Sealed class representing all possible states for the Product Listing Screen UI.
 */
sealed class ProductListState {
    // Initial loading state, shows progress bar
    data object Loading : ProductListState()

    // Successfully loaded data, holds the list of products
    data class Success(val products: List<ProductEntity>) : ProductListState()

    // An error occurred (e.g., network timeout after initial load)
    data class Error(val message: String) : ProductListState()

    // State when the list is empty (e.g., after a search yields no results)
    data object Empty : ProductListState()
}