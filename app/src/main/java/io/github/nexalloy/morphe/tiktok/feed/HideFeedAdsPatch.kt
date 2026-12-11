package io.github.nexalloy.morphe.tiktok.feed

import android.os.Handler
import android.os.Looper
import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedHelpers
import io.github.nexalloy.PatchExecutor
import io.github.nexalloy.hookMethod
import io.github.nexalloy.patch
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.util.concurrent.ConcurrentHashMap

internal class AwemeAdDetector(
    private val isAd: Method,
    private val isSoftAd: Method,
    private val isWithPromotionalMusic: Method,
    private val getAwemeRawAd: Method,
    private val isPseudoAd: Method,
) {
    fun isAd(aweme: Any?): Boolean {
        if (aweme == null) return false
        return isAd.invoke(aweme) == true ||
            isSoftAd.invoke(aweme) == true ||
            isWithPromotionalMusic.invoke(aweme) == true ||
            getAwemeRawAd.invoke(aweme) != null ||
            isPseudoAd.invoke(null, aweme) == true
    }
}

private fun PatchExecutor.awemeAdDetector(): AwemeAdDetector = AwemeAdDetector(
    isAd = AwemeIsAdFingerprint.method,
    isSoftAd = AwemeIsSoftAdFingerprint.method,
    isWithPromotionalMusic = AwemeIsWithPromotionalMusicFingerprint.method,
    getAwemeRawAd = AwemeGetAwemeRawAdFingerprint.method,
    isPseudoAd = AwemeExtKtIsPseudoAdFingerprint.method,
)

private val SEARCH_AD_SCHEMA_MARKERS = listOf(
    "search_ad",
    "brand_ad",
    "brand_zone",
    "ec_ad",
    "precise_ad",
    "commerce_ad",
    "ad_card",
)

private val SEARCH_AD_RAW_DATA_MARKERS = listOf(
    "\"raw_ad_data\"",
    "\"is_ad\":true",
    "\"is_ad\": true",
    "\"ad_info\"",
    "\"brand_zone\"",
)

val HideFeedAds = patch(
    name = "Hide feed and splash ads",
    description = "Filters ads and promotional music from For You and Following feeds and disables startup splash ads.",
) {
    val detector = awemeAdDetector()
    val getFollowAweme = FollowFeedGetAwemeFingerprint.method
    val followFeedClass = XposedHelpers.findClass(
        "com.ss.android.ugc.aweme.follow.presenter.FollowFeed",
        classLoader,
    )

    FeedItemListGetItemsFingerprint.hookMethod {
        after {
            val items = it.result as? List<*> ?: return@after
            val filtered = items.filterNot(detector::isAd)
            if (filtered.size != items.size) it.result = filtered
        }
    }

    FollowFeedListGetItemsFingerprint.hookMethod {
        after {
            val items = it.result as? List<*> ?: return@after
            val filtered = items.filterNot { item ->
                val aweme = if (item != null && followFeedClass.isInstance(item)) {
                    getFollowAweme.invoke(item)
                } else {
                    item
                }
                detector.isAd(aweme)
            }
            if (filtered.size != items.size) it.result = filtered
        }
    }

    FollowFeedListGetAwemeListFingerprint.hookMethod {
        after {
            val items = it.result as? List<*> ?: return@after
            val filtered = items.filterNot(detector::isAd)
            if (filtered.size != items.size) it.result = filtered
        }
    }

    SplashAdTopViewAwemeFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(null))
    SplashAdTryShowFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(false))
    SplashAdRegisterPopupFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.DO_NOTHING)
}

