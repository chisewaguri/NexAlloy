package io.github.nexalloy.morphe.capcut

import io.github.nexalloy.RequireAppVersion
import io.github.nexalloy.morphe.AccessFlags
import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.Opcode
import io.github.nexalloy.morphe.accessFlags
import io.github.nexalloy.morphe.fieldAccess
import io.github.nexalloy.morphe.findMethodDirect
import io.github.nexalloy.morphe.findMethodListDirect
import io.github.nexalloy.morphe.methodCall
import io.github.nexalloy.morphe.parameters
import io.github.nexalloy.morphe.returns
import org.luckypray.dexkit.query.enums.StringMatchType

private const val AD_CONFIG = "Lcom/vega/adapi/config/"
private const val BENEFIT_RESOURCE = "Lcom/lemon/lv/clipmonetize/wrapper/BenefitResource;"
private const val BUSINESS_MANAGER = "Lcom/lemon/lv/clipmonetize/wrapper/BusinessManager;"
private const val PAY_STRATEGY = "Lcom/lemon/lv/clipmonetize/data/PayStrategy;"
private const val VIP_STATE = "Lcom/lemon/lv/clipmonetize/data/VipState;"
private const val SUBSCRIBE_API = "Lcom/vega/subscribe/SubscribeApi;"
private const val SUBSCRIBE_IMPL = "Lcom/vega/subscribe/SubscribeImpl;"
private const val PAY_VIP_IMPL = "Lcom/lemon/editor/proxy/PayVipImpl;"
private const val VIP_SUBSCRIBE_MANAGER = "Lcom/vega/subscribe/VipSubscribeManager;"
private const val VIP_STATUS = "Lcom/vega/subscribe/VipSubscribeManager\$VipStatus;"
private const val SUBSCRIPTION_USER_INFO = "Lcom/vega/subscribe/api/SubscriptionUserInfo;"
private const val CHECKER_CONTEXT = "Lcom/vega/subscription/core/checker/CheckerContext;"
private const val CONTINUATION = "Lkotlin/coroutines/Continuation;"
private const val COMMERCE_INFO = "Lcom/vega/draft/data/template/CommerceInfo;"
private const val CUT_SAME_VM = "Lcom/vega/libcutsame/viewmodel/CutSamePurchaseViewModel;"
private const val GENERAL_PAID_EXPORT = "Lcom/vega/subscriptionapi/biz/function/IGeneralTemplatePaidExportFunction;"
private const val BUSINESS_PAID_EXPORT = "Lcom/vega/subscriptionapi/biz/function/IBusinessTemplateExportFunction;"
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

internal object VipStateIsAnyVip : Fingerprint(
    definingClass = VIP_STATE,
    name = "isAnyVIP",
    returnType = "Z",
    parameters = emptyList(),
)

internal object BusinessManagerGetVipState : Fingerprint(
    definingClass = BUSINESS_MANAGER,
    returnType = VIP_STATE,
    parameters = emptyList(),
)

// 20.7.0 replaced the separate VIP level checks below with this one.
@RequireAppVersion(minVersion = "20.7.0")
internal object BusinessManagerHasRight : Fingerprint(
    definingClass = BUSINESS_MANAGER,
    returnType = "Z",
    parameters = listOf(
        "Lcom/lemon/lv/clipmonetize/data/RightType;",
        "Lcom/lemon/lv/clipmonetize/data/RightLevel;",
    ),
)

@RequireAppVersion(maxVersion = "20.6.99")
internal object BusinessManagerIsAnyVip : Fingerprint(
    definingClass = BUSINESS_MANAGER,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = VIP_STATE, name = "isAnyVIP", returnType = "Z"),
    ),
)

@RequireAppVersion(maxVersion = "20.6.99")
internal object BusinessManagerIsSvip : Fingerprint(
    definingClass = BUSINESS_MANAGER,
    returnType = "Z",
    parameters = listOf("Z"),
    filters = listOf(
        fieldAccess(definingClass = VIP_STATE, name = "SVIP", opcode = Opcode.SGET_OBJECT),
        fieldAccess(definingClass = VIP_STATE, name = "SSVIP", opcode = Opcode.SGET_OBJECT),
    ),
)

