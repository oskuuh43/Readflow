
package com.oskuuh43.readflow.data.repository

import android.content.Context
import com.oskuuh43.readflow.domain.Book
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// manages the metadata of books in the library
// Book information is stored in a JSON
class BookRepository(context: Context) {

    private val libraryFile = File(context.filesDir, "library.json")

    // Loads all saved books from the library JSON
    fun getBooks(): List<Book> {
        if (!libraryFile.exists()) {
            return emptyList()
        }

        val jsonArray = JSONArray(libraryFile.readText())
        val books = mutableListOf<Book>()

        for (index in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(index)

            books.add(
                Book(
                    id = item.getString("id"),
                    title = item.getString("title"),
                    author = item.optString("author", "Unknown author"),
                    progress = item.optDouble("progress", 0.0).toFloat(),
                    coverPath = item.optionalString("coverPath"),
                    filePath = item.optionalString("filePath"),
                    lastReadLocator = item.optionalString("lastReadLocator")
                )
            )
        }

        return books
    }

    fun addBook(book: Book) {
        val books = getBooks().toMutableList()
        books.add(book)
        saveBooks(books)
    }

    fun removeBook(bookId: String) {
        val books = getBooks().filterNot { it.id == bookId }
        saveBooks(books)
    }

    // Saves the updated reading position and progress for a book
    fun updateReadingPosition(
        bookId: String,
        locatorJson: String,
        progress: Float?
    ) {
        val books = getBooks().map { book ->
            if (book.id == bookId) {
                book.copy(
                    lastReadLocator = locatorJson,
                    progress = progress
                        ?.coerceIn(0f, 1f)
                        ?: book.progress
                )
            } else {
                book
            }
        }

        saveBooks(books)
    }

    private fun saveBooks(books: List<Book>) {
        val jsonArray = JSONArray()

        books.forEach { book ->
            val item = JSONObject().apply {
                put("id", book.id)
                put("title", book.title)
                put("author", book.author)
                put("progress", book.progress)
                put("coverPath", book.coverPath)
                put("filePath", book.filePath)
                put("lastReadLocator", book.lastReadLocator)
            }

            jsonArray.put(item)
        }

        libraryFile.writeText(jsonArray.toString(2))
    }

    private fun JSONObject.optionalString(key: String): String? {
        return if (isNull(key)) {
            null
        } else {
            optString(key).takeIf { it.isNotBlank() }
        }
    }
}
