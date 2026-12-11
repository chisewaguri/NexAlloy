package io.github.nexalloy

import io.github.nexalloy.revanced.googlephotos.misc.features.spoofedFeatureState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class GooglePhotosSpoofTest {
    @Test
    fun enablesPixel1PreloadFeatures() {
        assertEquals(true, spoofedFeatureState("com.google.android.apps.photos.NEXUS_PRELOAD"))
        assertEquals(true, spoofedFeatureState("com.google.android.apps.photos.nexus_preload"))
    }

    @Test
    fun disablesNewerPixelPreloadAndExperienceFeatures() {
        val disabled = listOf(
            "com.google.android.apps.photos.PIXEL_2017_PRELOAD",
            "com.google.android.apps.photos.PIXEL_2019_MIDYEAR_PRELOAD",
            "com.google.android.feature.PIXEL_EXPERIENCE",
            "com.google.android.feature.PIXEL_2020_EXPERIENCE",
            "com.google.android.feature.PIXEL_2026_EXPERIENCE",
            "com.google.android.feature.PIXEL_2027_MIDYEAR_EXPERIENCE",
            "com.google.android.feature.PIXEL_2028_EXPERIENCE",
        )
        disabled.forEach { feature ->
            assertEquals(false, spoofedFeatureState(feature), "Expected $feature to be disabled")
        }
    }

    @Test
    fun leavesUnrelatedFeaturesUntouched() {
        assertNull(spoofedFeatureState(null))
        assertNull(spoofedFeatureState("android.hardware.camera"))
        assertNull(spoofedFeatureState("com.google.android.feature.GEMINI_EXPERIENCE"))
        assertNull(spoofedFeatureState("com.google.android.apps.photos.MAGICEDITOR"))
    }
}
