package com.kanika.swipeproductapplication.viewmodel

// file: AddProductViewModel.kt

import android.app.Application
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.core.content.getSystemService
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kanika.swipeproductapplication.data.repository.ProductRepository
import com.kanika.swipeproductapplication.model.AddProductRequest
import com.kanika.swipeproductapplication.util.FileUtils
import com.kanika.swipeproductapplication.util.SyncScheduler
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

/**
 * Data class representing the mutable state of the Add Product form.
 */
data class AddProductUiState(
    val selectedProductType: String = "",
    val name: String = "",
    val price: String = "",
    val tax: String = "",
    val imageUri: Uri? = null, // URI of the selected local image
    val isLoading: Boolean = false,
    val nameError: Boolean = false,
    val priceError: Boolean = false,
    val taxError: Boolean = false,
    val typeError: Boolean = false
)

/**
 * ViewModel for the Add Product Screen (Screen 2).
 * Uses AndroidViewModel to access the Application Context for network check.
 */
class AddProductViewModel(
    application: Application,
    private val repository: ProductRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(AddProductUiState())
    val uiState: StateFlow<AddProductUiState> = _uiState

    // Channel for one-time events (like showing dialogs or notifications)
    private val _events = Channel<AddProductEvent>()
    val events = _events.receiveAsFlow()

    private fun isOnline(): Boolean {
        val connectivityManager = getApplication<Application>().getSystemService<ConnectivityManager>()
        val network = connectivityManager?.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    // --- State Update Methods ---

    fun updateProductType(type: String) = _uiState.update { it.copy(selectedProductType = type, typeError = false) }
    fun updateName(name: String) = _uiState.update { it.copy(name = name, nameError = false) }
    fun updatePrice(price: String) = _uiState.update { it.copy(price = price, priceError = false) }
    fun updateTax(tax: String) = _uiState.update { it.copy(tax = tax, taxError = false) }
    fun updateImageUri(uri: Uri?) = _uiState.update { it.copy(imageUri = uri) }

    // --- Validation and Submission ---

    private fun validateFields(state: AddProductUiState): Boolean {
        var isValid = true
        // 1. Product Type
        if (state.selectedProductType.isBlank()) {
            _uiState.update { it.copy(typeError = true) }; isValid = false
        }
        // 2. Product Name
        if (state.name.isBlank()) {
            _uiState.update { it.copy(nameError = true) }; isValid = false
        }
        // 3. Price (must be a valid decimal)
        if (state.price.toDoubleOrNull() == null || state.price.toDouble() <= 0) {
            _uiState.update { it.copy(priceError = true) }; isValid = false
        }
        // 4. Tax (must be a valid decimal)
        if (state.tax.toDoubleOrNull() == null || state.tax.toDouble() < 0) {
            _uiState.update { it.copy(taxError = true) }; isValid = false
        }

        // Note: Image validation (1:1 ratio, format) is typically done during the image selection process
        // in the UI layer or a dedicated utility, as it requires file metadata access.

        if (!isValid) {
            viewModelScope.launch { _events.send(AddProductEvent.ValidationFailed) }
        }
        return isValid
    }

    /**
     * Attempts to submit the product, either online or offline.
     */
    fun submitProduct() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }
        val currentState = _uiState.value

        if (!validateFields(currentState)) {
            _uiState.update { it.copy(isLoading = false) }
            return@launch
        }

        val isOnline = isOnline()
        var imageFile: File? = null

        // If an image is selected, create a temporary file for upload/local saving
        currentState.imageUri?.let { uri ->
            imageFile = FileUtils.getTempFileFromUri(getApplication(), uri)
// ...
        }

        val request = AddProductRequest(
            productName = currentState.name,
            productType = currentState.selectedProductType,
            price = currentState.price.toDouble(),
            tax = currentState.tax.toDouble(),
            imageFile = imageFile
        )

        try {
            repository.addProduct(request, isOnline)

            val successMessage = if (isOnline) {
                "Product added successfully!"
            } else {
                SyncScheduler.scheduleSyncJob(getApplication())
                "Offline: Product saved locally and will be synced later."
            }

            _events.send(AddProductEvent.Success(successMessage))
            _events.send(AddProductEvent.ShowNotification)

        } catch (e: Exception) {
            _events.send(AddProductEvent.Error("Submission failed: ${e.message}"))
        } finally {
            _uiState.update { it.copy(isLoading = false) }
            // Clean up temporary image file after submission if online
            if (isOnline) imageFile?.delete()
        }
    }

    // Placeholder function: IMPLEMENT THIS in a separate Utility class (e.g., FileUtils.kt)
    // This is required to convert the content Uri (from the image picker) to a physical File
    // path that Retrofit can upload or Room can save.
    private fun getFileFromUri(uri: Uri): File? {
        // Implementation requires ContentResolver and file copying logic.
        // For simplicity now, return null, but mark this as a critical implementation detail.
        return null
    }
}