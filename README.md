Swipe Product ApplicationAuthor: Kanika Rawat 
Date: 07.12.25
1. Introduction
This assignment implements a two-screen Android application for managing products, featuring a Product Listing screen and an Add Product screen (implemented as a BottomSheet). 
The application adheres to modern Android best practices, including a robust MVVM architecture and comprehensive offline synchronization capabilities.

2. Requirements and Technologies

2.1 Core Technologies UsedLanguage: Kotlin
UI Toolkit: Jetpack Compose (Modern and declarative UI)
Architecture: MVVM (Model-View-ViewModel)
Data Persistence: Room (For local caching and offline queue)
Networking: Retrofit and OkHttp (For REST API calls)
Dependency Injection: KOIN (For managing dependencies like the Repository and ViewModels)
Concurrency: Kotlin Coroutines and StateFlow
Background Processing: WorkManager (For offline synchronization)
Image Loading: Coil (For asynchronous image handling)

2.2 API Endpoints
Feature,Method,Endpoint,Body Type
Get Products,GET,https://app.getswipe.in/api/public/get,N/A
Add Product,POST,https://app.getswipe.in/api/public/add,form-data


3. Build and Run Instructions
3.1 Prerequisites
   1.Android Studio: Arctic Fox 2020.3.1 or newer. 
   2.JDK: Java Development Kit 11 or higher. 
   3.Physical Device/Emulator: Android API 23 (Marshmallow) or higher.

3.2 Setup Steps
1. Clone/Download: Download or clone the project repository. 
2. Open in Android Studio: Open the root directory of the project in Android Studio. 
3. Sync Gradle: Android Studio should automatically prompt you to sync Gradle dependencies. If not, click the "Sync Project with Gradle Files" button (elephant icon). 
4. Internet Permission: The application requires the INTERNET permission for both API calls and WorkManager constraints. This is defined in AndroidManifest.xml. 
5. Build and Run: Select an emulator or connected device and click the Run button (green arrow) to deploy the application.


4. Architectural Overview
   The application strictly adheres to the MVVM architecture with a Repository layer, promoting separation of concerns and testability.

5. 4.1 Data Flow
1. UI (Composables): Observes the StateFlow emitted by the ViewModel and handles user input (View). 
2. ViewModel: Holds and manages the UI state (ProductListState/AddProductUiState). It launches coroutines to interact with the Repository. 
3. Repository: The Single Source of Truth. It decides whether to fetch data from the remote API (SwipeApiService) or the local database (Room DAOs). It handles all data mapping and caching.

4.2 Dependency Injection (KOIN)
KOIN is used to manage and provide instances of classes throughout the application. Key components injected are:
1. ViewModel instances (ProductListViewModel, AddProductViewModel). 
2. Repository instances (ProductRepository). 
3. Room database instances (AppDatabase, DAOs). 
4. Retrofit service instances (SwipeApiService). 
5. WorkManager is integrated with Koin using a custom WorkerFactory to inject the ProductRepository into the PendingProductWorker.


5. Implementation Details and Features
5.1 Product Listing Screen (Screen 1)
UI: Implemented using LazyColumn for efficient list rendering in Compose.
Searching: Handled by combining the searchQuery StateFlow with the main product data flow. Filtering is done live in the ViewModel, ensuring instant search results.
Image Handling: Uses Coil with the following logic:
Loads image from product.imageUrl.
Displays a CircularProgressIndicator while loading.
Falls back to a default placeholder image if the URL is empty or the image fails to load.

5.2 Add Product Screen (Screen 2)
UI: Implemented as a ModalBottomSheet for a focused user experience.
Validation: All required fields (Name, Type, Price, Tax) are validated within the AddProductViewModel before submission. Validation errors are immediately reflected in the UI using isError flags.
Feedback: Successful or failed submissions trigger a one-time event (Channel/Flow), which displays:
A dismissible AlertDialog with the result message.
A system Notification confirming the sync status.

5.3 Offline Synchronization (Task 2)
This system ensures product additions are never lost, even without a network connection.
Network Check: The AddProductViewModel checks network connectivity using ConnectivityManager.
Offline Save: If the network is unavailable, the ProductRepository saves the product data (including the local path of any selected image via FileUtils) into a dedicated PendingProductDao (a Room table).
Sync Scheduling: The SyncScheduler immediately queues a OneTimeWorkRequest for the PendingProductWorker with a Network Constraint (NetworkType.CONNECTED).

Worker Execution:
When the device regains connectivity, the PendingProductWorker executes.
It retrieves all pending products from the Room database.
It calls repository.syncProduct() for each item, which handles the Retrofit POST and deletes the item (and its local image file) upon success.
If any item fails (e.g., API server error), the worker returns Result.retry(), ensuring the remaining failed jobs are re-attempted later.
