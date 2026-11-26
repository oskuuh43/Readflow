
package com.oskuuh43.readflow.ui.reader

import com.oskuuh43.readflow.data.preferences.ReadingPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.readium.r2.shared.publication.Link
import org.readium.r2.shared.publication.Publication
import org.readium.r2.navigator.epub.EpubPreferences

// Shared reader state between ReaderScreen and EpubReaderFragment
class ReaderSessionViewModel : ViewModel() {

    var publication: Publication? = null

    var areControlsVisible by mutableStateOf(false)

    var navigateToLink: ((Link) -> Unit)? = null

    var fontSize by mutableStateOf(1.0)

    var updateFontSize: ((Double) -> Unit)? = null

    var fontFamilyName by mutableStateOf("Default")

    var updateFontFamily: ((String) -> Unit)? = null

    var lineHeight by mutableStateOf(1.2)

    var updateLineHeight: ((Double) -> Unit)? = null

    var paragraphSpacing by mutableStateOf(1.0)

    var updateParagraphSpacing: ((Double) -> Unit)? = null

    var updateTheme: ((String) -> Unit)? = null

    var epubPreferences = EpubPreferences()

    var bookId: String? = null


    var readingPreferences by mutableStateOf(ReadingPreferences())

    var lastReadLocatorJson: String? = null

    var readingProgress by mutableStateOf(0f)
}
