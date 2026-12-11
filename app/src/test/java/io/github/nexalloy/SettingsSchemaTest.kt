package io.github.nexalloy

import io.github.nexalloy.activity.SettingItem
import io.github.nexalloy.activity.buildSettingsSections
import io.github.nexalloy.activity.countActivePatches
import io.github.nexalloy.activity.defaultSettingsState
import io.github.nexalloy.activity.userPatches
import io.github.nexalloy.morphe.pixiv.POPULAR_PICKS_MIN_BOOKMARKS
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SettingsSchemaTest {
    @Test
    fun instagramHomeModeMapsCleanlyToPatchKeysAndSubOptions() {
        val ig = appPatchConfigurations.single { it.packageName == "com.instagram.android" }
        val sections = buildSettingsSections(ig)
        val homeSection = sections.first { it.title == "Home feed" }
        val mode = homeSection.items.first() as SettingItem.ModeSelector
        val reposts = homeSection.items.filterIsInstance<SettingItem.Toggle>().first { it.key == "Hide reposts on Home" }
        val suggested = homeSection.items.filterIsInstance<SettingItem.Toggle>().first { it.key == "Hide suggested home content" }

        val defaultState = defaultSettingsState(ig)
        assertEquals("default", mode.readSelected(defaultState))
        assertTrue(reposts.visibleWhen(defaultState))
        assertTrue(suggested.visibleWhen(defaultState))

        val followingState = defaultState.withBooleans(mode.writeSelected("following"))
        assertEquals("following", mode.readSelected(followingState))
        assertTrue(followingState.bool("Following-only home feed"))
        assertTrue(followingState.bool("Hide suggested home content"))
        assertTrue(followingState.bool("Hide suggested accounts on Home"))
        assertFalse(followingState.bool("Disable home feed"))
        assertTrue(reposts.visibleWhen(followingState))
        assertFalse(suggested.visibleWhen(followingState))

        val hiddenState = followingState.withBooleans(mode.writeSelected("hidden"))
        assertEquals("hidden", mode.readSelected(hiddenState))
        assertTrue(hiddenState.bool("Disable home feed"))
        assertFalse(hiddenState.bool("Following-only home feed"))
        assertFalse(reposts.visibleWhen(hiddenState))
        assertFalse(suggested.visibleWhen(hiddenState))
    }

    @Test
    fun pixivChoiceAppearsOnlyWhenFreePopularSearchIsEnabled() {
        val pixiv = appPatchConfigurations.single { it.packageName == "jp.pxv.android" }
        val sections = buildSettingsSections(pixiv)
        val choice = sections.flatMap { it.items }
            .filterIsInstance<SettingItem.Choice>()
            .single { it.key == POPULAR_PICKS_MIN_BOOKMARKS }

        val defaultState = defaultSettingsState(pixiv)
        assertTrue(choice.visibleWhen(defaultState))

        val disabledState = defaultState.withBooleans(mapOf("Free popular search" to false))
        assertFalse(choice.visibleWhen(disabledState))
    }

    @Test
    fun everyUserPatchInEveryAppIsCoveredBySections() {
        for (app in appPatchConfigurations) {
            val sections = buildSettingsSections(app)
            val toggleKeys = sections.flatMap { it.items }
                .filterIsInstance<SettingItem.Toggle>()
                .map { it.key }
                .toSet()
            val modeKeys = sections.flatMap { it.items }
                .filterIsInstance<SettingItem.ModeSelector>()
                .flatMap { selector -> selector.options.flatMap { selector.writeSelected(it.id).keys } }
                .toSet()
            val covered = toggleKeys + modeKeys
            for (patch in app.userPatches()) {
                assertTrue(
                    patch.name in covered,
                    "${app.appName} patch '${patch.name}' is missing from settings schema"
                )
            }
        }
    }

    @Test
    fun activePatchCountMatchesEnabledUserPatches() {
        val ig = appPatchConfigurations.single { it.packageName == "com.instagram.android" }
        val defaults = defaultSettingsState(ig)
        // Only Hide ads defaults to true in InstagramPatches.
        assertEquals(1, countActivePatches(ig, defaults))
        val updated = defaults.withBooleans(mapOf("Hide Reels" to true, "Hide reposts on Home" to true))
        assertEquals(3, countActivePatches(ig, updated))
    }
}
