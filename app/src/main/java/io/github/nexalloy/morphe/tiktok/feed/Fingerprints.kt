package io.github.nexalloy.morphe.tiktok.feed

import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.Opcode
import io.github.nexalloy.morphe.fieldAccess
import io.github.nexalloy.morphe.findMethodListDirect
import io.github.nexalloy.morphe.methodCall
import io.github.nexalloy.morphe.parameters
import io.github.nexalloy.morphe.returns

private const val AWEME = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"
private const val FOLLOW_FEED_LIST = "Lcom/ss/android/ugc/aweme/follow/presenter/FollowFeedList;"
private const val FOLLOW_FEED = "Lcom/ss/android/ugc/aweme/follow/presenter/FollowFeed;"
private const val SPLASH_AD_SERVICE = "Lcom/bytedance/ies/ugc/aweme/commercialize/splash/core/SplashAdServiceImpl;"
private const val SEARCH_MIX_FEED_LIST =
    "Lcom/ss/android/ugc/aweme/search/pages/result/topsearch/core/model/SearchMixFeedList;"
private const val SEARCH_MIX_FEED =
    "Lcom/ss/android/ugc/aweme/search/pages/result/topsearch/core/model/SearchMixFeed;"
private const val DYNAMIC_PATCH = "Lcom/ss/android/ugc/aweme/discover/mixfeed/DynamicPatch;"
private const val ECOM_SEARCH_MIX_FEED_LIST =
    "Lcom/ss/android/ugc/aweme/ecommerce/search/detail/productscard/api/EcomSearchMixFeedList;"
private const val DRAMA_BLOCKING_AD_SERVICE =
    "Lcom/ss/android/ugc/aweme/impl/DramaBlockingAdServiceImpl;"
private const val SERIES_AD_SERVICE =
    "Lcom/ss/android/ugc/aweme/minidrama/common/component/impl/SeriesAdServiceImpl;"
private const val SHORT_DRAMA_AD_REQUESTER =
    "Lcom/ss/android/ugc/aweme/series/innerfeed/realtimead/ShortDramaRealtimeAdRequester;"
private const val SHORT_DRAMA_AD_RESULT =
    "Lcom/ss/android/ugc/aweme/series/innerfeed/realtimead/ShortDramaInnerFeedAdResult;"
private const val DRAMA_BLOCKING_AD_MODEL =
    "Lcom/ss/android/ugc/aweme/commercialize/model/DramaBlockingAdModel;"
private const val SERIES_INNER_FEED_VM =
    "Lcom/ss/android/ugc/aweme/series/innerfeed/viewmodel/SeriesInnerFeedViewModel;"
private const val PINEDRAMA_INSERT_SERVICE =
    "Lcom/ss/android/ugc/aweme/series/innerfeed/lynxcard/pinedrama/PineDramaInsertLynxCardService;"
private const val PINEDRAMA_INSERT_CONFIG =
    "Lcom/ss/android/ugc/aweme/series/innerfeed/lynxcard/pinedrama/PineDramaLynxCardInsertConfig;"
private const val MINIS_EPISODE_SWITCH_INTERSTITIAL_CONFIG =
    "Lcom/ss/android/ugc/aweme/minis/ads/VePlayerEpisodeSwitchInterstitialConfig;"

internal object FeedItemListGetItemsFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/feed/model/FeedItemList;",
    name = "getItems",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object FollowFeedListGetItemsFingerprint : Fingerprint(
    definingClass = FOLLOW_FEED_LIST,
    name = "getItems",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object FollowFeedListGetAwemeListFingerprint : Fingerprint(
    definingClass = FOLLOW_FEED_LIST,
    name = "getAwemeList",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object FollowFeedGetAwemeFingerprint : Fingerprint(
    definingClass = FOLLOW_FEED,
    name = "getAweme",
    returnType = AWEME,
    parameters = emptyList(),
)

internal object AwemeIsAdFingerprint : Fingerprint(
    definingClass = AWEME,
    name = "isAd",
    returnType = "Z",
    parameters = emptyList(),
)

internal object AwemeIsSoftAdFingerprint : Fingerprint(
    definingClass = AWEME,
    name = "isSoftAd",
    returnType = "Z",
    parameters = emptyList(),
)

internal object AwemeIsWithPromotionalMusicFingerprint : Fingerprint(
    definingClass = AWEME,
    name = "isWithPromotionalMusic",
    returnType = "Z",
    parameters = emptyList(),
)

internal object AwemeGetAwemeRawAdFingerprint : Fingerprint(
    definingClass = AWEME,
    name = "getAwemeRawAd",
    returnType = "Lcom/ss/android/ugc/aweme/feed/model/AwemeRawAd;",
    parameters = emptyList(),
)

internal object AwemeExtKtIsPseudoAdFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/feed/model/AwemeExtKt;",
    name = "isPseudoAd",
    returnType = "Z",
    parameters = listOf(AWEME),
)

internal object SplashAdTopViewAwemeFingerprint : Fingerprint(
    definingClass = SPLASH_AD_SERVICE,
    returnType = AWEME,
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/bytedance/ies/ugc/aweme/commercialize/splash/topview/TopViewJsonManager;",
            returnType = AWEME,
        ),
    ),
)

