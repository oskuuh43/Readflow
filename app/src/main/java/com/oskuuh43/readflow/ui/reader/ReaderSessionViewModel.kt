
package com.oskuuh43.readflow.ui.reader

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.readium.r2.shared.publication.Link
import org.readium.r2.shared.publication.Publication
import org.readium.r2.navigator.epub.EpubPreferences

class ReaderSessionViewModel : ViewModel() {

    var publication: Publication? = null

    var areControlsVisible by mutableStateOf(false)

    var navigateToLink: ((Link) -> Unit)? = null

    var fontSize by mutableStateOf(1.0)

    var updateFontSize: ((Double) -> Unit)? = null

    var fontFamilyName by mutableStateOf("Default")

    var updateFontFamily: ((String) -> Unit)? = null

    var epubPreferences = EpubPreferences()
}