val HideSearchAds = patch(
    name = "Hide search ads",
    description = "Removes sponsored videos and ad cards from search results.",
) {
    val detector = awemeAdDetector()
    val getAweme = SearchMixFeedGetAwemeFingerprint.method
    val getAiAdCard = SearchMixFeedGetAiAdCardFingerprint.method
    val getBrandZoneCard = SearchMixFeedGetBrandZoneCardFingerprint.method
    val getPreciseAd = SearchMixFeedGetPreciseAdFingerprint.method
    val getAdCidList = SearchMixFeedGetAdCidListFingerprint.method
    val getDynamicPatch = SearchMixFeedGetDynamicPatchFingerprint.method
    val getPatchAwemeList = DynamicPatchGetAwemeListFingerprint.method
    val getPatchRawData = DynamicPatchGetRawDataFingerprint.method
    val getPatchAlaSrc = DynamicPatchGetAlaSrcFingerprint.method
    val getPatchSchema = DynamicPatchGetSchemaFingerprint.method

    val searchMixFeedListClass = XposedHelpers.findClass(
        "com.ss.android.ugc.aweme.search.pages.result.topsearch.core.model.SearchMixFeedList",
        classLoader,
    )
    val searchMixFeedClass = XposedHelpers.findClass(
        "com.ss.android.ugc.aweme.search.pages.result.topsearch.core.model.SearchMixFeed",
        classLoader,
    )
    val mixItemsField = searchMixFeedListClass.getDeclaredField("mItems").apply {
        isAccessible = true
    }

    fun isSearchAdDynamicPatch(patch: Any?): Boolean {
        if (patch == null) return false
        val awemeList = getPatchAwemeList.invoke(patch) as? List<*>
        if (awemeList != null && awemeList.any(detector::isAd)) return true
        val alaSrc = (getPatchAlaSrc.invoke(patch) as? String)?.lowercase().orEmpty()
        val schema = (getPatchSchema.invoke(patch) as? String)?.lowercase().orEmpty()
        if (SEARCH_AD_SCHEMA_MARKERS.any { it in alaSrc || it in schema }) return true
        val rawData = getPatchRawData.invoke(patch) as? String
        if (rawData != null && SEARCH_AD_RAW_DATA_MARKERS.any { it in rawData }) return true
        return false
    }

    fun isSearchAdItem(item: Any?): Boolean {
        if (item == null) return false
        if (!searchMixFeedClass.isInstance(item)) return detector.isAd(item)
        if (getAiAdCard.invoke(item) != null) return true
        if (getBrandZoneCard.invoke(item) != null) return true
        if (getPreciseAd.invoke(item) != null) return true
        val adCids = getAdCidList.invoke(item) as? Collection<*>
        if (!adCids.isNullOrEmpty()) return true
        if (detector.isAd(getAweme.invoke(item))) return true
        if (isSearchAdDynamicPatch(getDynamicPatch.invoke(item))) return true
        return false
    }

    fun filterMixFeedList(listOwner: Any?) {
        if (listOwner == null) return
        val items = mixItemsField.get(listOwner) as? List<*> ?: return
        val filtered = items.filterNot(::isSearchAdItem)
        if (filtered.size != items.size) {
            mixItemsField.set(listOwner, ArrayList(filtered))
        }
    }

    // Search responses populate mItems via Gson before calling setRequestId/setJsonData.
    SearchMixFeedListSetRequestIdFingerprint.hookMethod {
        before { filterMixFeedList(it.thisObject) }
    }
    SearchMixFeedListSetJsonDataFingerprint.hookMethod {
        before { filterMixFeedList(it.thisObject) }
    }

    EcomSearchMixFeedListCtorFingerprint.memberOrNull?.hookMethod {
        before { param ->
            val items = param.args[3] as? List<*> ?: return@before
            val filtered = items.filterNot(::isSearchAdItem)
            if (filtered.size != items.size) param.args[3] = ArrayList(filtered)
        }
    }
}

internal fun isMinisAdDelegate(delegate: Any?, targetClasses: Set<Class<*>>): Boolean {
    if (delegate == null || targetClasses.isEmpty()) return false
    if (targetClasses.any { it.isInstance(delegate) }) return true
    return delegate.javaClass.declaredFields.any { field ->
        if (!field.type.isInterface) return@any false
        field.isAccessible = true
        val inner = runCatching { field.get(delegate) }.getOrNull()
        inner != null && targetClasses.any { it.isInstance(inner) }
    }
}

