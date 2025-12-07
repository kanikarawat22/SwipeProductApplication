package com.kanika.swipeproductapplication.ui

// file: AppNavHost.kt

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

/**
 * Sealed class defining the navigation routes (for type-safe navigation).
 */
sealed class Screen(val route: String) {
    data object ProductList : Screen("product_list")
    data object AddProduct : Screen("add_product") // Used for the Bottom Sheet
}

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.ProductList.route) {

        // Screen 1: Product Listing
        composable(Screen.ProductList.route) {
            ProductListScreen(
                onNavigateToAddProduct = {
                    navController.navigate(Screen.AddProduct.route)
                }
            )
        }

        // Screen 2: Add Product (This will be implemented as a Modal Bottom Sheet in Phase 4)
        composable(Screen.AddProduct.route) {
            AddProductScreen(
                onProductAdded = {
                    // Navigate back to list after adding
                    navController.popBackStack()
                }
            )
        }
    }
}