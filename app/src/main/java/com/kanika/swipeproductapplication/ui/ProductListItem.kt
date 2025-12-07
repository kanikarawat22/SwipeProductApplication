package com.kanika.swipeproductapplication.ui

// file: ProductListItem.kt

import com.kanika.swipeproductapplication.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import com.kanika.swipeproductapplication.data.local.ProductEntity

// NOTE: You must add a placeholder drawable resource (e.g., ic_product_placeholder.xml or .png)
// to your res/drawable folder and replace 'R.drawable.ic_product_placeholder' below.
// For now, let's assume R.drawable.ic_placeholder_product exists.

@Composable
fun ProductListItem(product: ProductEntity) {

    // Determine if we should use the URL or the placeholder
    val imageUrl = product.imageUrl.takeIf { !it.isNullOrBlank() }

    // Coil Painter Setup
    val painter = rememberAsyncImagePainter(model = imageUrl)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Product Image
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .aspectRatio(1f), // Enforce 1:1 aspect ratio
                contentAlignment = Alignment.Center
            ) {
                when (painter.state) {
                    is AsyncImagePainter.State.Loading -> {
                        CircularProgressIndicator(Modifier.size(32.dp))
                    }
                    is AsyncImagePainter.State.Error, is AsyncImagePainter.State.Empty -> {
                        // Default image if URL is empty or loading fails
                        Image(
                            painter = painterResource(id = R.drawable.ic_placeholder_product),
                            contentDescription = "Default Product Image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    is AsyncImagePainter.State.Success -> {
                        Image(
                            painter = painter,
                            contentDescription = "Product Image: ${product.productName}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 2. Product Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.productName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Type: ${product.productType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    Text(
                        text = "Price: $${String.format("%.2f", product.price)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Tax: ${String.format("%.1f", product.tax)}%",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}