
package com.oskuuh43.readflow.data.storage

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException
import java.util.UUID

class BookStorage(private val context: Context) {

    private val booksDirectory = File(context.filesDir, "books")

    /**
     * Copies a selected EPUB into Readflow's private storage.
     *
     * Returns the saved file if successful.
     */
    fun importEpub(sourceUri: Uri, originalFileName: String): File {
        if (!booksDirectory.exists() && !booksDirectory.mkdirs()) {
            throw IOException("Could not create the books directory.")
        }

        val safeExtension = if (
            originalFileName.endsWith(".epub", ignoreCase = true)
        ) {
            ".epub"
        } else {
            throw IOException("Only EPUB files are supported right now.")
        }

        val destination = File(
            booksDirectory,
            "${UUID.randomUUID()}$safeExtension"
        )

        try {
            val inputStream = context.contentResolver.openInputStream(sourceUri)
                ?: throw IOException("Could not open the selected EPUB.")

            inputStream.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            return destination
        } catch (exception: Exception) {
            destination.delete()
            throw IOException("Failed to copy the EPUB into Readflow.", exception)
        }
    }
}
