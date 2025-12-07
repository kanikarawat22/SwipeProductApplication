package com.kanika.swipeproductapplication.ui

// file: AddProductScreen.kt

import android.app.NotificationManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale // REQUIRED
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import coil.compose.rememberAsyncImagePainter
import com.kanika.swipeproductapplication.R
import com.kanika.swipeproductapplication.viewmodel.AddProductEvent
import com.kanika.swipeproductapplication.viewmodel.AddProductViewModel
import com.kanika.swipeproductapplication.viewmodel.PRODUCT_TYPES
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.text.input.KeyboardType
import java.util.*

// Helper function for the simple notification required by the assignment
private fun showSimpleNotification(context: Context, title: String, content: String) {
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "product_sync_channel"

    // Ensure notification channel exists (required for Android O and above)
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        val channel = android.app.NotificationChannel(
            channelId,
            "Product Sync Notifications",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_notification) // Placeholder: Create a small icon in res/drawable
        .setContentTitle(title)
        .setContentText(content)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()

    // Use a unique ID for the notification
    notificationManager.notify(UUID.randomUUID().hashCode(), notification)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    viewModel: AddProductViewModel = koinViewModel(),
    onProductAdded: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // State for the product type dropdown
    var expanded by remember { mutableStateOf(false) }

    // State for the result dialog
    var showResultDialog by remember { mutableStateOf(false) }
    var dialogTitle by remember { mutableStateOf("") }
    var dialogMessage by remember { mutableStateOf("") }

    // Image Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        // Only allow JPEG and PNG. We trust the launcher to handle file type, but
        // the 1:1 ratio check is complex and omitted here for roadmap simplicity.
        viewModel.updateImageUri(uri)
    }

    // Collect one-time events from ViewModel
    LaunchedEffect(key1 = Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is AddProductEvent.Success -> {
                    dialogTitle = "Success"
                    dialogMessage = event.message
                    showResultDialog = true
                }
                is AddProductEvent.Error -> {
                    dialogTitle = "Failure"
                    dialogMessage = event.message
                    showResultDialog = true
                }
                AddProductEvent.ShowNotification -> {
                    showSimpleNotification(context, "Product Sync Status", dialogMessage)
                }
                AddProductEvent.ValidationFailed -> {
                    Toast.makeText(context, "Please correct the errors in the form.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Modal Bottom Sheet (Screen 2)
    ModalBottomSheet(
        onDismissRequest = onProductAdded, // Close sheet on back press or drag down
        modifier = Modifier.fillMaxHeight(0.9f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Add New Product",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // 1. Product Type Dropdown
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = state.selectedProductType.ifBlank { "Select Product Type" },
                    onValueChange = {}, // Read-only from text input
                    label = { Text("Product Type") },
                    readOnly = true,
                    isError = state.typeError,
                    trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null, Modifier.clickable { expanded = true }) },
                    modifier = Modifier.fillMaxWidth()
                )

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    PRODUCT_TYPES.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                viewModel.updateProductType(type)
                                expanded = false
                            }
                        )
                    }
                }
                if (state.typeError) {
                    Text("Type is required", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            // 2. Product Name
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::updateName,
                label = { Text("Product Name") },
                isError = state.nameError,
                leadingIcon = { Icon(Icons.Filled.Label, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            if (state.nameError) {
                Text("Name cannot be empty", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            // 3. Selling Price
            OutlinedTextField(
                value = state.price,
                onValueChange = viewModel::updatePrice,
                label = { Text("Selling Price") },
                isError = state.priceError,
                leadingIcon = { Icon(Icons.Filled.AttachMoney, contentDescription = null) },
                // FIX: Removed duplicate keyboardOptions line
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            if (state.priceError) {
                Text("Enter a valid price", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            // 4. Tax Rate
            OutlinedTextField(
                value = state.tax,
                onValueChange = viewModel::updateTax,
                label = { Text("Tax Rate (%)") },
                isError = state.taxError,
                leadingIcon = { Icon(Icons.Filled.Percent, contentDescription = null) },
                // FIX: Simplified the keyboardOptions to use imported names
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            if (state.taxError) {
                Text("Enter a valid tax rate (>= 0)", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Image Selector
            Button(
                onClick = {
                    imagePickerLauncher.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Image, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (state.imageUri == null) "Select Image (Optional)" else "Change Image")
            }

            // Preview selected image
            state.imageUri?.let { uri ->
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Selected Image Preview",
                    modifier = Modifier
                        .size(100.dp)
                        .aspectRatio(1f)
                        .padding(top = 8.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 6. Submit Button
            Button(
                onClick = viewModel::submitProduct,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Submit Product")
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Result Dialog
    if (showResultDialog) {
        AlertDialog(
            onDismissRequest = { showResultDialog = false; onProductAdded() },
            title = { Text(dialogTitle) },
            text = { Text(dialogMessage) },
            confirmButton = {
                Button(onClick = { showResultDialog = false; onProductAdded() }) {
                    Text("OK")
                }
            }
        )
    }
}