package io.github.nexalloy.morphe.instagram.distraction

// Instagram's connected inventory_source values for organic Home posts.
private val organicInventorySources = setOf(
    "media_or_ad",
    "connected_following",
    "connected_following_favorites",
    "connected_coauthored_post",
    "connected_group_profile",
    "connected_hashtag_following",
    "user_connected",
    "user_connected_favorites",
    "hashtag_connected",
    "follow_hashtag_story",
    "group_profile",
)

internal fun followingFeedParameters(parameters: Map<String, Any?>): Map<String, Any?> {
    val source = parameters["pagination_source"]
    if (source != null && source != "feed_recs") return parameters
    return parameters + ("pagination_source" to "following")
}

internal fun isOrganicInventorySource(source: String?): Boolean =
    source == null || source in organicInventorySources

internal fun isSuggestedHomeItem(
    hasMedia: Boolean,
    isEndOfFeed: Boolean,
    inventorySource: String?,
): Boolean {
    if (isEndOfFeed) return false
    if (!hasMedia) return true
    return !isOrganicInventorySource(inventorySource)
}
