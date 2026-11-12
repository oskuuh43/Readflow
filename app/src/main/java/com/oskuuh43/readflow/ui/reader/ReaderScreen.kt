
package com.oskuuh43.readflow.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.fragment.app.FragmentActivity
import androidx.fragment.compose.AndroidFragment
import androidx.lifecycle.ViewModelProvider
import androidx.compose.material3.Slider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.oskuuh43.readflow.data.reader.ReadiumPublicationOpener
import org.readium.r2.shared.publication.Link

private data class TocEntry(
    val link: Link,
    val depth: Int
)

private fun flattenTableOfContents(
    links: List<Link>,
    depth: Int = 0
): List<TocEntry> {
    val entries = mutableListOf<TocEntry>()

    links.forEach { link ->
        entries.add(TocEntry(link, depth))

        entries.addAll(
            flattenTableOfContents(
                links = link.children,
                depth = depth + 1
            )
        )
    }

    return entries
}

@Composable
fun ReaderScreen(
    bookTitle: String,
    filePath: String?,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val publicationOpener = remember(context) {
        ReadiumPublicationOpener(context)
    }

    val session = remember(context) {
        ViewModelProvider(
            context as FragmentActivity
        )[ReaderSessionViewModel::class.java]
    }

    val areControlsVisible = session.areControlsVisible

    var showContents by remember {
        mutableStateOf(false)
    }

    var showSettings by remember {
        mutableStateOf(false)
    }

    var fontMenuExpanded by remember {
        mutableStateOf(false)
    }

    var loadingStatus by remember(filePath) {
        mutableStateOf("Preparing to open EPUB...")
    }

    LaunchedEffect(filePath) {
        session.areControlsVisible = false
        session.publication = null

        if (filePath == null) {
            loadingStatus = "This book does not have an imported EPUB file."
            return@LaunchedEffect
        }

        loadingStatus = "Opening EPUB..."

        try {
            val publication = publicationOpener.openEpub(filePath)

            session.publication = publication
            loadingStatus = "EPUB opened successfully!"

        } catch (exception: Exception) {
            loadingStatus = exception.message ?: "Could not open EPUB."
        }
    }

    // Get the table of contents from the Readium publication.
    val publication = session.publication

    val tocEntries = remember(publication) {
        publication?.let {
            flattenTableOfContents(it.tableOfContents)
        } ?: emptyList()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // Top toolbar
            if (areControlsVisible ||
                loadingStatus != "EPUB opened successfully!"
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onBack) {
                        Text("Library")
                    }

                    Text(
                        text = bookTitle,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1
                    )

                    TextButton(
                        onClick = { showContents = true },
                        enabled = tocEntries.isNotEmpty()
                    ) {
                        Text("Contents")
                    }

                    TextButton(
                        onClick = { showSettings = true }
                    ) {
                        Text("Settings")
                    }
                }

                HorizontalDivider()
            }

            // EPUB reader
            if (loadingStatus == "EPUB opened successfully!") {

                AndroidFragment<EpubReaderFragment>(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

            } else {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Text(
                        text = loadingStatus,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Temporary bottom bar
            if (areControlsVisible &&
                loadingStatus == "EPUB opened successfully!"
            ) {
                HorizontalDivider()

                Text(
                    text = "Reading progress",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    // Table of contents dialog
    if (showContents) {
        Dialog(
            onDismissRequest = { showContents = false }
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Table of contents",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    HorizontalDivider()

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 500.dp)
                    ) {
                        items(tocEntries) { entry ->

                            TextButton(
                                onClick = {
                                    session.navigateToLink?.invoke(entry.link)
                                    showContents = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = (entry.depth * 16).dp
                                    )
                            ) {
                                Text(
                                    text = entry.link.title
                                        ?: "Untitled section",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    TextButton(
                        onClick = { showContents = false },
                        modifier = Modifier.align(
                            androidx.compose.ui.Alignment.End
                        )
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }

    // Reading settings dialog
    if (showSettings) {
        Dialog(
            onDismissRequest = { showSettings = false }
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Reading settings",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Font size",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 24.dp)
                    )

                    Text(
                        text = "${(session.fontSize * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Slider(
                        value = session.fontSize.toFloat(),
                        onValueChange = { newSize ->
                            session.fontSize = newSize.toDouble()
                            session.updateFontSize?.invoke(newSize.toDouble())
                        },
                        valueRange = 0.8f..2.0f
                    )

                    Text(
                        text = "Smaller",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "Larger",
                        style = MaterialTheme.typography.bodySmall
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    Text(
                        text = "Font family",
                        style = MaterialTheme.typography.titleMedium
                    )

                    TextButton(
                        onClick = { fontMenuExpanded = true }
                    ) {
                        Text(session.fontFamilyName)
                    }

                    DropdownMenu(
                        expanded = fontMenuExpanded,
                        onDismissRequest = { fontMenuExpanded = false }
                    ) {
                        val fontOptions = listOf(
                            "Default",
                            "Serif",
                            "Sans-serif",
                            "Monospace",
                            "Cursive",
                            "OpenDyslexic",
                            "AccessibleDfA",
                            "iA Writer Duospace"
                        )

                        fontOptions.forEach { font ->
                            DropdownMenuItem(
                                text = { Text(font) },
                                onClick = {
                                    session.fontFamilyName = font
                                    session.updateFontFamily?.invoke(font)
                                    fontMenuExpanded = false
                                }
                            )
                        }
                    }

                    TextButton(
                        onClick = { showSettings = false },
                        modifier = Modifier.align(
                            androidx.compose.ui.Alignment.End
                        )
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}
