package io.github.nexalloy.morphe.instagram.distraction

import android.app.Activity
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import app.morphe.extension.shared.Utils
import de.robv.android.xposed.XC_MethodReplacement
import io.github.nexalloy.PatchExecutor
import io.github.nexalloy.hookMethod
import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.shared.distraction.withoutItems
import io.github.nexalloy.patch
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.util.concurrent.ConcurrentHashMap

private val shownNotices = ConcurrentHashMap.newKeySet<String>()

// A blocked launch has no screen to explain itself on, so say why once per app launch.
private fun notifyHidden(message: String) {
    if (shownNotices.add(message)) Utils.showToastLong(message)
}

// Draws the explanation over an emptied screen. The overlay leaves the screen's own layout and
// touch handling alone, and works whatever kind of ViewGroup the screen's root is.
private fun PatchExecutor.explainEmptyScreen(screen: Fingerprint, title: String, detail: String) {
    screen.hookMethod {
        after {
            val root = it.args[0] as? ViewGroup ?: return@after
            val context = root.context
            val color = context.obtainStyledAttributes(intArrayOf(android.R.attr.textColorSecondary))
                .run { try { getColorStateList(0) } finally { recycle() } }
            val padding = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 32f, context.resources.displayMetrics
            ).toInt()
            val message = TextView(context).apply {
                text = "$title\n$detail"
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                color?.let(::setTextColor)
                setPadding(padding, 0, padding, 0)
            }
            fun place() {
                message.measure(
                    View.MeasureSpec.makeMeasureSpec(root.width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                )
                val top = (root.height - message.measuredHeight) / 2
                message.layout(0, top, root.width, top + message.measuredHeight)
            }
            root.overlay.add(message)
            root.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> place() }
            if (root.isLaidOut) place()
        }
    }
}

private val BlockFeedRecommendations = patch {
    FeedRecsTriggerFingerprint.hookMethod(XC_MethodReplacement.returnConstant(false))
}

private val HideSuggestedPosts = patch {
    val media = ::feedItemMedia.field
    val endOfFeed = ::feedItemEndOfFeed.field
    val source = mediaReader<String>(
        runCatching { ::mediaInventorySource.method }.getOrNull(),
        runCatching { ::mediaDictInventorySource.field }.getOrNull(),
    )
    filterHomeItems { item ->
        isSuggestedHomeItem(
            hasMedia = media.get(item) != null,
            isEndOfFeed = endOfFeed.get(item) != null,
            inventorySource = source(item)
        )
    }
}

internal val FollowingOnly = patch(
    name = "Following-only home feed",
    description = "Shows posts from accounts you follow and stops when you're caught up, without suggested posts afterward.",
    use = false,
) {
    dependsOn(BlockFeedRecommendations, HideSuggestedPosts)
    val parameters = ::homeRequestParameters.field
    val constructors = parameters.declaringClass.declaredConstructors.filterNot { it.isSynthetic }
    check(constructors.isNotEmpty())
    constructors.forEach { constructor ->
        constructor.hookMethod {
            after {
                if (it.hasThrowable()) return@after
                @Suppress("UNCHECKED_CAST")
                val original = parameters.get(it.thisObject) as? Map<String, Any?> ?: return@after
                val updated = followingFeedParameters(original)
                if (updated !== original) parameters.set(it.thisObject, updated)
            }
        }
    }
}

internal val LimitHomePagination = patch(
    name = "Disable home feed pagination",
    description = "Keeps the first page of the home feed and prevents loading additional pages on scroll.",
    use = false,
) {
    val more = ::homeMoreAvailable.field
    val autoLoad = ::homeAutoLoadMore.field
    HomeResponseFingerprint.hookMethod {
        after {
            val response = it.result ?: return@after
            more.setBoolean(response, false)
            autoLoad.setBoolean(response, false)
        }
    }
}

internal val HideHomeFeed = patch(
    name = "Disable home feed",
    description = "Shows no posts or suggested posts on Home. Stories and DMs stay available.",
    use = false,
) {
    val items = ::homeItems.field
    dependsOn(LimitHomePagination, BlockFeedRecommendations)
    HomeResponseFingerprint.hookMethod {
        after {
            val response = it.result ?: return@after
            items.set(response, ArrayList<Any>())
        }
    }
    explainEmptyScreen(
        HomeViewCreatedFingerprint, "Home posts are hidden by NexAlloy", "Stories and DMs still work."
    )
}

internal val HideExplore = patch(
    name = "Hide Explore recommendations",
    description = "Removes the Explore grid and stops its pagination. Keeps search available.",
    use = false,
) {
    val items = ::exploreItems.field
    val clusters = ::exploreClusters.field
    val more = ::exploreMoreAvailable.field
    ExploreResponseFingerprint.hookMethod {
        after {
            val response = it.result ?: return@after
            items.set(response, ArrayList<Any>())
            clusters.set(response, ArrayList<Any>())
            more.setBoolean(response, false)
        }
    }
    explainEmptyScreen(
        ExploreViewCreatedFingerprint, "Explore recommendations are hidden by NexAlloy", "Search still works."
    )
}

