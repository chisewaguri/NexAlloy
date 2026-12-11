package io.github.nexalloy.revanced.strava.upselling

import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedHelpers
import io.github.nexalloy.getObjectFieldOrNullAs
import io.github.nexalloy.hookMethod
import io.github.nexalloy.patch
import java.util.Collections
import java.util.Locale

private val UPSELL_ENTRY_MARKERS = listOf(
    "_upsell",
    "upsell",
    "promo",
    "sub_preview",
    "sub-preview",
    "free_trial",
    "paywall",
    "runna_upsell",
)

private val UPSELL_MODULE_MARKERS = listOf(
    "upsell",
    "sub-preview",
    "sub_preview",
    "data-peek-upsell",
    "activity-replay-upsell",
    "promo",
    "paywall",
)

private val SPONSORED_MARKERS = listOf(
    "sponsored",
    "promotion",
    "promo_card",
    "brand_challenge",
)

internal fun isUpsellEntry(page: String?, element: String?, category: String?): Boolean {
    val fields = listOfNotNull(page, element, category).map { it.lowercase(Locale.US) }
    return fields.any { value -> UPSELL_ENTRY_MARKERS.any { it in value } }
}

internal fun isUpsellModule(type: String?, element: String?): Boolean {
    val fields = listOfNotNull(type, element).map { it.lowercase(Locale.US) }
    return fields.any { value -> UPSELL_MODULE_MARKERS.any { it in value } }
}

internal fun isSponsoredEntry(hasPromotion: Boolean, page: String?, element: String?, category: String?): Boolean {
    if (hasPromotion) return true
    val fields = listOfNotNull(page, element, category).map { it.lowercase(Locale.US) }
    return fields.any { value -> SPONSORED_MARKERS.any { it in value } }
}

val DisableSubscriptionSuggestions = patch(
    name = "Disable subscription upsells and promos",
    description = "Hides subscription upsell banners, preview prompts, bottom-sheet upsells, and fullscreen promo overlays.",
) {
    val moduleClass = XposedHelpers.findClass(
        "com.strava.modularframework.data.GenericLayoutModule",
        classLoader,
    )
    val getModuleType = GenericLayoutModuleGetTypeFingerprint.method
    val getModuleElement = GenericLayoutModuleGetElementFingerprint.method

    fun isEntryUpsell(entry: Any?): Boolean {
        if (entry == null) return false
        return isUpsellEntry(
            page = entry.getObjectFieldOrNullAs("page"),
            element = entry.getObjectFieldOrNullAs("element"),
            category = entry.getObjectFieldOrNullAs("category"),
        )
    }

    fun isModuleUpsell(module: Any?): Boolean {
        if (module == null) return false
        if (moduleClass.isInstance(module)) {
            val type = getModuleType.invoke(module) as? String
            val element = getModuleElement.invoke(module) as? String
            if (isUpsellModule(type, element)) return true
        }
        val element = module.getObjectFieldOrNullAs<String>("element")
        val type = module.getObjectFieldOrNullAs<String>("type")
        return isUpsellModule(type, element)
    }

    GetModulesFingerprint.hookMethod {
        before { param ->
            if (isEntryUpsell(param.thisObject)) {
                param.result = Collections.EMPTY_LIST
            }
        }
        after { param ->
            val items = param.result as? List<*> ?: return@after
            if (items.isEmpty()) return@after
            val filtered = items.filterNot(::isModuleUpsell)
            if (filtered.size != items.size) param.result = filtered
        }
    }

    GetGenericLayoutModulesFingerprint.memberOrNull?.hookMethod {
        before { param ->
            if (isEntryUpsell(param.thisObject)) {
                param.result = Collections.EMPTY_LIST
            }
        }
        after { param ->
            val items = param.result as? List<*> ?: return@after
            if (items.isEmpty()) return@after
            val filtered = items.filterNot(::isModuleUpsell)
            if (filtered.size != items.size) param.result = filtered
        }
    }

    GetChildrenEntriesFingerprint.memberOrNull?.hookMethod {
        after { param ->
            val children = param.result as? List<*> ?: return@after
            if (children.isEmpty()) return@after
            val filtered = children.filterNot(::isEntryUpsell)
            if (filtered.size != children.size) param.result = filtered
        }
    }

    // Returning false makes FeedListFragment skip both PromoDialogFragment and FullscreenPromoFragment.
    PromoOverlayValidImageFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    ShowBottomSheetUpsellFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.DO_NOTHING)
}

val HideSponsoredFeedContent = patch(
    name = "Hide sponsored posts and promotions",
    description = "Hides sponsored posts and promoted cards from feeds.",
) {
    fun isEntrySponsored(entry: Any?): Boolean {
        if (entry == null) return false
        return isSponsoredEntry(
            hasPromotion = entry.getObjectFieldOrNullAs<Any>("promotion") != null,
            page = entry.getObjectFieldOrNullAs("page"),
            element = entry.getObjectFieldOrNullAs("element"),
            category = entry.getObjectFieldOrNullAs("category"),
        )
    }

    GetModulesFingerprint.hookMethod {
        before { param ->
            if (isEntrySponsored(param.thisObject)) {
                param.result = Collections.EMPTY_LIST
            }
        }
    }

    GetGenericLayoutModulesFingerprint.memberOrNull?.hookMethod {
        before { param ->
            if (isEntrySponsored(param.thisObject)) {
                param.result = Collections.EMPTY_LIST
            }
        }
    }

    GetChildrenEntriesFingerprint.memberOrNull?.hookMethod {
        after { param ->
            val children = param.result as? List<*> ?: return@after
            if (children.isEmpty()) return@after
            val filtered = children.filterNot(::isEntrySponsored)
            if (filtered.size != children.size) param.result = filtered
        }
    }
}
