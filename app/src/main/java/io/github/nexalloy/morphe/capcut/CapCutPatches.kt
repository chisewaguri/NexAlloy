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
    description = "Reports the signed-in account as a VIP. Features that the server checks can still refuse.",
) {
    SubscribeImplIsVip.hookMethod(returnConstant(true))
    PayVipImplIsVip.hookMethod(returnConstant(true))
    VipUserServiceIsVip.hookMethod(returnConstant(true))
    UserVipInfoIsVipUser.memberOrNull?.hookMethod(returnConstant(true))
    UserVipInfoGetFlag.memberOrNull?.hookMethod(returnConstant(true))
    UserDetailInfoIsVipUser.memberOrNull?.hookMethod(returnConstant(true))
    UserDetailInfoGetFlag.memberOrNull?.hookMethod(returnConstant(true))
}

val UnlockPremiumTemplates = patch(
    name = "Unlock Premium Templates",
    description = "Treats paid templates as usable and skips the login and purchase gate before a template export.",
) {
    CutSameHasPaidExport.memberOrNull?.hookMethod(returnConstant(true))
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
    ::appsflyerDispatchMethods.dexMethodList.forEach { it.hookMethod(DO_NOTHING) }
    ::appLogInstanceMethods.dexMethodList
        .filter { method ->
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
