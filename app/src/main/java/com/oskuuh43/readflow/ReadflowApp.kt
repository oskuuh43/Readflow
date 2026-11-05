package com.oskuuh43.readflow

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.oskuuh43.readflow.domain.Book
import com.oskuuh43.readflow.ui.library.LibraryScreen
import com.oskuuh43.readflow.ui.reader.ReaderScreen

@Composable
fun ReadflowApp() {
    var selectedBook by remember { mutableStateOf<Book?>(null) }

    MaterialTheme {
        Surface(
            modifier = Modifier,
            color = MaterialTheme.colorScheme.background
        ) {
            val book = selectedBook

            if (book == null) {
                LibraryScreen(
                    onBookClick = { selectedBook = it }
                )
            } else {
                ReaderScreen(
                    bookTitle = book.title,
                    filePath = book.filePath,
                    onBack = { selectedBook = null }
                )
            }
        }
    }
}