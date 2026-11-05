package com.oskuuh43.readflow.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import androidx.fragment.app.FragmentActivity
import androidx.fragment.compose.AndroidFragment
import androidx.lifecycle.ViewModelProvider
import com.oskuuh43.readflow.data.reader.ReadiumPublicationOpener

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

    var loadingStatus by remember(filePath) {
        mutableStateOf("Preparing to open EPUB...")
    }

    LaunchedEffect(filePath) {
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

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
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

                Button(onClick = {}) {
                    Text("Settings")
                }
            }

            HorizontalDivider()

            if (loadingStatus == "EPUB opened successfully!") {

                AndroidFragment<EpubReaderFragment>(
                    modifier = Modifier.fillMaxSize()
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
        }
    }
}
