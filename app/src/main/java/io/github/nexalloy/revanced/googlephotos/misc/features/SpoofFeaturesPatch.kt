package io.github.nexalloy.revanced.googlephotos.misc.features

import android.content.pm.FeatureInfo
import android.os.Build
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers
import io.github.libxposed.api.XposedInterface
import io.github.nexalloy.hookMethod
import io.github.nexalloy.patch
import java.util.concurrent.atomic.AtomicBoolean

private val spoofInstalled = AtomicBoolean(false)

private val pixelXlBuildInfo = mapOf(
    "BRAND" to "google",
    "MANUFACTURER" to "Google",
    "DEVICE" to "marlin",
    "PRODUCT" to "marlin",
    "MODEL" to "Pixel XL",
    "HARDWARE" to "marlin",
    "BOARD" to "marlin",
    "ID" to "QP1A.191005.007.A3",
    "TAGS" to "release-keys",
    "TYPE" to "user",
    "FINGERPRINT" to "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys",
)

private val pixelXlSystemProperties = mapOf(
    "ro.product.brand" to "google",
    "ro.product.manufacturer" to "Google",
    "ro.product.device" to "marlin",
    "ro.product.name" to "marlin",
    "ro.product.model" to "Pixel XL",
    "ro.product.system.model" to "Pixel XL",
    "ro.product.vendor.model" to "Pixel XL",
    "ro.product.odm.model" to "Pixel XL",
    "ro.build.id" to "QP1A.191005.007.A3",
    "ro.build.tags" to "release-keys",
    "ro.build.type" to "user",
    "ro.build.fingerprint" to "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys",
)

private val featuresToEnable = setOf(
    "com.google.android.apps.photos.NEXUS_PRELOAD",
    "com.google.android.apps.photos.nexus_preload",
)

internal fun spoofedFeatureState(feature: String?): Boolean? {
    if (feature == null) return null
    if (feature in featuresToEnable) return true
    if (feature.startsWith("com.google.android.apps.photos.PIXEL_20") ||
        feature.startsWith("com.google.android.feature.PIXEL_")
    ) {
        return false
    }
    return null
}

context(xposed: XposedInterface)
internal fun installGooglePhotosSpoof(classLoader: ClassLoader) {
    if (!spoofInstalled.compareAndSet(false, true)) return

    val buildClass = Build::class.java
    for ((field, value) in pixelXlBuildInfo) {
        runCatching { XposedHelpers.setStaticObjectField(buildClass, field, value) }
    }

    runCatching {
        val sysProps = classLoader.loadClass("android.os.SystemProperties")
        val propHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val key = param.args.firstOrNull() as? String ?: return
                pixelXlSystemProperties[key]?.let { param.result = it }
            }
        }
        sysProps.getDeclaredMethod("get", String::class.java).hookMethod(propHook)
        sysProps.getDeclaredMethod("get", String::class.java, String::class.java).hookMethod(propHook)
    }

    val hasFeatureHook = object : XC_MethodHook() {
        override fun beforeHookedMethod(param: MethodHookParam) {
            val feature = param.args.firstOrNull() as? String ?: return
            spoofedFeatureState(feature)?.let { param.result = it }
        }
    }

    val appPm = classLoader.loadClass("android.app.ApplicationPackageManager")
    appPm.getDeclaredMethod("hasSystemFeature", String::class.java).hookMethod(hasFeatureHook)
    appPm.getDeclaredMethod("hasSystemFeature", String::class.java, Int::class.javaPrimitiveType)
        .hookMethod(hasFeatureHook)

    runCatching {
        appPm.getDeclaredMethod("getSystemAvailableFeatures").hookMethod {
            after { param ->
                val current = param.result as? Array<FeatureInfo> ?: return@after
                val filtered = current.filterTo(ArrayList(current.size + featuresToEnable.size)) {
                    spoofedFeatureState(it.name) != false
                }
                val existingNames = filtered.mapNotNullTo(HashSet()) { it.name }
                for (name in featuresToEnable) {
                    if (existingNames.add(name)) {
                        filtered.add(FeatureInfo().apply { this.name = name })
                    }
                }
                param.result = filtered.toTypedArray()
            }
        }
    }
}

val SpoofFeaturesPatch = patch(
    name = "Spoof features",
    description = "Spoofs the device as a Pixel XL to unlock unlimited storage and Pixel features.",
) {
    installGooglePhotosSpoof(classLoader)
}