package com.kanika.swipeproductapplication.ui

// file: ProductListScreen.kt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel

// NOTE: I am assuming the ProductEntity import is correct based on your build file setup.
// If it fails, you may need to adjust the import path for ProductEntity.
import com.kanika.swipeproductapplication.data.local.ProductEntity
import com.kanika.swipeproductapplication.viewmodel.ProductListState
import com.kanika.swipeproductapplication.viewmodel.ProductListViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    viewModel: ProductListViewModel = koinViewModel(),
    onNavigateToAddProduct: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(" Swipe Product") })
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddProduct,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Product")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                label = { Text("Search Products") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Content based on UI State
            when (val state = uiState) {
                ProductListState.Loading -> LoadingContent()
                is ProductListState.Error -> ErrorContent(state.message)
                ProductListState.Empty -> EmptyContent(searchQuery.isNotBlank())
                is ProductListState.Success -> SuccessContent(state.products)
            }
        }
    }
}

// --- State-Specific Composable Functions ---

@Composable
fun SuccessContent(products: List<ProductEntity>) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 80.dp) // Space for the FAB
    ) {
        items(products) { product ->
            // Assuming you have a Composable called ProductListItem defined elsewhere
            ProductListItem(product = product)
        }
    }
}

@Composable
fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Visual indicator, such as a progress bar
        CircularProgressIndicator(modifier = Modifier.size(48.dp))

        // 🛠️ FIX APPLIED: Line 93 was changed from an invalid markdown tag to a comment.
        // [Image of circular progress indicator loading]
    }
}

@Composable
fun ErrorContent(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Error loading data: $message", color = MaterialTheme.colorScheme.error)
    }
}

@Composable
fun EmptyContent(isSearching: Boolean) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val message = if (isSearching) {
            "No products match your search criteria."
        } else {
            "No products available. Add your first product!"
        }
        Text(message, style = MaterialTheme.typography.titleMedium)
    }
}