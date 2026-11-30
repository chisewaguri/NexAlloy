package io.github.nexalloy.morphe.capcut

import io.github.nexalloy.morphe.AccessFlags
import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.accessFlags
import io.github.nexalloy.morphe.findMethodListDirect
import io.github.nexalloy.morphe.returns
import org.luckypray.dexkit.query.enums.StringMatchType

private const val AD_CONFIG = "Lcom/vega/adapi/config/"
private const val BENEFIT_RESOURCE = "Lcom/lemon/lv/clipmonetize/wrapper/BenefitResource;"
private const val WATERMARK_FUNCTION = "Lcom/vega/subscription/biz/function/WatermarkBusinessFunction;"
private const val WATERMARK_SCENE = "Lcom/vega/subscriptionapi/biz/function/WatermarkSceneParams;"

// The ad config classes expose i() as "this placement may serve an ad". False
// turns every gate off, which also drops the rewarded and splash placements.
internal object BaseAdConfigGate : Fingerprint(
    definingClass = "${AD_CONFIG}BaseAdConfigData;",
    name = "i",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SplashAdConfigGate : Fingerprint(
    definingClass = "${AD_CONFIG}SplashAdConfigData;",
    name = "i",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TemplateRewardAdConfigGate : Fingerprint(
    definingClass = "${AD_CONFIG}TemplateRewardAdConfigData;",
    name = "i",
    returnType = "Z",
    parameters = emptyList(),
)

internal object AiTemplateRewardAdConfigGate : Fingerprint(
    definingClass = "${AD_CONFIG}AITemplateRewardAdConfig;",
    name = "i",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TemplateRewardDistributeAdConfigGate : Fingerprint(
    definingClass = "${AD_CONFIG}TemplateRewardDistributeAdConfigData;",
    name = "i",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TemplateMultiAdConfigGate : Fingerprint(
    definingClass = "${AD_CONFIG}TemplateMultiAdConfig;",
    name = "i",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SplashAdServiceGate : Fingerprint(
    definingClass = "Lcom/vega/business/ad/impl/AdServiceImpl;",
    name = "h",
    returnType = "Z",
    parameters = listOf("Z", "Z"),
)

internal object SubscribeImplIsVip : Fingerprint(
    definingClass = "Lcom/vega/subscribe/SubscribeImpl;",
    name = "isVip",
    returnType = "Z",
    parameters = emptyList(),
)

internal object PayVipImplIsVip : Fingerprint(
    definingClass = "Lcom/lemon/editor/proxy/PayVipImpl;",
    name = "isVip",
    returnType = "Z",
    parameters = emptyList(),
)

internal object VipUserServiceIsVip : Fingerprint(
    definingClass = "Lcom/vega/subscription/legacy/service/VipUserServiceImpl;",
    name = "isVip",
    returnType = "Z",
    parameters = emptyList(),
)

internal object UserVipInfoIsVipUser : Fingerprint(
    definingClass = "Lcom/lm/components/subscribe/config/UserVipInfo;",
    name = "isVipUser",
    returnType = "Z",
    parameters = emptyList(),
)

internal object UserVipInfoGetFlag : Fingerprint(
    definingClass = "Lcom/lm/components/subscribe/config/UserVipInfo;",
    name = "getFlag",
    returnType = "Z",
    parameters = emptyList(),
)

internal object UserDetailInfoIsVipUser : Fingerprint(
    definingClass = "Lcom/lemon/lv/clipmonetize/data/UserDetailInfo;",
    name = "isVipUser",
    returnType = "Z",
    parameters = emptyList(),
)

internal object UserDetailInfoGetFlag : Fingerprint(
    definingClass = "Lcom/lemon/lv/clipmonetize/data/UserDetailInfo;",
    name = "getFlag",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TemplateBreakDomainE : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/domain/TemplateBreakDomain;",
    name = "e",
    returnType = "Z",
    parameters = listOf("Lcom/vega/container/session/core/ISession;", "Ljava/lang/String;"),
)

internal object LoginCheckerE : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/checker/LoginChecker;",
    name = "e",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vega/subscription/core/checker/CheckerContext;",
        "Z",
        "Lkotlin/coroutines/Continuation;",
    ),
)

internal object CutSameHasPaidExport : Fingerprint(
    definingClass = "Lcom/vega/libcutsame/viewmodel/CutSamePurchaseViewModel;",
    name = "P6",
    returnType = "Z",
    parameters = emptyList(),
)

internal object CutSameHasBusinessExport : Fingerprint(
    definingClass = "Lcom/vega/libcutsame/viewmodel/CutSamePurchaseViewModel;",
    name = "S6",
    returnType = "Z",
    parameters = emptyList(),
)

internal object CutSameIsPaidTemplate : Fingerprint(
    definingClass = "Lcom/vega/libcutsame/viewmodel/CutSamePurchaseViewModel;",
    name = "U6",
    returnType = "Z",
    parameters = emptyList(),
)

internal object WatermarkSceneAllowed : Fingerprint(
    definingClass = WATERMARK_FUNCTION,
    name = "P0",
    returnType = "Z",
    parameters = listOf(WATERMARK_SCENE),
)

internal object WatermarkSubscribeAllows : Fingerprint(
    definingClass = WATERMARK_FUNCTION,
    name = "C4",
    returnType = "Z",
    parameters = listOf(BENEFIT_RESOURCE),
)

internal object WatermarkRewardAllows : Fingerprint(
    definingClass = WATERMARK_FUNCTION,
    name = "v4",
    returnType = "Z",
    parameters = listOf(BENEFIT_RESOURCE),
)

internal object WatermarkPayStrategyAllows : Fingerprint(
    definingClass = WATERMARK_FUNCTION,
    name = "x4",
    returnType = "Z",
    parameters = listOf(BENEFIT_RESOURCE),
)

internal object WatermarkTemplateRemoveEnabled : Fingerprint(
    definingClass = WATERMARK_FUNCTION,
    name = "I3",
    returnType = "Z",
    parameters = emptyList(),
)

// Newer builds moved the export resolution entitlement from static export helpers to
// this business function. Forcing it open is what keeps high resolution exports usable.
internal object ResolutionBenefitAllowed : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/function/ResolutionBusinessFunction;",
    name = "w4",
    returnType = "Z",
    parameters = listOf(BENEFIT_RESOURCE),
)

// CapCut 20.0.x keeps the Ultra HD export gates in a class removed in later builds.
// The fingerprints resolve nothing there, so the patch simply stays inert.
internal object UltraHdExportGateC : Fingerprint(
    definingClass = "Lcom/vega/edit/base/utils/TemplateExportUltraHdUtils;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
)

internal object UltraHdExportGateD : Fingerprint(
    definingClass = "Lcom/vega/edit/base/utils/TemplateExportUltraHdUtils;",
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
)

internal object UltraHdExportGateE : Fingerprint(
    definingClass = "Lcom/vega/edit/base/utils/TemplateExportUltraHdUtils;",
    name = "e",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
)

internal object UltraHdExportGateJ : Fingerprint(
    definingClass = "Lcom/vega/edit/base/utils/TemplateExportUltraHdUtils;",
    name = "j",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
)

internal object UltraHdExportGateQ : Fingerprint(
    definingClass = "Lcom/vega/edit/base/utils/TemplateExportUltraHdUtils;",
    name = "q",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
)

internal val ultraHdExportGates = listOf(
    UltraHdExportGateC,
    UltraHdExportGateD,
    UltraHdExportGateE,
    UltraHdExportGateJ,
    UltraHdExportGateQ,
)

internal val appsflyerDispatchMethods = findMethodListDirect {
    findMethod {
        matcher {
            declaredClass("com.vega.launcher.report.AppsFlyerAnalytics")
            accessFlags(AccessFlags.STATIC)
            returns("V")
        }
    }
}

internal val appLogInstanceMethods = findMethodListDirect {
    findMethod {
        matcher {
            declaredClass("com.bytedance.applog.AppLogInstance", StringMatchType.Equals)
        }
    }
}
