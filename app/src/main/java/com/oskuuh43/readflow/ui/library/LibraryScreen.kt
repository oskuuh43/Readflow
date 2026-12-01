
package com.oskuuh43.readflow.ui.library

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import android.graphics.BitmapFactory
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.CardDefaults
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
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.produceState
import com.oskuuh43.readflow.data.repository.BookRepository
import com.oskuuh43.readflow.data.storage.BookStorage
import com.oskuuh43.readflow.domain.Book
import com.oskuuh43.readflow.data.reader.ReadiumPublicationOpener
import java.util.UUID
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LibraryScreen(
    onBookClick: (Book) -> Unit
) {
    // Access the application context and initialize the library repository
    val context = LocalContext.current
    val repository = remember { BookRepository(context) }
    val coroutineScope = rememberCoroutineScope()

    var importedBooks by remember { mutableStateOf(emptyList<Book>()) }
    var bookToRemove by remember { mutableStateOf<Book?>(null) }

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

    // Open Androids document picker and import the selected EPUB files.
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { selectedFiles ->
        if (selectedFiles.isNotEmpty()) {
            coroutineScope.launch {
                val result = withContext(Dispatchers.IO) {
                    importSelectedFiles(context, repository, selectedFiles)
                }

                importedBooks = withContext(Dispatchers.IO) {
                    repository.getBooks()
                }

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
            .windowInsetsPadding(WindowInsets.safeDrawing)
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
                    onClick = { onBookClick(book) },
                    onRemoveClick = { bookToRemove = book }
                )
            }
        }
    }

    // Remove book confirmation dialog
    if (bookToRemove != null) {
        val book = bookToRemove!!

        AlertDialog(
            onDismissRequest = {
                bookToRemove = null
            },
            title = {
                Text("Remove book?")
            },
            text = {
                Text(
                    "Are you sure you want to remove \"${book.title}\" " +
                            "from your library? The imported book file and its cover will also be deleted."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            withContext(Dispatchers.IO) {
                                BookStorage(context).deleteBook(
                                    book.filePath,
                                    book.coverPath
                                )

                                repository.removeBook(book.id)
                            }

                            importedBooks = withContext(Dispatchers.IO) {
                                repository.getBooks()
                            }

                            bookToRemove = null

                            Toast.makeText(
                                context,
                                "Book removed from library.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) {
                    Text(
                        "Remove",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        bookToRemove = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Imports selected EPUB files into the app
// Copies each file into local storage, attempts to extract cover and add its metadata to the library
// returns summary of the imports (Failed and successful imports)
private suspend fun importSelectedFiles(
    context: Context,
    repository: BookRepository,
    selectedFiles: List<Uri>
): String {
    val storage = BookStorage(context)
    val publicationOpener = ReadiumPublicationOpener(context)

    var importedCount = 0
    var coversFound = 0
    val errors = mutableListOf<String>()

    for (uri in selectedFiles) {
        var savedFile: File? = null

        try {
            val fileName = getFileName(context, uri)

            if (!fileName.endsWith(".epub", ignoreCase = true)) {
                errors.add("$fileName: not an EPUB file")
                continue
            }

            savedFile = storage.importEpub(uri, fileName)

            val bookId = UUID.randomUUID().toString()
            val title = fileName.substringBeforeLast(".")

            val bookInfo = try {
                publicationOpener.extractBookInfo(
                    savedFile.absolutePath
                )
            } catch (exception: Exception) {
                null
            }

            val author = bookInfo?.author ?: "Unknown author"

            val coverPath = try {
                bookInfo?.cover?.let {
                    storage.saveCover(it, bookId).absolutePath
                }
            } catch (exception: Exception) {
                null
            }

            val book = Book(
                id = bookId,
                title = title,
                author = author,
                filePath = savedFile.absolutePath,
                coverPath = coverPath
            )

            repository.addBook(book)

            importedCount++

            if (coverPath != null) {
                coversFound++
            }

        } catch (exception: Exception) {
            savedFile?.delete()
            errors.add(exception.message ?: "Unknown error")
        }
    }

    return when {
        importedCount > 0 && errors.isEmpty() ->
            "Imported $importedCount EPUB file(s). Found $coversFound cover(s)."

        importedCount > 0 ->
            "Imported $importedCount EPUB file(s); $coversFound cover(s) found; ${errors.size} failed."

        else ->
            "Import failed: ${errors.firstOrNull() ?: "No files imported."}"
    }
}

// Fetches the original filename of a selected document URI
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

// displays a saved bookcover or placeholder if cover is unavailable
@Composable
private fun BookCover(
    coverPath: String?,
    modifier: Modifier = Modifier
) {
    val coverBitmap = produceState<ImageBitmap?>(
        initialValue = null,
        key1 = coverPath
    ) {
        value = withContext(Dispatchers.IO) {
            coverPath?.let { path ->
                val file = File(path)

                if (file.exists()) {
                    BitmapFactory.decodeFile(path)?.asImageBitmap()
                } else {
                    null
                }
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (coverBitmap.value != null) {
            Image(
                bitmap = coverBitmap.value!!,
                contentDescription = "Book cover",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = "READFLOW",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

// Displays book cover, book info, reading progress and available actions
@Composable
private fun BookCard(
    book: Book,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit
) {

    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCover(
                coverPath = book.coverPath,
                modifier = Modifier
                    .width(88.dp)
                    .height(128.dp)
            )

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

            Box {
                IconButton(
                    onClick = {
                        menuExpanded = true
                    }
                ) {
                    Text(
                        text = "⋮",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Remove book",
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onRemoveClick()
                        }
                    )
                }
            }
        }
    }
}
