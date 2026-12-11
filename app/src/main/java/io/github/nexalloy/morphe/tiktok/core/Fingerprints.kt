package io.github.nexalloy.morphe.tiktok.core

import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.findMethodListDirect
import io.github.nexalloy.morphe.parameters
import io.github.nexalloy.morphe.returns
import org.luckypray.dexkit.query.enums.StringMatchType

private const val PHOTO_MODE_IMAGE_INFO = "Lcom/ss/android/ugc/aweme/feed/model/PhotoModeImageInfo;"
private const val PHOTO_MODE_IMAGE_URL = "Lcom/ss/android/ugc/aweme/feed/model/PhotoModeImageUrlModel;"
private const val URL_MODEL = "Lcom/ss/android/ugc/aweme/base/model/UrlModel;"
private const val VIDEO = "Lcom/ss/android/ugc/aweme/feed/model/Video;"

internal object VideoEngineSetLoopingFingerprint : Fingerprint(
    definingClass = "Lcom/ss/ttvideoengine/TTVideoEngine;",
    name = "setLooping",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object AclCommonShareCodeFingerprint : Fingerprint(
    name = "getCode",
    returnType = "I",
    parameters = emptyList(),
    custom = { declaredClass { className(".ACLCommonShare", StringMatchType.EndsWith) } },
)

internal object AclCommonShareShowTypeFingerprint : Fingerprint(
    name = "getShowType",
    returnType = "I",
    parameters = emptyList(),
    custom = { declaredClass { className(".ACLCommonShare", StringMatchType.EndsWith) } },
)

internal object AclCommonShareTranscodeFingerprint : Fingerprint(
    name = "getTranscode",
    returnType = "I",
    parameters = emptyList(),
    custom = { declaredClass { className(".ACLCommonShare", StringMatchType.EndsWith) } },
)

internal object PhotoModeImageInfoGetImageListFingerprint : Fingerprint(
    definingClass = PHOTO_MODE_IMAGE_INFO,
    name = "getImageList",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object PhotoModeImageInfoGetImagePostCoverFingerprint : Fingerprint(
    definingClass = PHOTO_MODE_IMAGE_INFO,
    name = "getImagePostCover",
    returnType = PHOTO_MODE_IMAGE_URL,
    parameters = emptyList(),
)

internal object VideoGetDownloadAddrFingerprint : Fingerprint(
    definingClass = VIDEO,
    name = "getDownloadAddr",
    returnType = URL_MODEL,
    parameters = emptyList(),
)

internal object VideoGetDownloadNoWatermarkAddrFingerprint : Fingerprint(
    definingClass = VIDEO,
    name = "getDownloadNoWatermarkAddr",
    returnType = URL_MODEL,
    parameters = emptyList(),
)

internal object UrlModelGetUrlListFingerprint : Fingerprint(
    definingClass = URL_MODEL,
    name = "getUrlList",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal val awemeVideoWatermarkFlagMethods = findMethodListDirect {
    findMethod {
        matcher {
            declaredClass("com.ss.android.ugc.trill.download.protocol.watermark.AwemeVideoWaterMarkAbilityProtocol")
            returns("Z")
            parameters()
        }
    }
}

internal object ClearModeOnDisplayAddedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf("[onDisplayAdded]"),
    custom = { declaredClass { className(".ClearModePanelComponent", StringMatchType.EndsWith) } },
)

internal object ClearModeOnDisplayRemovedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf("[onDisplayRemoved]"),
    custom = { declaredClass { className(".ClearModePanelComponent", StringMatchType.EndsWith) } },
)