@RequireAppVersion(maxVersion = "20.6.99")
internal object BusinessManagerIsSsvip : Fingerprint(
    definingClass = BUSINESS_MANAGER,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(BUSINESS_MANAGER),
    filters = listOf(
        fieldAccess(definingClass = VIP_STATE, name = "SSVIP", opcode = Opcode.SGET_OBJECT),
    ),
)

internal object SubscriptionUserInfoGetFlag : Fingerprint(
    definingClass = SUBSCRIPTION_USER_INFO,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = SUBSCRIPTION_USER_INFO, name = "flag", opcode = Opcode.IGET_BOOLEAN),
    ),
)

internal object VipSubscribeManagerLoadStatus : Fingerprint(
    definingClass = VIP_SUBSCRIBE_MANAGER,
    returnType = VIP_STATUS,
    parameters = emptyList(),
    strings = listOf("_key_vip_status"),
)

internal val SubscribeImplIsSvip = findMethodDirect {
    Fingerprint(
        definingClass = SUBSCRIBE_IMPL,
        returnType = "Z",
        parameters = emptyList(),
        filters = listOf(
            fieldAccess(definingClass = VIP_SUBSCRIBE_MANAGER, type = VIP_STATUS, opcode = Opcode.SGET_OBJECT),
        ),
    ).matchAll().single { match ->
        val distinctStatusFields = match.method.usingFields
            .filter { it.field.declaredClass.descriptor == VIP_STATUS }
            .map { it.field.name }
            .distinct()
        distinctStatusFields.size == 2 &&
            match.method.invokes.none { it.declaredClass?.descriptor == "Lcom/vega/subscribe/VipInitHelper;" }
    }.method
}

internal val PayVipImplIsSvip = findMethodDirect {
    val targetName = SubscribeImplIsSvip().name
    Fingerprint(
        definingClass = PAY_VIP_IMPL,
        returnType = "Z",
        parameters = emptyList(),
        filters = listOf(
            methodCall(definingClass = SUBSCRIBE_API, name = targetName, returnType = "Z"),
        ),
    ).match().method
}

internal object TemplateBreakDomainE : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/domain/TemplateBreakDomain;",
    name = "e",
    returnType = "Z",
    parameters = listOf("Lcom/vega/container/session/core/ISession;", "Ljava/lang/String;"),
)

internal object LoginCheckerE : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/checker/LoginChecker;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(CHECKER_CONTEXT, "Z", CONTINUATION),
)

internal object VipExportCheckerE : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/checker/VipExportChecker;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(CHECKER_CONTEXT, "Z", CONTINUATION),
)

internal object VipFeatureUseCheckerE : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/checker/VipFeatureUseChecker;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(CHECKER_CONTEXT, "Z", CONTINUATION),
)

internal object VipFeaturePayCheckerE : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/checker/VipFeaturePayChecker;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(CHECKER_CONTEXT, "Z", CONTINUATION),
)

internal object FeatureUseCheckerE : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/checker/FeatureUseChecker;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(CHECKER_CONTEXT, "Z", CONTINUATION),
)

internal object GoodsAccessCheckerE : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/checker/GoodsAccessChecker;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(CHECKER_CONTEXT, "Z", CONTINUATION),
)

internal val CutSameHasPaidExport = findMethodDirect {
    Fingerprint(
        definingClass = CUT_SAME_VM,
        returnType = "Z",
        parameters = emptyList(),
        filters = listOf(fieldAccess(type = GENERAL_PAID_EXPORT, opcode = Opcode.IGET_OBJECT)),
    ).matchAll().single { match ->
        match.method.usingFields.none { it.field.type.descriptor == BUSINESS_PAID_EXPORT }
    }.method
}

internal object CutSameHasBusinessExport : Fingerprint(
    definingClass = CUT_SAME_VM,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(type = GENERAL_PAID_EXPORT, opcode = Opcode.IGET_OBJECT),
        fieldAccess(type = BUSINESS_PAID_EXPORT, opcode = Opcode.IGET_OBJECT),
    ),
)

