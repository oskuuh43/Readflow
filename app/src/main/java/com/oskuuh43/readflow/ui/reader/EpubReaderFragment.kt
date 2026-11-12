package com.oskuuh43.readflow.ui.reader

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import org.readium.r2.shared.publication.Link
import org.readium.r2.navigator.epub.EpubPreferences
import org.readium.r2.navigator.preferences.FontFamily
import kotlinx.coroutines.launch

class EpubReaderFragment : Fragment(),
    EpubNavigatorFragment.Listener {

    override fun onCreate(savedInstanceState: Bundle?) {

        val session = ViewModelProvider(requireActivity())
            .get(ReaderSessionViewModel::class.java)

        val publication = session.publication
            ?: throw IllegalStateException(
                "No EPUB publication is available."
            )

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
                initialLocator = null,
                listener = this
            )

        super.onCreate(savedInstanceState)
    }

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

        session.navigateToLink = { link ->
            viewLifecycleOwner.lifecycleScope.launch {
                navigator.go(link)
            }
        }

        session.fontSize = navigator.settings.value.fontSize

        session.updateFontSize = { newFontSize ->

            session.epubPreferences =
                session.epubPreferences.copy(
                    fontSize = newFontSize
                )

            navigator.submitPreferences(
                session.epubPreferences
            )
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
        }

        navigator.addInputListener(object : InputListener {

            override fun onTap(event: TapEvent): Boolean {
                session.areControlsVisible =
                    !session.areControlsVisible

                return true
            }
        })
    }

    override fun onExternalLinkActivated(url: AbsoluteUrl) {
        // External link handling will be implemented later.
    }
}
