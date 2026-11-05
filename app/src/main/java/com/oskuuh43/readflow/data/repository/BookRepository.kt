
package com.oskuuh43.readflow.data.repository

import android.content.Context
import com.oskuuh43.readflow.domain.Book
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class BookRepository(context: Context) {

    private val libraryFile = File(context.filesDir, "library.json")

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
                    filePath = item.optionalString("filePath")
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
