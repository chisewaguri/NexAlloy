package io.github.nexalloy.morphe.tiktok.sticker

import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.findMethodListDirect
import io.github.nexalloy.morphe.returns

private const val STICKER_TEMPLATE_NAME = "com.ss.android.ugc.aweme.im.message.template.card.StickerTemplate"
private const val URL_MODEL = "Lcom/ss/android/ugc/aweme/base/model/UrlModel;"

internal object StickerDetailSheetVisibilityFingerprint : Fingerprint(
    name = "onWindowVisibilityChanged",
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf("sticker_set_name", "save", "share", "use", "report", "close"),
    custom = { declaredClass { superClass("android.widget.LinearLayout") } },
)

internal object StickerDetailSheetBindFingerprint : Fingerprint(
    classFingerprint = StickerDetailSheetVisibilityFingerprint,
    returnType = "V",
    parameters = listOf("L", "Z", "Ljava/lang/String;", "Ljava/util/Map;"),
)

internal object StickerUrlModelGetUrlListFingerprint : Fingerprint(
    definingClass = URL_MODEL,
    name = "getUrlList",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object StickerUrlModelGetUriFingerprint : Fingerprint(
    definingClass = URL_MODEL,
    name = "getUri",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal val dmStickerClickMethods = findMethodListDirect {
    findMethod {
        matcher {
            declaredClass("com.ss.android.ugc.aweme.im.sdk.chat.ui.gif.DefaultStickerClickHandler")
            returns("V")
            paramTypes(null, null, null, STICKER_TEMPLATE_NAME)
        }
    }
}
