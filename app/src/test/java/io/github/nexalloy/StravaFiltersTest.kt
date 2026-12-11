package io.github.nexalloy

import io.github.nexalloy.revanced.strava.upselling.isSponsoredEntry
import io.github.nexalloy.revanced.strava.upselling.isUpsellEntry
import io.github.nexalloy.revanced.strava.upselling.isUpsellModule
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class StravaFiltersTest {
    @Test
    fun detectsUpsellAndPromoEntriesWithoutDroppingOrganicPages() {
        assertTrue(isUpsellEntry("feed_upsell", null, null))
        assertTrue(isUpsellEntry("sub_preview_you_tab", null, null))
        assertTrue(isUpsellEntry("maps", "promo_banner", null))
        assertTrue(isUpsellEntry("activity_detail", null, "paywall"))
        assertFalse(isUpsellEntry("feed", "activity_card", "run"))
        assertFalse(isUpsellEntry("maps", "route_card", "routes"))
    }

    @Test
    fun detectsUpsellModulesInsideOrganicPages() {
        assertTrue(isUpsellModule("sub-preview-banner-large", null))
        assertTrue(isUpsellModule("sub-preview-banner-small", null))
        assertTrue(isUpsellModule("activity-replay-upsell-card", null))
        assertTrue(isUpsellModule("data-peek-upsell", null))
        assertTrue(isUpsellModule("generic_card", "subscription_upsell"))
        assertFalse(isUpsellModule("activity-stats-grid", "pace_splits"))
        assertFalse(isUpsellModule("segment-effort-row", "leaderboard"))
    }

    @Test
    fun detectsSponsoredEntriesByPromotionPayloadOrMarkers() {
        assertTrue(isSponsoredEntry(hasPromotion = true, page = "feed", element = "card", category = null))
        assertTrue(isSponsoredEntry(hasPromotion = false, page = "feed", element = "sponsored_post", category = null))
        assertTrue(isSponsoredEntry(hasPromotion = false, page = "challenges", element = null, category = "brand_challenge"))
        assertFalse(isSponsoredEntry(hasPromotion = false, page = "feed", element = "activity", category = "ride"))
    }
}
