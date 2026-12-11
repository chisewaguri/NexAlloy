package io.github.nexalloy.revanced.strava.subscription

import io.github.nexalloy.RequireAppVersion
import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.Opcode
import io.github.nexalloy.morphe.opcode

private const val SUB_DETAIL_RESPONSE = "Lcom/strava/subscriptions/api/models/SubscriptionDetailResponse;"
private const val SUB_DETAIL = "Lcom/strava/subscriptions/data/models/SubscriptionDetail;"
private const val SUB_STATE = "Lcom/strava/subscriptions/data/models/SubscriptionState;"
private const val PRODUCT_ACCESS = "Lcom/strava/subscriptions/data/models/StravaProductAccess;"
private const val ACCESSIBLE_PRODUCT = "Lcom/strava/subscriptions/data/models/AccessibleProduct;"

internal object GetSubscribedFingerprint : Fingerprint(
    definingClass = SUB_DETAIL_RESPONSE,
    name = "getSubscribed",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(opcode(Opcode.IGET_BOOLEAN)),
)

internal object GetSubscriptionResponseStatusFingerprint : Fingerprint(
    definingClass = SUB_DETAIL_RESPONSE,
    name = "getStatus",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object GetSubscriptionResponseProductAccessFingerprint : Fingerprint(
    definingClass = SUB_DETAIL_RESPONSE,
    name = "getProductAccess",
    returnType = "Ljava/lang/Integer;",
    parameters = emptyList(),
)

internal object SubscriptionDetailIsPremiumFingerprint : Fingerprint(
    definingClass = SUB_DETAIL,
    name = "isPremium",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SubscriptionDetailIsFreeFingerprint : Fingerprint(
    definingClass = SUB_DETAIL,
    name = "isFree",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SubscriptionDetailIsEndedFingerprint : Fingerprint(
    definingClass = SUB_DETAIL,
    name = "isEnded",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SubscriptionDetailIsInPreviewFingerprint : Fingerprint(
    definingClass = SUB_DETAIL,
    name = "isInSubscriptionPreview",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SubscriptionDetailIsPreviewExpiredFingerprint : Fingerprint(
    definingClass = SUB_DETAIL,
    name = "isSubscriptionPreviewExpired",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SubscriptionDetailGetStateFingerprint : Fingerprint(
    definingClass = SUB_DETAIL,
    name = "getState",
    returnType = SUB_STATE,
    parameters = emptyList(),
)

internal object SubscriptionDetailGetProductAccessFingerprint : Fingerprint(
    definingClass = SUB_DETAIL,
    returnType = PRODUCT_ACCESS,
    parameters = emptyList(),
    custom = { name("getProductAccess", org.luckypray.dexkit.query.enums.StringMatchType.StartsWith) },
)

internal object StravaProductAccessHasAccessFingerprint : Fingerprint(
    definingClass = PRODUCT_ACCESS,
    name = "hasAccess-impl",
    returnType = "Z",
    parameters = listOf("I", ACCESSIBLE_PRODUCT),
)

internal object StravaProductAccessHasAnyAccessFingerprint : Fingerprint(
    definingClass = PRODUCT_ACCESS,
    name = "getHasAnyAccess-impl",
    returnType = "Z",
    parameters = listOf("I"),
)

internal object StravaProductAccessHasNoAccessFingerprint : Fingerprint(
    definingClass = PRODUCT_ACCESS,
    name = "getHasNoAccess-impl",
    returnType = "Z",
    parameters = listOf("I"),
)

internal object SubscriptionPrefsSaveDetailFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(SUB_DETAIL),
    custom = {
        declaredClass {
            addMethod {
                name = "isPremium"
                returnType = "boolean"
                paramCount = 0
            }
            addMethod {
                name = "isInPreview"
                returnType = "boolean"
                paramCount = 0
            }
            addMethod {
                name = "isTrialEligible"
                returnType = "boolean"
                paramCount = 0
            }
        }
    },
)

internal object SubscriptionPrefsIsPremiumFingerprint : Fingerprint(
    classFingerprint = SubscriptionPrefsSaveDetailFingerprint,
    name = "isPremium",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SubscriptionPrefsIsInPreviewFingerprint : Fingerprint(
    classFingerprint = SubscriptionPrefsSaveDetailFingerprint,
    name = "isInPreview",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SubscriptionPrefsIsTrialEligibleFingerprint : Fingerprint(
    classFingerprint = SubscriptionPrefsSaveDetailFingerprint,
    name = "isTrialEligible",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SubscriptionPrefsProductAccessFingerprint : Fingerprint(
    classFingerprint = SubscriptionPrefsSaveDetailFingerprint,
    returnType = PRODUCT_ACCESS,
    parameters = emptyList(),
)

internal object QuickEditHasAccessFingerprint : Fingerprint(
    definingClass = "Lcom/strava/activitysave/quickedit/data/QuickEditFeatureGater;",
    name = "getHasAccessToQuickEdit",
    returnType = "Z",
    parameters = emptyList(),
)

internal object RouteBuilderManualModeAccessFingerprint : Fingerprint(
    definingClass = "Lcom/strava/routebuilder/models/RouteControlsState\$EditControlsState;",
    name = "getHasAccessToManualMode",
    returnType = "Z",
    parameters = emptyList(),
)

internal object PowerProfile8WeeksAccessFingerprint : Fingerprint(
    definingClass = "Lcom/strava/powerprofile/models/PowerProfileViewModelState;",
    name = "getHasAccessTo8Weeks",
    returnType = "Z",
    parameters = emptyList(),
)

internal object PowerProfileCustomTimeframeAccessFingerprint : Fingerprint(
    definingClass = "Lcom/strava/powerprofile/models/PowerProfileViewModelState;",
    name = "getHasAccessToCustomTimeframe",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SegmentLeaderboardIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/strava/segments/data/SegmentLeaderboard;",
    name = "isPremium",
    returnType = "Z",
    parameters = emptyList(),
)

internal object MonthlyTotalsIsSubscriberFingerprint : Fingerprint(
    definingClass = "Lcom/strava/monthlystats/data/MonthlyTotalsData;",
    name = "isSubscriber",
    returnType = "Z",
    parameters = emptyList(),
)

internal object RecordingScreenIsSubscriberFingerprint : Fingerprint(
    definingClass = "Lcom/strava/recordingui/presentation/models/RecordingScreenViewModelState;",
    name = "isSubscriber",
    returnType = "Z",
    parameters = emptyList(),
)

internal object MapPromptBannerIsSubscriberFingerprint : Fingerprint(
    definingClass = "Lcom/strava/recording/data/MapPromptBannerData;",
    name = "isSubscriber",
    returnType = "Z",
    parameters = emptyList(),
)

internal object ShareableLocalAssetIsSubscribedFingerprint : Fingerprint(
    definingClass = "Lcom/strava/sharing/domain/models/LocalAssetData;",
    name = "isSubscribed",
    returnType = "Z",
    parameters = emptyList(),
)

@RequireAppVersion(minVersion = "493.0")
internal object ShareableServerIsSubscriberOnlyFingerprint : Fingerprint(
    definingClass = "Lcom/strava/sharing/domain/models/ServerShareable;",
    name = "isSubscriberOnly",
    returnType = "Z",
    parameters = emptyList(),
)
