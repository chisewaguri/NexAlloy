package io.github.nexalloy.morphe.picsart

import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.InstructionLocation.MatchAfterWithin
import io.github.nexalloy.morphe.findMethodDirect
import io.github.nexalloy.morphe.methodCall
import io.github.nexalloy.morphe.string

internal const val PHOTO_WATERMARK = "effects/effects_watermark.png"
internal const val VIDEO_WATERMARK = "video/video_watermark_config.json"

internal object AdsDisabledFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("ad_remover_enabled", "ads_force_disabled"),
)

internal val subscriptionConstructor = findMethodDirect {
    Fingerprint(name = "<init>", strings = listOf("subscriptionMarket"))().also {
        check(it.paramTypes.firstOrNull()?.descriptor == "Z")
    }
}

private fun watermarkAssetLoader(path: String) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string(path),
        methodCall(
            parameters = listOf("Ljava/lang/String;", "L"),
            returnType = "Ljava/lang/Object;",
            location = MatchAfterWithin(2),
        ),
    ),
)

internal val photoWatermarkLoader = findMethodDirect {
    watermarkAssetLoader(PHOTO_WATERMARK).instructionMatches.last().instruction.methodRef!!
}

internal val videoWatermarkLoader = findMethodDirect {
    watermarkAssetLoader(VIDEO_WATERMARK).instructionMatches.last().instruction.methodRef!!
}
