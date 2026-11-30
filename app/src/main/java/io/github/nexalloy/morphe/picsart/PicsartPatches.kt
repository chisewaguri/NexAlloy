package io.github.nexalloy.morphe.picsart

import android.graphics.Bitmap
import de.robv.android.xposed.XC_MethodReplacement.returnConstant
import io.github.nexalloy.hookMethod
import io.github.nexalloy.patch
import org.json.JSONObject

private val HideAds = patch(
    name = "Hide ads",
    description = "Disables Picsart banner and interstitial ads controlled by the app's shared ad gate.",
) {
    AdsDisabledFingerprint.hookMethod(returnConstant(true))
}

private val UnlockPremium = patch(
    name = "Unlock local Premium",
    description = "Sets Picsart's local subscription flag. Server-validated features still require a subscription.",
) {
    ::subscriptionConstructor.hookMethod {
        before { it.args[0] = true }
    }
}

private val RemoveExportWatermark = patch(
    name = "Remove export watermark",
    description = "Removes the built-in watermark from local photo and video exports.",
) {
    val photoLoader = ::photoWatermarkLoader.method
    val videoLoader = ::videoWatermarkLoader.method
    val videoConfig = appContext.assets.open(VIDEO_WATERMARK).bufferedReader().use {
        JSONObject(it.readText()).put("enabled", false).toString().encodeToByteArray()
    }

    photoLoader.hookMethod {
        before {
            if (it.args[0] == PHOTO_WATERMARK) {
                it.result = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
            }
        }
    }
    videoLoader.hookMethod {
        before {
            if (it.args[0] == VIDEO_WATERMARK) it.result = videoConfig.inputStream()
        }
    }
}

val PicsartPatches = arrayOf(HideAds, UnlockPremium, RemoveExportWatermark)
