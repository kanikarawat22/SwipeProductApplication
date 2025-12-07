package com.kanika.swipeproductapplication.viewmodel
// file: AddProductEnums.kt

/**
 * List of available product types as required for the selection field.
 */
val PRODUCT_TYPES = listOf("Product", "Service", "Other")

/**
 * Sealed class for one-time events triggered by the ViewModel (e.g., navigation, dialogs).
 */
sealed class AddProductEvent {
    data class Success(val message: String) : AddProductEvent()
    data class Error(val message: String) : AddProductEvent()
    data object ShowNotification : AddProductEvent()
    data object ValidationFailed : AddProductEvent()
}