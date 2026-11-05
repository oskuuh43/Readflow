package com.oskuuh43.readflow.ui.reader

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.commitNow
import androidx.fragment.app.FragmentContainerView
import androidx.lifecycle.ViewModelProvider
import com.oskuuh43.readflow.R
import org.readium.r2.navigator.epub.EpubDefaults
import org.readium.r2.navigator.epub.EpubNavigatorFactory
import org.readium.r2.navigator.epub.EpubNavigatorFragment
import org.readium.r2.shared.util.AbsoluteUrl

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

    override fun onExternalLinkActivated(url: AbsoluteUrl) {
        // External link handling will be implemented later.
    }
}
