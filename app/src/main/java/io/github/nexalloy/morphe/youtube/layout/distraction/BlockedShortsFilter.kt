package io.github.nexalloy.morphe.youtube.layout.distraction

import app.morphe.extension.shared.ByteTrieSearch
import app.morphe.extension.shared.innertube.GuideResponseOuterClass.NavigationEndpoint
import app.morphe.extension.shared.patches.components.BufferAsciiStrings
import app.morphe.extension.shared.patches.components.ContextInterface
import app.morphe.extension.shared.patches.components.Filter
import app.morphe.extension.shared.patches.components.StringFilterGroup
import app.morphe.extension.youtube.innertube.ElementTexts.ViewModelHolder
import com.google.protobuf.CodedOutputStream
import com.google.protobuf.WireFormat

internal class BlockedShortsFilter : Filter() {
    private val videoCard = StringFilterGroup(
        null, "compact_video.e", "video_lockup_with_attachment.e", "video_card.e", "lockup.e"
    )
    private val shortsMarkers = ByteTrieSearch(
        *(ByteTrieSearch.convertStringsToBytes("/oardefault.jpg", "/oar1.jpg", "/oar2.jpg", "/oar3.jpg") +
            arrayOf(
                lengthDelimitedTag(NavigationEndpoint.REELWATCHENDPOINT_FIELD_NUMBER),
                lengthDelimitedTag(ViewModelHolder.SHORTSLOCKUPVIEWMODEL_FIELD_NUMBER)
            ))
    )

    init {
        addIdentifierCallbacks(StringFilterGroup(
            null, "shorts_shelf", "inline_shorts", "shorts_grid", "shorts_video_cell", "shorts_pivot_item"
        ))
        addPathCallbacks(
            StringFilterGroup(null, "reel_carousel.e", "shorts_shelf.e", "shorts_grid.e", "shorts_video_cell.e"),
            videoCard
        )
    }

    override fun isFiltered(
        context: ContextInterface,
        identifier: String,
        accessibility: String,
        path: CharSequence,
        buffer: ByteArray,
        asciiStrings: BufferAsciiStrings,
        matchedGroup: StringFilterGroup,
        contentType: FilterContentType,
        contentIndex: Int,
    ): Boolean {
        if (matchedGroup !== videoCard) return true
        val cardEnd = path.indexOf(".e", contentIndex) + 2
        return path.indexOf(".e", cardEnd) == -1 && shortsMarkers.matches(buffer)
    }

    private fun lengthDelimitedTag(field: Int): ByteArray {
        val tag = ByteArray(CodedOutputStream.computeTagSize(field))
        CodedOutputStream.newInstance(tag).apply {
            writeTag(field, WireFormat.WIRETYPE_LENGTH_DELIMITED)
        }
        return tag
    }
}
