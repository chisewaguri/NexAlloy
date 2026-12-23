package io.github.nexalloy.morphe.capcut

import de.robv.android.xposed.XC_MethodReplacement.DO_NOTHING
import de.robv.android.xposed.XC_MethodReplacement.returnConstant
import de.robv.android.xposed.XposedHelpers
import io.github.nexalloy.hookMethod
import io.github.nexalloy.patch

val HideAds = patch(
    name = "Hide ads",
    description = "Turns off the app's ad placements, including splash, banner and rewarded template ads.",
) {
    listOf(
        BaseAdConfigGate,
        SplashAdConfigGate,
        TemplateRewardAdConfigGate,
        AiTemplateRewardAdConfigGate,
        TemplateRewardDistributeAdConfigGate,
        TemplateMultiAdConfigGate,
        SplashAdServiceGate,
    ).forEach { it.memberOrNull?.hookMethod(returnConstant(false)) }
}

val UnlockPremium = patch(
    name = "Unlock Premium",
    description = "Unlocks local VIP and Pro checks across ClipMonetize and legacy subscription services. Features enforced on CapCut's servers can still refuse.",
) {
    val vipStateClass = runCatching {
        classLoader.loadClass("com.lemon.lv.clipmonetize.data.VipState")
    }.getOrNull()
    val svipState = vipStateClass?.let { runCatching { XposedHelpers.getStaticObjectField(it, "SVIP") }.getOrNull() }

    @Suppress("UNCHECKED_CAST")
    val proVipStatus = runCatching {
        val statusClass = classLoader.loadClass("com.vega.subscribe.VipSubscribeManager\$VipStatus") as Class<out Enum<*>>
        java.lang.Enum.valueOf(statusClass, "TANDANDAN")
    }.getOrNull()

    SubscribeImplIsVip.hookMethod(returnConstant(true))
    PayVipImplIsVip.hookMethod(returnConstant(true))
    VipUserServiceIsVip.hookMethod(returnConstant(true))
    UserVipInfoIsVipUser.memberOrNull?.hookMethod(returnConstant(true))
    UserVipInfoGetFlag.memberOrNull?.hookMethod(returnConstant(true))
    UserDetailInfoIsVipUser.memberOrNull?.hookMethod(returnConstant(true))
    UserDetailInfoGetFlag.memberOrNull?.hookMethod(returnConstant(true))
    VipStateIsAnyVip.memberOrNull?.hookMethod(returnConstant(true))
    BusinessManagerHasRight.memberOrNull?.hookMethod {
        before {
            // A team right describes the workspace, not the account's subscription.
            if ((it.args[0] as Enum<*>).name != "teams") it.result = true
        }
    }
    BusinessManagerIsAnyVip.memberOrNull?.hookMethod(returnConstant(true))
    BusinessManagerIsSvip.memberOrNull?.hookMethod(returnConstant(true))
    BusinessManagerIsSsvip.memberOrNull?.hookMethod(returnConstant(true))
    SubscriptionUserInfoGetFlag.memberOrNull?.hookMethod(returnConstant(true))
    ::SubscribeImplIsSvip.memberOrNull?.hookMethod(returnConstant(true))
    ::PayVipImplIsSvip.memberOrNull?.hookMethod(returnConstant(true))
    if (svipState != null) {
        BusinessManagerGetVipState.memberOrNull?.hookMethod(returnConstant(svipState))
    }
    if (proVipStatus != null) {
        VipSubscribeManagerLoadStatus.memberOrNull?.hookMethod(returnConstant(proVipStatus))
    }

    val passChecker = {
        val checkResult = classLoader.loadClass("com.vega.subscription.core.checker.CheckResult")
        XposedHelpers.newInstance(checkResult, 0, null, null, false)
    }
    listOf(
        VipExportCheckerE,
        VipFeatureUseCheckerE,
        VipFeaturePayCheckerE,
        FeatureUseCheckerE,
        GoodsAccessCheckerE,
    ).forEach { checker ->
        checker.memberOrNull?.hookMethod {
            before { it.result = passChecker() }
        }
    }
}

val UnlockPremiumTemplates = patch(
    name = "Unlock Premium Templates",
    description = "Treats paid templates as usable and skips the login and purchase gate before a template export.",
) {
    ::CutSameHasPaidExport.memberOrNull?.hookMethod(returnConstant(true))
    CutSameHasBusinessExport.memberOrNull?.hookMethod(returnConstant(true))
    CutSameIsPaidTemplate.memberOrNull?.hookMethod(returnConstant(false))
    TemplateBreakDomainE.memberOrNull?.hookMethod(returnConstant(false))
    LoginCheckerE.memberOrNull?.hookMethod {
        before {
            val checkResult = classLoader.loadClass("com.vega.subscription.core.checker.CheckResult")
            it.result = XposedHelpers.newInstance(checkResult, 0, null, null, false)
        }
    }
}

val UnlockUltraHdExport = patch(
    name = "Unlock Ultra HD export",
    description = "Opens the resolution and Ultra HD export entitlement, including the older static export gates.",
) {
    ResolutionBenefitAllowed.memberOrNull?.hookMethod(returnConstant(true))
    ultraHdExportGates.forEach { it.memberOrNull?.hookMethod(returnConstant(true)) }
}

val RemoveWatermark = patch(
    name = "Remove watermark",
    description = "Treats watermark removal as available, so exports skip the subscribe and reward-ad gates.",
) {
    WatermarkSceneAllowed.memberOrNull?.hookMethod(returnConstant(true))
    WatermarkSubscribeAllows.memberOrNull?.hookMethod(returnConstant(true))
    WatermarkRewardAllows.memberOrNull?.hookMethod(returnConstant(true))
    WatermarkPayStrategyAllows.memberOrNull?.hookMethod(returnConstant(true))
    WatermarkTemplateRemoveEnabled.memberOrNull?.hookMethod(returnConstant(true))
}

val BlockTelemetry = patch(
    name = "Block telemetry",
    description = "Drops AppsFlyer and ByteDance AppLog events before they leave the app.",
) {
    ::appsflyerDispatchMethods.dexMethodList
        .filter { it.isMethod }
        .forEach { it.hookMethod(DO_NOTHING) }
    ::appLogInstanceMethods.dexMethodList
        .filter { method ->
            method.isMethod &&
                method.returnTypeName == "V" && (
                method.name.startsWith("onEvent") ||
                    method.name == "onInternalEventV3" ||
                    method.name == "onMiscEvent"
                )
        }
        .forEach { it.hookMethod(DO_NOTHING) }
}

val CapCutPatches = arrayOf(
    HideAds,
    UnlockPremium,
    UnlockPremiumTemplates,
    UnlockUltraHdExport,
    RemoveWatermark,
    BlockTelemetry,
)