internal fun markRewardAdExitSucceeded(exitInfo: Any) {
    val fields = exitInfo.javaClass.declaredFields.filterNot { Modifier.isStatic(it.modifiers) }
    fields.singleOrNull { it.type == Int::class.javaPrimitiveType }?.apply {
        isAccessible = true
        setInt(exitInfo, 0)
    }
    fields.singleOrNull { it.type == String::class.java }?.apply {
        isAccessible = true
        set(exitInfo, "")
    }
    fields.singleOrNull { it.type == Boolean::class.javaPrimitiveType }?.apply {
        isAccessible = true
        setBoolean(exitInfo, true)
    }
}

internal class DramaItemFilter(
    private val paidVideoItemClass: Class<*>,
    private val awemeClass: Class<*>,
    private val isBlockedAweme: (Any?) -> Boolean,
) {
    private val paidVideoAwemeFields: List<Field> = paidVideoItemClass.declaredFields
        .filter { !Modifier.isStatic(it.modifiers) && awemeClass.isAssignableFrom(it.type) }
        .onEach { it.isAccessible = true }

    private val wrapperFieldCache = ConcurrentHashMap<Class<*>, Field>()
    private val noWrapperFieldClasses = ConcurrentHashMap.newKeySet<Class<*>>()

    private fun extractPaidVideoItem(entry: Any): Any? {
        if (paidVideoItemClass.isInstance(entry)) return entry
        val clazz = entry.javaClass
        val cached = wrapperFieldCache[clazz]
        if (cached != null) return cached.get(entry)
        if (noWrapperFieldClasses.contains(clazz)) return null
        val field = clazz.declaredFields.firstOrNull {
            !Modifier.isStatic(it.modifiers) && paidVideoItemClass.isAssignableFrom(it.type)
        }
        if (field == null) {
            noWrapperFieldClasses.add(clazz)
            return null
        }
        field.isAccessible = true
        wrapperFieldCache[clazz] = field
        return field.get(entry)
    }

    fun isDramaAdEntry(entry: Any?): Boolean {
        if (entry == null) return false
        if (awemeClass.isInstance(entry)) return isBlockedAweme(entry)
        val paidVideoItem = extractPaidVideoItem(entry) ?: return false
        return paidVideoAwemeFields.any { isBlockedAweme(it.get(paidVideoItem)) }
    }

    fun filter(items: List<*>): List<*> {
        val filtered = items.filterNot(::isDramaAdEntry)
        return if (filtered.size == items.size) items else ArrayList(filtered)
    }
}

