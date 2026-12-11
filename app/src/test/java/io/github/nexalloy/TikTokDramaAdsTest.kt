package io.github.nexalloy

import io.github.nexalloy.morphe.tiktok.feed.DramaItemFilter
import io.github.nexalloy.morphe.tiktok.feed.isMinisAdDelegate
import io.github.nexalloy.morphe.tiktok.feed.markRewardAdExitSucceeded
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TikTokDramaAdsTest {
    private class FakeAweme(val id: String, val ad: Boolean)
    private class FakePaidVideoItem(val aweme: FakeAweme?, val fullAweme: FakeAweme? = null)
    private class FakeWrapper(val item: FakePaidVideoItem)
    private class UnrelatedEntry(val label: String)

    private interface FakeRewardDelegate
    private class MinisRewardDelegate : FakeRewardDelegate
    private class OtherRewardDelegate : FakeRewardDelegate
    private class WrappedDelegate(val inner: FakeRewardDelegate) : FakeRewardDelegate

    private class FakeExitInfo {
        var code: Int = 99
        var msg: String = "error"
        var ended: Boolean = false
    }

    @Test
    fun dramaItemFilterStripsWrappedAndDirectAdItems() {
        val filter = DramaItemFilter(
            paidVideoItemClass = FakePaidVideoItem::class.java,
            awemeClass = FakeAweme::class.java,
        ) { aweme -> (aweme as? FakeAweme)?.ad == true }

        val ep1 = FakeWrapper(FakePaidVideoItem(FakeAweme("ep1", ad = false)))
        val adWrapped = FakeWrapper(FakePaidVideoItem(FakeAweme("ad1", ad = true)))
        val fullAdWrapped = FakeWrapper(FakePaidVideoItem(null, FakeAweme("ad2", ad = true)))
        val ep2 = FakePaidVideoItem(FakeAweme("ep2", ad = false))
        val directAd = FakeAweme("ad3", ad = true)
        val unrelated = UnrelatedEntry("keep")

        val input = listOf(ep1, adWrapped, fullAdWrapped, ep2, directAd, unrelated)
        val filtered = filter.filter(input)

        assertEquals(listOf(ep1, ep2, unrelated), filtered)
    }

    @Test
    fun dramaItemFilterReturnsOriginalListWhenClean() {
        val filter = DramaItemFilter(
            paidVideoItemClass = FakePaidVideoItem::class.java,
            awemeClass = FakeAweme::class.java,
        ) { aweme -> (aweme as? FakeAweme)?.ad == true }

        val input = listOf(FakeWrapper(FakePaidVideoItem(FakeAweme("ep1", ad = false))))
        assertSame(input, filter.filter(input))
    }

    @Test
    fun detectsDirectAndWrappedMinisAdDelegates() {
        val targets = setOf<Class<*>>(MinisRewardDelegate::class.java)
        assertTrue(isMinisAdDelegate(MinisRewardDelegate(), targets))
        assertTrue(isMinisAdDelegate(WrappedDelegate(MinisRewardDelegate()), targets))
        assertFalse(isMinisAdDelegate(OtherRewardDelegate(), targets))
        assertFalse(isMinisAdDelegate(WrappedDelegate(OtherRewardDelegate()), targets))
        assertFalse(isMinisAdDelegate(null, targets))
    }

    @Test
    fun marksRewardAdExitInfoAsCompleted() {
        val exitInfo = FakeExitInfo()
        markRewardAdExitSucceeded(exitInfo)
        assertEquals(0, exitInfo.code)
        assertEquals("", exitInfo.msg)
        assertTrue(exitInfo.ended)
    }
}
