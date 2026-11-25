
package com.oskuuh43.readflow.data.storage

import android.content.Context
import android.net.Uri
import android.graphics.Bitmap
import java.io.File
import java.io.IOException
import java.util.UUID

class BookStorage(private val context: Context) {

    private val booksDirectory = File(context.filesDir, "books")

    private val coversDirectory = File(context.filesDir, "covers")


     // Copies a selected EPUB into Readflows private storage.
     // Returns the saved file if successful.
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


    // Deletes an imported EPUB and its associated cover image.
    fun deleteBook(
        filePath: String?,
        coverPath: String?
    ) {
        if (filePath != null) {
            val bookFile = File(filePath)

            if (bookFile.exists()) {
                bookFile.delete()
            }
        }

        if (coverPath != null) {
            val coverFile = File(coverPath)

            if (coverFile.exists()) {
                coverFile.delete()
            }
        }
    }


    // Saves an EPUB cover image into Readflow's private storage.
    // Returns the saved image file.
    fun saveCover(bitmap: Bitmap, bookId: String): File {
        if (!coversDirectory.exists() && !coversDirectory.mkdirs()) {
            throw IOException("Could not create the covers directory.")
        }

        val destination = File(coversDirectory, "$bookId.jpg")

        try {
            destination.outputStream().use { output ->
                val success = bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    90,
                    output
                )

                if (!success) {
                    throw IOException("Could not save the cover image.")
                }
            }

            return destination
        } catch (exception: Exception) {
            destination.delete()
            throw IOException("Failed to save the EPUB cover.", exception)
        }
    }
}