internal object SplashAdTryShowFingerprint : Fingerprint(
    definingClass = SPLASH_AD_SERVICE,
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/bytedance/pumbaa/utility/method_id/MethodIDManager;",
            name = "push",
        ),
    ),
)

internal object SplashAdRegisterPopupFingerprint : Fingerprint(
    definingClass = SPLASH_AD_SERVICE,
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Lcom/bytedance/poplayer/core/PopupManager;"),
    ),
)

internal object SearchMixFeedListSetRequestIdFingerprint : Fingerprint(
    definingClass = SEARCH_MIX_FEED_LIST,
    name = "setRequestId",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object SearchMixFeedListSetJsonDataFingerprint : Fingerprint(
    definingClass = SEARCH_MIX_FEED_LIST,
    name = "setJsonData",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object SearchMixFeedGetAwemeFingerprint : Fingerprint(
    definingClass = SEARCH_MIX_FEED,
    name = "getAweme",
    returnType = AWEME,
    parameters = emptyList(),
)

internal object SearchMixFeedGetAiAdCardFingerprint : Fingerprint(
    definingClass = SEARCH_MIX_FEED,
    name = "getAiAdCard",
    returnType = "Lcom/ss/android/ugc/aweme/feed/model/search/AIAdCardStruct;",
    parameters = emptyList(),
)

internal object SearchMixFeedGetBrandZoneCardFingerprint : Fingerprint(
    definingClass = SEARCH_MIX_FEED,
    name = "getBrandZoneCard",
    returnType = "Lcom/bytedance/ies/ugc/aweme/commercialize/search/brandzone/data/BrandZoneCard;",
    parameters = emptyList(),
)

internal object SearchMixFeedGetPreciseAdFingerprint : Fingerprint(
    definingClass = SEARCH_MIX_FEED,
    name = "getPreciseAd",
    returnType = "Lcom/ss/android/ugc/aweme/search/pages/result/topsearch/precisead/core/model/SearchPreciseAd;",
    parameters = emptyList(),
)

internal object SearchMixFeedGetAdCidListFingerprint : Fingerprint(
    definingClass = SEARCH_MIX_FEED,
    name = "getAdCidList",
    returnType = "Ljava/util/Set;",
    parameters = emptyList(),
)

internal object SearchMixFeedGetDynamicPatchFingerprint : Fingerprint(
    definingClass = SEARCH_MIX_FEED,
    name = "getDynamicPatch",
    returnType = DYNAMIC_PATCH,
    parameters = emptyList(),
)

internal object DynamicPatchGetAwemeListFingerprint : Fingerprint(
    definingClass = DYNAMIC_PATCH,
    name = "getAwemeList",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object DynamicPatchGetRawDataFingerprint : Fingerprint(
    definingClass = DYNAMIC_PATCH,
    name = "getRawData",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object DynamicPatchGetAlaSrcFingerprint : Fingerprint(
    definingClass = DYNAMIC_PATCH,
    name = "getAlaSrc",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object DynamicPatchGetSchemaFingerprint : Fingerprint(
    definingClass = DYNAMIC_PATCH,
    name = "getSchema",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object EcomSearchMixFeedListCtorFingerprint : Fingerprint(
    definingClass = ECOM_SEARCH_MIX_FEED_LIST,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z", "I", "Ljava/util/List;"),
)

internal object DramaBlockingAdServiceGetConfigFingerprint : Fingerprint(
    definingClass = DRAMA_BLOCKING_AD_SERVICE,
    returnType = "L",
    parameters = listOf(AWEME),
    strings = listOf("blockingAdConfig[toast = "),
)

internal object DramaBlockingAdServiceIsBlockingFingerprint : Fingerprint(
    definingClass = DRAMA_BLOCKING_AD_SERVICE,
    returnType = "Z",
    parameters = listOf(AWEME),
    strings = listOf("is blocking ad = "),
)

internal object SeriesAdServiceGetConfigFingerprint : Fingerprint(
    definingClass = SERIES_AD_SERVICE,
    returnType = "L",
    parameters = listOf(AWEME),
    filters = listOf(
        methodCall(definingClass = "Lcom/ss/android/ugc/aweme/api/IDramaBlockingAdProvider;"),
    ),
)

internal object SeriesAdServiceIsBlockingFingerprint : Fingerprint(
    definingClass = SERIES_AD_SERVICE,
    returnType = "Z",
    parameters = listOf(AWEME),
    filters = listOf(
        methodCall(definingClass = "Lcom/ss/android/ugc/aweme/api/IDramaBlockingAdProvider;"),
    ),
)

internal object ShortDramaRealtimeAdIsAdFingerprint : Fingerprint(
    definingClass = SHORT_DRAMA_AD_REQUESTER,
    returnType = "Z",
    parameters = listOf(AWEME),
    filters = listOf(
        methodCall(definingClass = AWEME, name = "isAd", returnType = "Z"),
        methodCall(definingClass = AWEME, name = "getAwemeRawAd"),
    ),
)

internal object ShortDramaRealtimeAdParseFingerprint : Fingerprint(
    definingClass = SHORT_DRAMA_AD_REQUESTER,
    returnType = SHORT_DRAMA_AD_RESULT,
    parameters = listOf("L"),
    strings = listOf("status_code", "raw_ad_data", "aweme"),
)

internal object DramaBlockingAdModelIsBlockTypeFingerprint : Fingerprint(
    definingClass = DRAMA_BLOCKING_AD_MODEL,
    name = "isBlockType",
    returnType = "Z",
    parameters = emptyList(),
)

internal val dramaBlockingAdModelCtors = findMethodListDirect {
    findMethod {
        matcher {
            declaredClass("com.ss.android.ugc.aweme.commercialize.model.DramaBlockingAdModel")
            name("<init>")
            returns("V")
        }
    }
}

internal object SeriesInnerFeedResultCtorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/Integer;",
        "Ljava/util/List;",
        "Ljava/lang/Integer;",
        "Ljava/lang/String;",
        "Ljava/lang/Boolean;",
        "Ljava/util/List;",
        "Lcom/ss/android/ugc/aweme/model/CollectionDetailModel;",
        "Ljava/lang/Integer;",
        "Ljava/lang/String;",
        "Lcom/ss/android/ugc/aweme/model/PaywallInfoModel;",
        "Ljava/lang/String;",
        "Z",
        "Lcom/ss/android/ugc/aweme/model/DramaAdSingleModeConf;",
        "Lcom/ss/android/ugc/aweme/model/DramaVideoLogExtra;",
        "Ljava/lang/Integer;",
        "Ljava/lang/Long;",
        "I",
    ),
)

internal object SeriesInnerFeedUpdateListStateFingerprint : Fingerprint(
    definingClass = SERIES_INNER_FEED_VM,
    returnType = "V",
    parameters = listOf("Z", "Z", "Z", "L", "Ljava/util/List;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/bytedance/assem/arch/viewModel/AssemViewModel;",
            name = "setState",
        ),
    ),
)

internal object SeriesInnerFeedSyncAdConfFingerprint : Fingerprint(
    definingClass = SERIES_INNER_FEED_VM,
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("syncConf: enabled=", " reqSecond="),
)

// NexAlloy: 48.2 adds a second callback parameter after the existing listener.
internal object SeriesInnerFeedOnRealtimeAdResultFingerprint : Fingerprint(
    returnType = "V",
    custom = { paramCount(5, 6) },
    strings = listOf("[onRealtimeAdResult] enter triggerAid=", "trigger_episode_missing"),
)

internal object PineDramaIsMidBlockingCardFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(AWEME),
    strings = listOf("mid_insert_blocking_card"),
)

internal object PineDramaInsertLynxCardGetConfigFingerprint : Fingerprint(
    definingClass = PINEDRAMA_INSERT_SERVICE,
    returnType = PINEDRAMA_INSERT_CONFIG,
    parameters = emptyList(),
)

internal object VePlayerEpisodeSwitchInterstitialConfigCtorFingerprint : Fingerprint(
    definingClass = MINIS_EPISODE_SWITCH_INTERSTITIAL_CONFIG,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "Ljava/util/List;", "Ljava/util/List;", "I", "Z", "Z", "I"),
)

internal object MinisRewardAdDelegateDidExitFingerprint : Fingerprint(
    name = "didExit",
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("rewardAdDelegate, didExit info=", "minis.rewardedVideoAdClose"),
)

internal object MinisInterstitialAdDelegateDidExitFingerprint : Fingerprint(
    name = "didExit",
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("rewardAdDelegate, didExit info=", "minis.interstitialAdClose"),
)

internal object GmtRewardAdManagerStartFingerprint : Fingerprint(
    name = "start",
    returnType = "V",
    parameters = listOf(
        "Z",
        "Ljava/util/HashMap;",
        "Ljava/util/HashMap;",
        "Ljava/util/HashMap;",
        "Ljava/util/List;",
    ),
    strings = listOf("start, state.shouldLoadADData(): ", "____local_prefix_default"),
)

internal object GmtRewardAdManagerShowFingerprint : Fingerprint(
    name = "show",
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            name = "startByCacheKey",
            parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
        ),
    ),
)
