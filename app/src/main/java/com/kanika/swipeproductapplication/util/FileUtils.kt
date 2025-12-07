package com.kanika.swipeproductapplication.util
// file: FileUtils.kt (Highly Recommended for Image/Offline Functionality)


import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

/**
 * Utility class for handling file operations, especially converting a content URI to a local File.
 */
object FileUtils {

    /**
     * Copies data from a content URI to a temporary local file.
     * Required for both Retrofit (needs a File) and offline sync (needs a path).
     */
    fun getTempFileFromUri(context: Context, uri: Uri): File? {
        val contentResolver = context.contentResolver
        val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}.temp")

        try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            inputStream?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            return tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}