internal val HideSuggestedContent = patch(
    name = "Hide suggested home content",
    description = "Removes \"Suggested for you\" posts, Reels, Stories, Threads units, hashtags and shops from the home feed.",
    use = false,
) {
    dependsOn(HideSuggestedPosts)
}

internal val HideReposts = patch(
    name = "Hide reposts on Home",
    description = "Removes reposted posts from the home feed.",
    use = false,
) {
    val repostInfo = mediaReader<Any>(
        runCatching { ::mediaRepostInfo.method }.getOrNull(),
        runCatching { ::mediaDictRepostInfo.field }.getOrNull(),
    )
    filterHomeItems { item -> repostInfo(item) != null }
}

internal val HideSuggestedAccounts = patch(
    name = "Hide suggested accounts on Home",
    description = "Removes suggested account cards from the home feed.",
    use = false,
) {
    val suggestions = ::feedItemAccountSuggestions.fieldList
    check(suggestions.isNotEmpty())
    filterHomeItems { item -> suggestions.any { it.get(item) != null } }
}

internal val HideReels = patch(
    name = "Hide Reels",
    description = "Removes Reels from the tab bar, profile tabs and the home feed. Reels shared in DMs or by link open on their own, without scrolling to more.",
    use = false,
) {
    val clips = ::feedItemClips.field
    val productType = mediaReader<String>(
        runCatching { ::mediaProductType.method }.getOrNull(),
        runCatching { ::mediaDictProductType.field }.getOrNull(),
    )
    val tabs = ::navigationTabs.method
    val profileTabs = ProfileTabsFingerprint.method
    val tailLoadsDisabled = ::clipsViewerTailLoadsDisabled.field
    val extraPagination = ::clipsViewerExtraPagination.fieldList
    val config = tailLoadsDisabled.declaringClass
    check(extraPagination.isNotEmpty() && extraPagination.all { it.declaringClass == config })
    val routes = ::dedicatedClipsUrlHandlers.dexMethodList.map { it.toMethod() }

    filterHomeItems { item -> clips.get(item) != null || productType(item) == "clips" }
    // Shared and DM Reels still open, but the viewer never loads more Reels around them.
    config.declaredConstructors.filterNot { it.isSynthetic }.forEach { constructor ->
        constructor.hookMethod {
            after {
                if (it.hasThrowable()) return@after
                tailLoadsDisabled.setBoolean(it.thisObject, true)
                extraPagination.forEach { field -> field.setBoolean(it.thisObject, false) }
            }
        }
    }
    routes.forEach { route ->
        val dispatchesToActivity = Modifier.isStatic(route.modifiers)
        route.hookMethod {
            before {
                val receiver = if (dispatchesToActivity) it.args[0] else it.thisObject
                if (receiver is Activity && receiver.javaClass.name in clipsUrlHandlerClasses) {
                    receiver.finish()
                    it.result = null
                    notifyHidden("Reels feeds are hidden by NexAlloy. Shared Reels still open one at a time.")
                }
            }
        }
    }
    tabs.hookMethod {
        after {
            val original = it.result as? List<*> ?: return@after
            val filtered = original.withoutItems { (it as? Enum<*>)?.name == "CLIPS" }
            if (filtered.isNotEmpty()) it.result = filtered
        }
    }
    profileTabs.hookMethod {
        after {
            val original = it.result as? List<*> ?: return@after
            it.result = original.withoutItems { it == "profile_clips" }
        }
    }
}

// Reads a value from the post inside a home feed item, or null when the item holds no post.
@Suppress("UNCHECKED_CAST")
private fun <T> PatchExecutor.mediaReader(getter: Method?, field: Field?): (Any) -> T? {
    val media = ::feedItemMedia.field
    val owner = getter?.declaringClass ?: field?.declaringClass
        ?: error("Neither media getter nor media dict field resolved")
    val mediaData = media.type.takeIf { it != owner }?.declaredFields
        ?.single { it.type == owner }?.apply { isAccessible = true }
    return { item ->
        val post = media.get(item)
        val target = if (post == null || mediaData == null) post else mediaData.get(post)
        target?.let {
            if (getter != null) getter.invoke(it) as T? else field!!.get(it) as T?
        }
    }
}

private fun PatchExecutor.filterHomeItems(remove: (Any) -> Boolean) {
    val items = ::homeItems.field
    HomeResponseFingerprint.hookMethod {
        after {
            val response = it.result ?: return@after
            val original = items.get(response) as? List<*> ?: return@after
            val filtered = original.withoutItems { item -> item != null && remove(item) }
            if (filtered !== original) items.set(response, filtered)
        }
    }
}
