
package com.oskuuh43.readflow.ui.library

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.oskuuh43.readflow.data.repository.BookRepository
import com.oskuuh43.readflow.data.storage.BookStorage
import com.oskuuh43.readflow.domain.Book
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LibraryScreen(
    onBookClick: (Book) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { BookRepository(context) }
    val coroutineScope = rememberCoroutineScope()

    var importedBooks by remember { mutableStateOf(emptyList<Book>()) }

    fun refreshBooks() {
        coroutineScope.launch {
            importedBooks = withContext(Dispatchers.IO) {
                repository.getBooks()
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshBooks()
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { selectedFiles ->
        if (selectedFiles.isNotEmpty()) {
            coroutineScope.launch {
                val result = withContext(Dispatchers.IO) {
                    importSelectedFiles(context, repository, selectedFiles)
                }

                importedBooks = repository.getBooks()

                Toast.makeText(
                    context,
                    result,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val books = importedBooks

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Readflow",
            style = MaterialTheme.typography.headlineLarge
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Your library",
                style = MaterialTheme.typography.titleMedium
            )

            Button(
                onClick = {
                    filePicker.launch(arrayOf("application/epub+zip"))
                }
            ) {
                Text("Import")
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(books, key = { it.id }) { book ->
                BookCard(
                    book = book,
                    onClick = { onBookClick(book) }
                )
            }
        }
    }
}

private fun importSelectedFiles(
    context: Context,
    repository: BookRepository,
    selectedFiles: List<Uri>
): String {
    val storage = BookStorage(context)
    var importedCount = 0
    val errors = mutableListOf<String>()

    for (uri in selectedFiles) {
        try {
            val fileName = getFileName(context, uri)

            if (!fileName.endsWith(".epub", ignoreCase = true)) {
                errors.add("$fileName: not an EPUB file")
                continue
            }

            val savedFile = storage.importEpub(uri, fileName)

            val title = fileName.substringBeforeLast(".")
            val book = Book(
                id = UUID.randomUUID().toString(),
                title = title,
                filePath = savedFile.absolutePath
            )

            repository.addBook(book)
            importedCount++
        } catch (exception: Exception) {
            errors.add(exception.message ?: "Unknown error")
        }
    }

    return when {
        importedCount > 0 && errors.isEmpty() ->
            "Imported $importedCount EPUB file(s) into your library."
        importedCount > 0 ->
            "Imported $importedCount EPUB file(s); ${errors.size} failed."
        else ->
            "Import failed: ${errors.firstOrNull() ?: "No files imported."}"
    }
}

private fun getFileName(
    context: Context,
    uri: Uri
): String {
    var fileName: String? = null

    context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0) {
                fileName = cursor.getString(nameIndex)
            }
        }
    }

    return fileName ?: uri.lastPathSegment ?: "Unknown.epub"
}

@Composable
private fun BookCard(
    book: Book,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(88.dp)
                    .height(128.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "READFLOW",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = book.author,
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodyMedium
                )

                Column(
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Progress",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "${(book.progress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    LinearProgressIndicator(
                        progress = { book.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }
        }
    }
}
