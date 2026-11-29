package io.github.nexalloy

import app.morphe.extension.shared.innertube.GuideResponseOuterClass.NavigationEndpoint
import app.morphe.extension.shared.innertube.GuideResponseOuterClass.ReelWatchEndpoint
import app.morphe.extension.shared.patches.components.BufferAsciiStrings
import app.morphe.extension.shared.patches.components.ContextInterface
import app.morphe.extension.shared.patches.components.Filter.FilterContentType
import app.morphe.extension.youtube.innertube.ElementTexts.ShortsLockupViewModel
import app.morphe.extension.youtube.innertube.ElementTexts.ViewModelHolder
import io.github.nexalloy.morphe.instagram.distraction.followingFeedParameters
import io.github.nexalloy.morphe.shared.distraction.withoutItems
import io.github.nexalloy.morphe.youtube.layout.distraction.BlockedShortsFilter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DistractionFiltersTest {
    @Test
    fun followingOnlyChangesTheDefaultFeedSource() {
        assertEquals(mapOf("pagination_source" to "following"), followingFeedParameters(emptyMap()))
        assertEquals(
            mapOf("pagination_source" to "following", "max_id" to "cursor"),
            followingFeedParameters(mapOf("pagination_source" to "feed_recs", "max_id" to "cursor"))
        )
        for (source in listOf("following", "favorites", "unknown")) {
            val params = mapOf("pagination_source" to source)
            assertSame(params, followingFeedParameters(params))
        }
    }

    @Test
    fun filteredListsKeepOrderAndLeaveTheOriginalIntact() {
        val items = listOf("first", "suggestion", "second", null, "suggestion")
        assertSame(items, items.withoutItems { it == "missing" })
        assertEquals(listOf("first", "second", null), items.withoutItems { it == "suggestion" })
        assertEquals(emptyList<String>(), items.withoutItems { true })
        assertEquals(5, items.size)
    }

    @Test
    fun genericFeedCardsWithShortsEndpointsOrThumbnailsAreFiltered() {
        val endpoint = NavigationEndpoint.newBuilder()
            .setReelWatchEndpoint(ReelWatchEndpoint.getDefaultInstance())
            .build().toByteArray()
        val shortsModel = ViewModelHolder.newBuilder()
            .setShortsLockupViewModel(ShortsLockupViewModel.getDefaultInstance())
            .build().toByteArray()
        for (path in listOf("lockup.eml", "compact_video.eml", "video_lockup_with_attachment.eml", "video_card.eml")) {
            assertTrue(filtersCard(path, endpoint))
            assertTrue(filtersCard(path, shortsModel))
            assertTrue(filtersCard(path, "https://i.ytimg.com/vi/id/oar2.jpg".encodeToByteArray()))
            assertFalse(filtersCard(path, "https://i.ytimg.com/vi/id/hqdefault.jpg".encodeToByteArray()))
            assertFalse(filtersCard(path, "https://i.ytimg.com/vi/id/frame0.jpg".encodeToByteArray()))
        }
        assertFalse(filtersCard("lockup.eml|thumbnail.eml", endpoint))
        assertTrue(filtersCard("shorts_video_cell.eml", byteArrayOf()))
    }

    private fun filtersCard(path: String, buffer: ByteArray): Boolean {
        val filter = BlockedShortsFilter()
        val context = object : ContextInterface {
            override fun patch_getIdentifier(): String? = null
            override fun patch_getPathBuilder() = StringBuilder(path)
            override fun patch_getHeightConstraint(): Int? = null
            override fun patch_getHorizontalCollectionSwipeProtector(): Any? = null
        }
        return filter.pathCallbacks.any { group ->
            group.filters.any { pattern ->
                val index = path.indexOf(pattern.toString())
                index >= 0 && filter.isFiltered(
                    context, "", "", path, buffer, BufferAsciiStrings(buffer), group, FilterContentType.PATH, index
                )
            }
        }
    }
}
