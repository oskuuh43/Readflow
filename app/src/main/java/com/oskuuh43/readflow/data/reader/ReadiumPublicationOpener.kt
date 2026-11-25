package com.oskuuh43.readflow.data.reader

import android.content.Context
import android.graphics.Bitmap
import android.util.Size
import org.readium.r2.shared.publication.Publication
import org.readium.r2.shared.util.toUrl
import org.readium.r2.streamer.PublicationOpener
import org.readium.r2.streamer.parser.DefaultPublicationParser
import org.readium.r2.shared.util.http.DefaultHttpClient
import org.readium.r2.shared.util.asset.AssetRetriever
import org.readium.r2.shared.util.getOrElse
import org.readium.r2.shared.publication.services.coverFitting
import java.io.File

// Handles opening of EPUB files and cover image extraction
class ReadiumPublicationOpener(context: Context) {

    private val httpClient = DefaultHttpClient()

    private val assetRetriever = AssetRetriever(
        contentResolver = context.contentResolver,
        httpClient = httpClient
    )

    private val publicationOpener = PublicationOpener(
        publicationParser = DefaultPublicationParser(
            context = context,
            httpClient = httpClient,
            assetRetriever = assetRetriever,
            pdfFactory = null
        )
    )

    // opens and parses an EPUB file, returning a Readium Publication
    suspend fun openEpub(filePath: String): Publication {
        val file = File(filePath)

        require(file.exists()) {
            "The EPUB file could not be found."
        }

        val asset = assetRetriever.retrieve(file.toUrl())
            .getOrElse { error ->
                throw Exception("Could not read the EPUB file. $error")
            }

        return publicationOpener.open(
            asset,
            allowUserInteraction = false
        ).getOrElse { error ->
            throw Exception("Could not open this EPUB publication. $error")
        }
    }

    // Extracts the cover image from an EPUB and closes the temporary publication
    suspend fun extractCover(filePath: String): Bitmap? {
        val publication = openEpub(filePath)

        return try {
            publication.coverFitting(
                Size(600, 900)
            )
        } finally {
            publication.close()
        }
    }


}
