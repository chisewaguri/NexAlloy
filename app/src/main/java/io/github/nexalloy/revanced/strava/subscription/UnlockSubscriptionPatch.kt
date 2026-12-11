package io.github.nexalloy.revanced.strava.subscription

import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedHelpers
import io.github.nexalloy.hookMethod
import io.github.nexalloy.patch

// AccessibleProduct bitmasks: STRAVA = 1, RUNNA = 2, STRAVA_AND_RUNNA = 3.
private const val FULL_PRODUCT_ACCESS_BITFIELD = 3

val UnlockSubscription = patch(
    name = "Unlock subscription features",
    description = "Unlocks local subscriber checks for routes, maps, training charts, Quick Edit, and shareables. " +
        "Server-computed subscriber data still requires a subscription.",
) {
    val paidState = runCatching {
        val stateClass = XposedHelpers.findClass(
            "com.strava.subscriptions.data.models.SubscriptionState",
            classLoader,
        )
        stateClass.getField("PAID").get(null)
    }.getOrNull()

    val fullProductAccess = runCatching {
        val accessClass = XposedHelpers.findClass(
            "com.strava.subscriptions.data.models.StravaProductAccess",
            classLoader,
        )
        accessClass.getMethod("box-impl", Int::class.javaPrimitiveType)
            .invoke(null, FULL_PRODUCT_ACCESS_BITFIELD)
    }.getOrNull()

    GetSubscribedFingerprint.hookMethod(XC_MethodReplacement.returnConstant(true))
    GetSubscriptionResponseStatusFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant("PAID"),
    )
    GetSubscriptionResponseProductAccessFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(FULL_PRODUCT_ACCESS_BITFIELD),
    )

    // Cached Room DB reads return SubscriptionDetail directly without going through SubscriptionDetailResponse.
    SubscriptionDetailIsPremiumFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(true),
    )
    SubscriptionDetailIsFreeFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    SubscriptionDetailIsEndedFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    SubscriptionDetailIsInPreviewFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    SubscriptionDetailIsPreviewExpiredFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    if (paidState != null) {
        SubscriptionDetailGetStateFingerprint.memberOrNull?.hookMethod(
            XC_MethodReplacement.returnConstant(paidState),
        )
    }
    if (fullProductAccess != null) {
        SubscriptionDetailGetProductAccessFingerprint.memberOrNull?.hookMethod(
            XC_MethodReplacement.returnConstant(fullProductAccess),
        )
    }

    StravaProductAccessHasAccessFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(true),
    )
    StravaProductAccessHasAnyAccessFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(true),
    )
    StravaProductAccessHasNoAccessFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )

    SubscriptionPrefsIsPremiumFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(true),
    )
    SubscriptionPrefsIsInPreviewFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    SubscriptionPrefsIsTrialEligibleFingerprint.memberOrNull?.hookMethod(
        XC_MethodReplacement.returnConstant(false),
    )
    if (fullProductAccess != null) {
        SubscriptionPrefsProductAccessFingerprint.memberOrNull?.hookMethod(
            XC_MethodReplacement.returnConstant(fullProductAccess),
        )
    }

    QuickEditHasAccessFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(true))
    RouteBuilderManualModeAccessFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(true))
    PowerProfile8WeeksAccessFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(true))
    PowerProfileCustomTimeframeAccessFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(true))
    SegmentLeaderboardIsPremiumFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(true))
    MonthlyTotalsIsSubscriberFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(true))
    RecordingScreenIsSubscriberFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(true))
    MapPromptBannerIsSubscriberFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(true))
    ShareableLocalAssetIsSubscribedFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(true))
    ShareableServerIsSubscriberOnlyFingerprint.memberOrNull?.hookMethod(XC_MethodReplacement.returnConstant(false))
}