val HideDramaAds = patch(
    name = "Hide drama ads and ad locks",
    description = "Removes blocking ad gates, inserted ads, and Minis ad locks in mini-dramas.",
) {
    val detector = awemeAdDetector()
    val awemeClass = XposedHelpers.findClass(
        "com.ss.android.ugc.aweme.feed.model.Aweme",
        classLoader,
    )
    val paidVideoItemClass = XposedHelpers.findClassIfExists(
        "com.ss.android.ugc.aweme.model.PaidVideoItem",
        classLoader,
    )
    val isMidBlockingCard = PineDramaIsMidBlockingCardFingerprint.memberOrNull as? Method
    val dramaItemFilter = paidVideoItemClass?.let { itemClass ->
        DramaItemFilter(itemClass, awemeClass) { aweme ->
            if (aweme == null) {
                false
            } else {
                detector.isAd(aweme) || (
                    isMidBlockingCard != null &&
                        Modifier.isStatic(isMidBlockingCard.modifiers) &&
                        isMidBlockingCard.invoke(null, aweme) == true
                    )
            }
        }
    }

    val resultClass = XposedHelpers.findClass(
        "com.ss.android.ugc.aweme.series.innerfeed.realtimead.ShortDramaInnerFeedAdResult",
        classLoader,
    )
    val resultAwemeField = resultClass.declaredFields.firstOrNull {
        it.type.name == "com.ss.android.ugc.aweme.feed.model.Aweme"
    }?.apply { isAccessible = true }

    DramaBlockingAdServiceGetConfigFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(null),
    )
    DramaBlockingAdServiceIsBlockingFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    SeriesAdServiceGetConfigFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(null),
    )
    SeriesAdServiceIsBlockingFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    // Gson deserialization bypasses parameterized constructors, so hook the getter too.
    DramaBlockingAdModelIsBlockTypeFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    ::dramaBlockingAdModelCtors.dexMethodList.forEach { ctor ->
        ctor.hookMethod {
            before { param ->
                if (param.args.size >= 2 && param.args[0] is Boolean && param.args[1] is Int) {
                    param.args[0] = false
                    param.args[1] = 0
                }
            }
        }
    }

    SeriesInnerFeedResultCtorFingerprint.memberOrNull?.hookMethod {
        before { param ->
            val items = param.args[5] as? List<*>
            if (items != null && dramaItemFilter != null) {
                val filtered = dramaItemFilter.filter(items)
                if (filtered !== items) param.args[5] = filtered
            }
            param.args[11] = false
            param.args[12] = null
        }
    }
    SeriesInnerFeedUpdateListStateFingerprint.memberOrNull?.hookMethod {
        before { param ->
            val items = param.args[4] as? List<*> ?: return@before
            val filter = dramaItemFilter ?: return@before
            val filtered = filter.filter(items)
            if (filtered !== items) param.args[4] = filtered
        }
    }
    SeriesInnerFeedSyncAdConfFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.DO_NOTHING)
    SeriesInnerFeedOnRealtimeAdResultFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.DO_NOTHING)
    ShortDramaRealtimeAdIsAdFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    ShortDramaRealtimeAdParseFingerprint.memberOrNull?.hookMethod {
        after { param ->
            val result = param.result ?: return@after
            resultAwemeField?.set(result, null)
        }
    }
    PineDramaInsertLynxCardGetConfigFingerprint.memberOrNull?.hookMethod {
        after { param ->
            val config = param.result ?: return@after
            val enableField = runCatching { config.javaClass.getDeclaredField("enable") }.getOrNull()
                ?: return@after
            if (enableField.type == Boolean::class.javaPrimitiveType) {
                enableField.isAccessible = true
                enableField.setBoolean(config, false)
            }
        }
    }

    VePlayerEpisodeSwitchInterstitialConfigCtorFingerprint.memberOrNull?.hookMethod {
        before { param ->
            if (param.args.size >= 6) {
                if (param.args[0] is Boolean) param.args[0] = false
                if (param.args[4] is Boolean) param.args[4] = false
                if (param.args[5] is Boolean) param.args[5] = false
            }
        }
    }

    val minisDelegateClasses = setOfNotNull(
        MinisRewardAdDelegateDidExitFingerprint.memberOrNull?.declaringClass,
        MinisInterstitialAdDelegateDidExitFingerprint.memberOrNull?.declaringClass,
    )
    val startMethod = GmtRewardAdManagerStartFingerprint.memberOrNull
    val showMethod = GmtRewardAdManagerShowFingerprint.memberOrNull
    val managerClass = startMethod?.declaringClass ?: showMethod?.declaringClass
    if (managerClass != null && minisDelegateClasses.isNotEmpty()) {
        val getDelegate = runCatching { managerClass.getMethod("getDelegate") }.getOrNull()
        val getExitInfo = runCatching { managerClass.getMethod("getExitInfo") }.getOrNull()
        val didExit = getExitInfo?.let {
            runCatching { managerClass.getMethod("didExit", it.returnType) }.getOrNull()
        }
        if (getDelegate != null && getExitInfo != null && didExit != null) {
            val mainHandler = Handler(Looper.getMainLooper())
            val completeMinisAd: (de.robv.android.xposed.XC_MethodHook.MethodHookParam) -> Unit = { param ->
                val manager = param.thisObject
                if (manager != null) {
                    val delegate = runCatching { getDelegate.invoke(manager) }.getOrNull()
                    if (isMinisAdDelegate(delegate, minisDelegateClasses)) {
                        param.result = null
                        // Post after the bridge's onSuccess callback so Mini-App JS receives events in order.
                        mainHandler.post {
                            runCatching {
                                val exitInfo = getExitInfo.invoke(manager) ?: return@runCatching
                                markRewardAdExitSucceeded(exitInfo)
                                didExit.invoke(manager, exitInfo)
                            }
                        }
                    }
                }
            }
            startMethod?.hookMethod { before(completeMinisAd) }
            showMethod?.hookMethod { before(completeMinisAd) }
        }
    }
}
