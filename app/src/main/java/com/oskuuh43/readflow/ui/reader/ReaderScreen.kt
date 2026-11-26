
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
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
import com.oskuuh43.readflow.data.preferences.ReadingPreferencesRepository
import org.readium.r2.shared.publication.Link
import kotlinx.coroutines.flow.first

// Represents a table-of-contents entry
private data class TocEntry(
    val link: Link,
    val depth: Int
)

// Converts a nested EPUB table of contents into a flat list for display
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

// Provides the EPUB reading interface, including the toolbar, table of contents, reading settings and progress indicator.
@Composable
fun ReaderScreen(
    bookTitle: String,
    filePath: String?,
    bookId: String,
    lastReadLocator: String?,
    initialProgress: Float,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val publicationOpener = remember(context) {
        ReadiumPublicationOpener(context)
    }

    val readingPreferencesRepository = remember(context) {
        ReadingPreferencesRepository(context)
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

    var themeMenuExpanded by remember {
        mutableStateOf(false)
    }

    var selectedTheme by remember {
        mutableStateOf("System")
    }

    val coroutineScope = rememberCoroutineScope()

    var loadingStatus by remember(filePath) {
        mutableStateOf("Preparing to open EPUB...")
    }

    // Initialize the reader session, load preferences and open the selected EPUB
    LaunchedEffect(bookId, filePath, lastReadLocator) {
        session.bookId = bookId
        session.lastReadLocatorJson = lastReadLocator
        session.areControlsVisible = false
        session.publication = null
        session.readingProgress = initialProgress.coerceIn(0f, 1f)

        if (filePath == null) {
            loadingStatus = "This book does not have an imported EPUB file."
            return@LaunchedEffect
        }

        loadingStatus = "Opening EPUB..."

        // Load saved reading preferences.
        val savedPreferences = readingPreferencesRepository.preferences.first()

        session.readingPreferences = savedPreferences

        // Update the settings UI values
        session.fontSize = savedPreferences.fontSize
        session.fontFamilyName = savedPreferences.fontFamily
        session.lineHeight = savedPreferences.lineHeight
        session.paragraphSpacing = savedPreferences.paragraphSpacing
        selectedTheme = savedPreferences.theme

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
                        .windowInsetsPadding(WindowInsets.statusBars)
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

            // Reading progress bar
            if (areControlsVisible &&
                loadingStatus == "EPUB opened successfully!"
            ) {
                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Reading progress",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "${(session.readingProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    LinearProgressIndicator(
                        progress = {
                            session.readingProgress.coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Smaller",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "Larger",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    Text(
                        text = "Line height",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "%.1f×".format(session.lineHeight),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Slider(
                        value = session.lineHeight.toFloat(),
                        onValueChange = { newLineHeight ->
                            session.lineHeight = newLineHeight.toDouble()
                            session.updateLineHeight?.invoke(newLineHeight.toDouble())
                        },
                        valueRange = 1.0f..2.0f,
                        steps = 9
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Compact",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "Spacious",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    Text(
                        text = "Paragraph spacing",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "%.1f".format(session.paragraphSpacing),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Slider(
                        value = session.paragraphSpacing.toFloat(),
                        onValueChange = { newSpacing ->
                            session.paragraphSpacing = newSpacing.toDouble()
                            session.updateParagraphSpacing?.invoke(newSpacing.toDouble())
                        },
                        valueRange = 0.0f..2.0f,
                        steps = 19
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Compact",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "Spacious",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }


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

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    Text(
                        text = "Theme",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Box {
                        TextButton(
                            onClick = { themeMenuExpanded = true }
                        ) {
                            Text(selectedTheme)
                        }

                        DropdownMenu(
                            expanded = themeMenuExpanded,
                            onDismissRequest = { themeMenuExpanded = false }
                        ) {
                            val themeOptions = listOf(
                                "System",
                                "Light",
                                "Dark",
                                "Sepia"
                            )

                            themeOptions.forEach { theme ->
                                DropdownMenuItem(
                                    text = { Text(theme) },
                                    onClick = {
                                        selectedTheme = theme
                                        themeMenuExpanded = false

                                        session.updateTheme?.invoke(theme)
                                    }
                                )
                            }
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