internal object CutSameIsPaidTemplate : Fingerprint(
    definingClass = CUT_SAME_VM,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = COMMERCE_INFO, name = "isPaidExportTemplate", returnType = "Z"),
        methodCall(definingClass = COMMERCE_INFO, name = "isPaidExportBusinessTemplate", returnType = "Z"),
    ),
)

internal object WatermarkSceneAllowed : Fingerprint(
    definingClass = WATERMARK_FUNCTION,
    returnType = "Z",
    parameters = listOf(WATERMARK_SCENE),
    strings = listOf(
        "scene_function_export_without_watermark",
        "scene_template_export_without_watermark",
    ),
)

internal object WatermarkSubscribeAllows : Fingerprint(
    definingClass = WATERMARK_FUNCTION,
    returnType = "Z",
    parameters = listOf(BENEFIT_RESOURCE),
    filters = listOf(
        methodCall(definingClass = PAY_STRATEGY, name = "getSubscribeStrategy"),
        fieldAccess(definingClass = VIP_STATE, name = "VIP", opcode = Opcode.SGET_OBJECT),
    ),
)

internal object WatermarkRewardAllows : Fingerprint(
    definingClass = WATERMARK_FUNCTION,
    returnType = "Z",
    parameters = listOf(BENEFIT_RESOURCE),
    filters = listOf(
        methodCall(definingClass = PAY_STRATEGY, name = "getRewardStrategy"),
    ),
)

internal object WatermarkPayStrategyAllows : Fingerprint(
    definingClass = WATERMARK_FUNCTION,
    returnType = "Z",
    parameters = listOf(BENEFIT_RESOURCE),
    filters = listOf(
        methodCall(definingClass = PAY_STRATEGY, name = "getSubscribeStrategy"),
        fieldAccess(
            definingClass = "Lcom/vega/subscription/biz/function/WatermarkBusinessFunction\$WhenMappings;",
            opcode = Opcode.SGET_OBJECT,
        ),
    ),
)

internal object WatermarkTemplateRemoveEnabled : Fingerprint(
    definingClass = WATERMARK_FUNCTION,
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("enable_template_remove_watermark"),
)

// Newer builds moved the export resolution entitlement from static export helpers to
// this business function. Forcing it open is what keeps high resolution exports usable.
internal object ResolutionBenefitAllowed : Fingerprint(
    definingClass = "Lcom/vega/subscription/biz/function/ResolutionBusinessFunction;",
    returnType = "Z",
    parameters = listOf(BENEFIT_RESOURCE),
    filters = listOf(
        methodCall(definingClass = PAY_STRATEGY, name = "getSubscribeStrategy"),
        methodCall(definingClass = VIP_STATE, name = "isAnyVIP", returnType = "Z"),
    ),
)

// CapCut 20.0.x keeps the Ultra HD export gates in a class removed in later builds.
// The fingerprints resolve nothing there, so the patch simply stays inert.
@RequireAppVersion(maxVersion = "20.0.99")
internal object UltraHdExportGateC : Fingerprint(
    definingClass = "Lcom/vega/edit/base/utils/TemplateExportUltraHdUtils;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
)

@RequireAppVersion(maxVersion = "20.0.99")
internal object UltraHdExportGateD : Fingerprint(
    definingClass = "Lcom/vega/edit/base/utils/TemplateExportUltraHdUtils;",
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
)

@RequireAppVersion(maxVersion = "20.0.99")
internal object UltraHdExportGateE : Fingerprint(
    definingClass = "Lcom/vega/edit/base/utils/TemplateExportUltraHdUtils;",
    name = "e",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
)

@RequireAppVersion(maxVersion = "20.0.99")
internal object UltraHdExportGateJ : Fingerprint(
    definingClass = "Lcom/vega/edit/base/utils/TemplateExportUltraHdUtils;",
    name = "j",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
)

@RequireAppVersion(maxVersion = "20.0.99")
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
    }.filter { it.isMethod }
}

internal val appLogInstanceMethods = findMethodListDirect {
    findMethod {
        matcher {
            declaredClass("com.bytedance.applog.AppLogInstance", StringMatchType.Equals)
        }
    }
}
