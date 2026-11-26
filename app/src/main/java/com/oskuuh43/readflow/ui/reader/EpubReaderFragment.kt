package com.oskuuh43.readflow.ui.reader

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.res.Configuration
import androidx.fragment.app.Fragment
import androidx.fragment.app.commitNow
import androidx.fragment.app.FragmentContainerView
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.oskuuh43.readflow.R
import org.readium.r2.navigator.epub.EpubDefaults
import org.readium.r2.navigator.epub.EpubNavigatorFactory
import org.readium.r2.navigator.epub.EpubNavigatorFragment
import org.readium.r2.navigator.input.InputListener
import org.readium.r2.navigator.input.TapEvent
import org.readium.r2.shared.util.AbsoluteUrl
import org.readium.r2.navigator.epub.EpubPreferences
import org.readium.r2.navigator.preferences.FontFamily
import org.readium.r2.navigator.preferences.Theme as ReadiumTheme
import org.readium.r2.navigator.preferences.Color as ReadiumColor
import org.readium.r2.shared.publication.Locator
import org.json.JSONObject
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.withContext
import com.oskuuh43.readflow.data.repository.BookRepository
import com.oskuuh43.readflow.data.preferences.ReadingPreferencesRepository

class EpubReaderFragment : Fragment(),
    EpubNavigatorFragment.Listener {

    override fun onCreate(savedInstanceState: Bundle?) {
        // retreive the shared reader session and currently opened publication

        val session = ViewModelProvider(requireActivity())
            .get(ReaderSessionViewModel::class.java)

        val publication = session.publication
            ?: throw IllegalStateException(
                "No EPUB publication is available."
            )

        val initialLocator = session.lastReadLocatorJson?.let { json ->
            runCatching {
                Locator.fromJSON(JSONObject(json))
            }.getOrNull()
        }

        // Configure Readium to display EPUB using continuous scrolling
        val navigatorFactory = EpubNavigatorFactory(
            publication = publication,
            configuration = EpubNavigatorFactory.Configuration(
                defaults = EpubDefaults(
                    scroll = true
                )
            )
        )

        childFragmentManager.fragmentFactory =
            navigatorFactory.createFragmentFactory(
                initialLocator = initialLocator,
                listener = this
            )

        super.onCreate(savedInstanceState)
    }

    // Create the container used to host Readiums EPUB navigator fragment
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val navigatorContainer =
            FragmentContainerView(requireContext()).apply {
                id = R.id.epub_navigator_container
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }

        if (savedInstanceState == null) {
            childFragmentManager.commitNow {
                add(
                    R.id.epub_navigator_container,
                    EpubNavigatorFragment::class.java,
                    Bundle(),
                    "readium_navigator"
                )
            }
        }

        return navigatorContainer
    }


    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val navigator = childFragmentManager
            .findFragmentByTag("readium_navigator")
                as? EpubNavigatorFragment
            ?: return

        val session = ViewModelProvider(requireActivity())
            .get(ReaderSessionViewModel::class.java)

        val repository = BookRepository(requireContext().applicationContext)
        val bookId = session.bookId

        val preferencesRepository = ReadingPreferencesRepository(
            requireContext().applicationContext
        )

        if (bookId != null) {
            viewLifecycleOwner.lifecycleScope.launch {
                navigator.currentLocator
                    .debounce(750)
                    .collect { locator ->

                        val locatorJson = locator.toJSON().toString()
                        val progress = locator.locations.totalProgression?.toFloat()

                        if (progress != null) {
                            session.readingProgress = progress.coerceIn(0f, 1f)
                        }

                        withContext(Dispatchers.IO) {
                            repository.updateReadingPosition(
                                bookId = bookId,
                                locatorJson = locatorJson,
                                progress = progress
                            )
                        }
                    }
            }
        }

        session.navigateToLink = { link ->
            viewLifecycleOwner.lifecycleScope.launch {
                navigator.go(link)
            }
        }


        // Convert the saved font family name to a Readium FontFamily.
        val savedFontFamily = when (session.readingPreferences.fontFamily) {
            "Serif" -> FontFamily.SERIF
            "Sans-serif" -> FontFamily.SANS_SERIF
            "Monospace" -> FontFamily.MONOSPACE
            "Cursive" -> FontFamily.CURSIVE
            "OpenDyslexic" -> FontFamily.OPEN_DYSLEXIC
            "AccessibleDfA" -> FontFamily.ACCESSIBLE_DFA
            "iA Writer Duospace" -> FontFamily.IA_WRITER_DUOSPACE
            else -> null
        }

        // Create the EPUB preferences using the saved settings.
        session.epubPreferences = EpubPreferences().copy(
            fontSize = session.readingPreferences.fontSize,
            fontFamily = savedFontFamily,
            lineHeight = session.readingPreferences.lineHeight,
            paragraphSpacing = session.readingPreferences.paragraphSpacing,
            publisherStyles = false
        )

        // Apply the preferences to the EPUB navigator.
        navigator.submitPreferences(session.epubPreferences)

        // Apply the selected reading theme to the EPUB.
        fun applyReadingTheme(themeName: String) {

            val isSystemDark =
                (resources.configuration.uiMode and
                        Configuration.UI_MODE_NIGHT_MASK) ==
                        Configuration.UI_MODE_NIGHT_YES

            val effectiveTheme = when (themeName) {
                "Dark" -> ReadiumTheme.DARK
                "Sepia" -> ReadiumTheme.SEPIA
                "Light" -> ReadiumTheme.LIGHT
                else -> {
                    if (isSystemDark) {
                        ReadiumTheme.DARK
                    } else {
                        ReadiumTheme.LIGHT
                    }
                }
            }

            val (backgroundColor, textColor) = when (effectiveTheme) {
                ReadiumTheme.DARK ->
                    0xFF121212.toInt() to 0xFFE6E1E5.toInt()

                ReadiumTheme.SEPIA ->
                    0xFFF4ECD8.toInt() to 0xFF433626.toInt()

                else ->
                    0xFFFFFBFE.toInt() to 0xFF1C1B1F.toInt()
            }

            session.epubPreferences =
                session.epubPreferences.copy(
                    theme = effectiveTheme,
                    backgroundColor = ReadiumColor(backgroundColor),
                    textColor = ReadiumColor(textColor),
                    publisherStyles = false
                )

            navigator.submitPreferences(session.epubPreferences)
        }

        // Apply the saved theme when opening the EPUB.
        applyReadingTheme(session.readingPreferences.theme)


        session.updateTheme = { selectedTheme ->

            applyReadingTheme(selectedTheme)

            requireActivity().lifecycleScope.launch {
                preferencesRepository.updateTheme(selectedTheme)
            }
        }


        session.updateFontSize = { newFontSize ->
            session.epubPreferences =
                session.epubPreferences.copy(
                    fontSize = newFontSize
                )

            navigator.submitPreferences(
                session.epubPreferences
            )

            requireActivity().lifecycleScope.launch {
                preferencesRepository.updateFontSize(newFontSize)
            }
        }


        session.updateFontFamily = { selectedFont ->
            val fontFamily = when (selectedFont) {
                "Serif" -> FontFamily.SERIF
                "Sans-serif" -> FontFamily.SANS_SERIF
                "Monospace" -> FontFamily.MONOSPACE
                "Cursive" -> FontFamily.CURSIVE
                "OpenDyslexic" -> FontFamily.OPEN_DYSLEXIC
                "AccessibleDfA" -> FontFamily.ACCESSIBLE_DFA
                "iA Writer Duospace" -> FontFamily.IA_WRITER_DUOSPACE
                else -> null
            }

            session.epubPreferences =
                session.epubPreferences.copy(
                    fontFamily = fontFamily
                )

            navigator.submitPreferences(
                session.epubPreferences
            )

            requireActivity().lifecycleScope.launch {
                preferencesRepository.updateFontFamily(selectedFont)
            }
        }


        session.updateLineHeight = { newLineHeight ->
            session.epubPreferences =
                session.epubPreferences.copy(
                    lineHeight = newLineHeight,
                    publisherStyles = false
                )

            navigator.submitPreferences(
                session.epubPreferences
            )

            requireActivity().lifecycleScope.launch {
                preferencesRepository.updateLineHeight(newLineHeight)
            }
        }


        session.updateParagraphSpacing = { newParagraphSpacing ->
            session.epubPreferences =
                session.epubPreferences.copy(
                    paragraphSpacing = newParagraphSpacing,
                    publisherStyles = false
                )

            navigator.submitPreferences(
                session.epubPreferences
            )

            requireActivity().lifecycleScope.launch {
                preferencesRepository.updateParagraphSpacing(newParagraphSpacing)
            }
        }



        navigator.addInputListener(object : InputListener {

            override fun onTap(event: TapEvent): Boolean {
                session.areControlsVisible =
                    !session.areControlsVisible

                return true
            }
        })
    }

    // Save the latest reading position when the reader Fragment stops.
    override fun onStop() {
        val navigator = childFragmentManager
            .findFragmentByTag("readium_navigator")
                as? EpubNavigatorFragment

        val session = ViewModelProvider(requireActivity())
            .get(ReaderSessionViewModel::class.java)

        val bookId = session.bookId
        val locator = navigator?.currentLocator?.value

        if (bookId != null && locator != null) {
            val repository = BookRepository(requireContext().applicationContext)

            val locatorJson = locator.toJSON().toString()
            val progress = locator.locations.totalProgression?.toFloat()

            lifecycleScope.launch(Dispatchers.IO) {
                repository.updateReadingPosition(
                    bookId = bookId,
                    locatorJson = locatorJson,
                    progress = progress
                )
            }
        }

        super.onStop()
    }

    override fun onExternalLinkActivated(url: AbsoluteUrl) {
        // External link handling will be implemented later.
    }
}
