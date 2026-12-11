package io.github.nexalloy.activity

import android.content.SharedPreferences
import io.github.nexalloy.AppPatchInfo
import io.github.nexalloy.Patch
import io.github.nexalloy.morphe.pixiv.POPULAR_PICKS_MIN_BOOKMARKS

internal sealed interface SettingItem {
    val id: String
    val title: String
    val description: String
    val enabledWhen: (SettingsState) -> Boolean
    val visibleWhen: (SettingsState) -> Boolean

    data class Toggle(
        val key: String,
        override val title: String,
        override val description: String,
        val defaultValue: Boolean,
        override val enabledWhen: (SettingsState) -> Boolean = { true },
        override val visibleWhen: (SettingsState) -> Boolean = { true },
    ) : SettingItem {
        override val id: String get() = key
    }

    data class ModeSelector(
        override val id: String,
        override val title: String,
        override val description: String,
        val options: List<ModeOption>,
        val readSelected: (SettingsState) -> String,
        val writeSelected: (String) -> Map<String, Boolean>,
        override val enabledWhen: (SettingsState) -> Boolean = { true },
        override val visibleWhen: (SettingsState) -> Boolean = { true },
    ) : SettingItem

    data class Choice(
        val key: String,
        override val title: String,
        override val description: String,
        val options: List<ChoiceOption>,
        val defaultValue: String,
        override val enabledWhen: (SettingsState) -> Boolean = { true },
        override val visibleWhen: (SettingsState) -> Boolean = { true },
    ) : SettingItem {
        override val id: String get() = key
    }
}

internal data class ModeOption(
    val id: String,
    val label: String,
    val description: String,
)

internal data class ChoiceOption(
    val value: String,
    val label: String,
)

internal data class SettingSection(
    val title: String,
    val items: List<SettingItem>,
)

internal data class SettingsState(
    val booleans: Map<String, Boolean>,
    val strings: Map<String, String> = emptyMap(),
) {
    fun bool(key: String, default: Boolean = false): Boolean = booleans[key] ?: default
    fun string(key: String, default: String = ""): String = strings[key] ?: default

    fun withBooleans(updates: Map<String, Boolean>): SettingsState =
        copy(booleans = booleans + updates)

    fun withString(key: String, value: String): SettingsState =
        copy(strings = strings + (key to value))
}

internal fun AppPatchInfo.userPatches(): List<Patch> =
    patches.filter { it.name.isNotBlank() && !it.name.startsWith("<") }

internal fun defaultSettingsState(appPatchInfo: AppPatchInfo): SettingsState {
    val booleans = appPatchInfo.userPatches().associate { it.name to it.use }
    val strings = if (appPatchInfo.packageName == "jp.pxv.android") {
        mapOf(POPULAR_PICKS_MIN_BOOKMARKS to "0")
    } else {
        emptyMap()
    }
    return SettingsState(booleans = booleans, strings = strings)
}

internal fun readSettingsState(
    appPatchInfo: AppPatchInfo,
    prefs: SharedPreferences,
): SettingsState {
    val defaults = defaultSettingsState(appPatchInfo)
    val booleans = defaults.booleans.mapValues { (key, defaultValue) ->
        prefs.getBoolean(key, defaultValue)
    }
    val strings = defaults.strings.mapValues { (key, defaultValue) ->
        prefs.getString(key, defaultValue) ?: defaultValue
    }
    return SettingsState(booleans = booleans, strings = strings)
}

internal fun writeSettingsState(
    prefs: SharedPreferences,
    state: SettingsState,
) {
    val editor = prefs.edit()
    state.booleans.forEach { (key, value) -> editor.putBoolean(key, value) }
    state.strings.forEach { (key, value) -> editor.putString(key, value) }
    editor.apply()
}

internal fun countActivePatches(
    appPatchInfo: AppPatchInfo,
    state: SettingsState,
): Int = appPatchInfo.userPatches().count { patch -> state.bool(patch.name, patch.use) }

internal fun buildSettingsSections(appPatchInfo: AppPatchInfo): List<SettingSection> =
    when (appPatchInfo.packageName) {
        "com.instagram.android" -> buildInstagramSections(appPatchInfo)
        "jp.pxv.android" -> buildPixivSections(appPatchInfo)
        "com.google.android.youtube" -> buildYouTubeSections(appPatchInfo)
        else -> buildDefaultSections(appPatchInfo)
    }

private fun Patch.toToggle(
    title: String = name,
    description: String = this.description,
    enabledWhen: (SettingsState) -> Boolean = { true },
    visibleWhen: (SettingsState) -> Boolean = { true },
): SettingItem.Toggle = SettingItem.Toggle(
    key = name,
    title = title,
    description = description,
    defaultValue = use,
    enabledWhen = enabledWhen,
    visibleWhen = visibleWhen,
)

private fun buildInstagramSections(appPatchInfo: AppPatchInfo): List<SettingSection> {
    val byName = appPatchInfo.userPatches().associateBy { it.name }
    val consumed = mutableSetOf<String>()
    fun take(name: String): Patch? = byName[name]?.also { consumed.add(name) }

    val hideHome = "Disable home feed"
    val followingOnly = "Following-only home feed"
    val hideSuggestedContent = "Hide suggested home content"
    val hideSuggestedAccounts = "Hide suggested accounts on Home"
    val hideReposts = "Hide reposts on Home"
    val limitPagination = "Disable home feed pagination"

    listOf(hideHome, followingOnly, hideSuggestedContent, hideSuggestedAccounts).forEach { take(it) }

    val readHomeMode: (SettingsState) -> String = { state ->
        when {
            state.bool(hideHome) -> "hidden"
            state.bool(followingOnly) -> "following"
            else -> "default"
        }
    }

    val homeItems = buildList {
        add(
            SettingItem.ModeSelector(
                id = "ig_home_mode",
                title = "Home feed",
                description = "Choose what appears on your Home tab.",
                options = listOf(
                    ModeOption(
                        id = "default",
                        label = "Default",
                        description = "Standard Instagram Home feed with optional filters below.",
                    ),
                    ModeOption(
                        id = "following",
                        label = "Following",
                        description = "Only organic posts from accounts you follow. Stops when you're caught up, with suggested units and cards removed.",
                    ),
                    ModeOption(
                        id = "hidden",
                        label = "Hidden",
                        description = "Empties the Home feed completely. Stories and DMs stay available.",
                    ),
                ),
                readSelected = readHomeMode,
                writeSelected = { mode ->
                    when (mode) {
                        "hidden" -> mapOf(
                            hideHome to true,
                            followingOnly to false,
                        )
                        "following" -> mapOf(
                            hideHome to false,
                            followingOnly to true,
                            hideSuggestedContent to true,
                            hideSuggestedAccounts to true,
                        )
                        else -> mapOf(
                            hideHome to false,
                            followingOnly to false,
                            hideSuggestedContent to false,
                            hideSuggestedAccounts to false,
                        )
                    }
                },
            )
        )
        take(hideReposts)?.let {
            add(
                it.toToggle(
                    title = "Hide reposts",
                    description = "Removes reposted posts from Home so you don't see repeats.",
                    visibleWhen = { state -> readHomeMode(state) != "hidden" },
                )
            )
        }
        take(limitPagination)?.let {
            add(
                it.toToggle(
                    title = "First page only",
                    description = "Keeps the first page of Home and stops loading older pages on scroll.",
                    visibleWhen = { state -> readHomeMode(state) != "hidden" },
                )
            )
        }
        byName[hideSuggestedContent]?.let {
            add(
                it.toToggle(
                    visibleWhen = { state -> readHomeMode(state) == "default" },
                )
            )
        }
        byName[hideSuggestedAccounts]?.let {
            add(
                it.toToggle(
                    visibleWhen = { state -> readHomeMode(state) == "default" },
                )
            )
        }
    }

    val surfaceItems = listOfNotNull(
        take("Hide Reels")?.toToggle(),
        take("Hide Explore recommendations")?.toToggle(),
    )

    val adsAndOther = buildList {
        take("Hide ads")?.let { add(it.toToggle()) }
        appPatchInfo.userPatches()
            .filter { it.name !in consumed }
            .sortedBy { it.name }
            .forEach { add(it.toToggle()) }
    }

    return buildList {
        if (homeItems.isNotEmpty()) add(SettingSection("Home feed", homeItems))
        if (surfaceItems.isNotEmpty()) add(SettingSection("Surfaces", surfaceItems))
        if (adsAndOther.isNotEmpty()) add(SettingSection("Ads & General", adsAndOther))
    }
}

private fun buildPixivSections(appPatchInfo: AppPatchInfo): List<SettingSection> {
    val byName = appPatchInfo.userPatches().associateBy { it.name }
    val consumed = mutableSetOf<String>()
    fun take(name: String): Patch? = byName[name]?.also { consumed.add(name) }

    val unlockPremium = "Unlock premium"
    val freePopular = "Free popular search"
    val hideHomeRecs = "Hide home illustration recommendations"
    val limitHomePagination = "Disable home illustration pagination"

    val premiumItems = buildList {
        take(unlockPremium)?.let { add(it.toToggle()) }
        take(freePopular)?.let { add(it.toToggle()) }
        add(
            SettingItem.Choice(
                key = POPULAR_PICKS_MIN_BOOKMARKS,
                title = "Popular picks minimum bookmarks",
                description = "Filter free popular search results by bookmark count.",
                options = listOf(
                    ChoiceOption("0", "No minimum"),
                    ChoiceOption("100", "100"),
                    ChoiceOption("500", "500"),
                    ChoiceOption("1000", "1,000"),
                    ChoiceOption("5000", "5,000"),
                    ChoiceOption("10000", "10,000"),
                    ChoiceOption("50000", "50,000"),
                    ChoiceOption("100000", "100,000"),
                ),
                defaultValue = "0",
                visibleWhen = { state -> state.bool(freePopular) },
            )
        )
    }

    listOf(hideHomeRecs, limitHomePagination).forEach { take(it) }
    val homeItems = listOf(
        SettingItem.ModeSelector(
            id = "pixiv_home_mode",
            title = "Home recommendations",
            description = "Control illustration and manga recommendations on Home.",
            options = listOf(
                ModeOption("default", "Default", "Show normal Pixiv home recommendations."),
                ModeOption("first_page", "First page", "Keep only the first page of recommendations."),
                ModeOption("hidden", "Hidden", "Hide recommended works while keeping rankings."),
            ),
            readSelected = { state ->
                when {
                    state.bool(hideHomeRecs) -> "hidden"
                    state.bool(limitHomePagination) -> "first_page"
                    else -> "default"
                }
            },
            writeSelected = { mode ->
                when (mode) {
                    "hidden" -> mapOf(hideHomeRecs to true, limitHomePagination to false)
                    "first_page" -> mapOf(hideHomeRecs to false, limitHomePagination to true)
                    else -> mapOf(hideHomeRecs to false, limitHomePagination to false)
                }
            },
        )
    )

    val remaining = appPatchInfo.userPatches()
        .filter { it.name !in consumed }
        .sortedBy { it.name }
        .map { it.toToggle() }

    return buildList {
        if (premiumItems.isNotEmpty()) add(SettingSection("Premium & Search", premiumItems))
        add(SettingSection("Home feed", homeItems))
        if (remaining.isNotEmpty()) add(SettingSection("Other", remaining))
    }
}

private fun buildYouTubeSections(appPatchInfo: AppPatchInfo): List<SettingSection> {
    val buckets = linkedMapOf(
        "Ads & Sponsors" to mutableListOf<SettingItem>(),
        "Distraction & Feeds" to mutableListOf<SettingItem>(),
        "Playback & Video" to mutableListOf<SettingItem>(),
        "Layout & Interface" to mutableListOf<SettingItem>(),
        "Tools & Misc" to mutableListOf<SettingItem>(),
    )

    for (patch in appPatchInfo.userPatches().sortedBy { it.name }) {
        val lower = patch.name.lowercase()
        val bucket = when {
            "ad" in lower && "add" !in lower ||
                "sponsorblock" in lower ||
                "dislike" in lower ||
                "dearrow" in lower -> "Ads & Sponsors"

            "shorts" in lower ||
                "recommendation" in lower ||
                "related video" in lower ||
                "autoplay" in lower ||
                "start page" in lower -> "Distraction & Feeds"

            "background" in lower ||
                "quality" in lower ||
                "speed" in lower ||
                "caption" in lower ||
                "audio" in lower ||
                "codec" in lower ||
                "swipe" in lower ||
                "seekbar" in lower -> "Playback & Video"

            "layout" in lower ||
                "navigation" in lower ||
                "button" in lower ||
                "header" in lower ||
                "share sheet" in lower ||
                "queue" in lower ||
                "thumbnail" in lower -> "Layout & Interface"

            else -> "Tools & Misc"
        }
        buckets.getValue(bucket).add(patch.toToggle())
    }

    return buckets.entries
        .filter { it.value.isNotEmpty() }
        .map { (title, items) -> SettingSection(title, items) }
}

private fun buildDefaultSections(appPatchInfo: AppPatchInfo): List<SettingSection> {
    val items = appPatchInfo.userPatches()
        .sortedBy { it.name }
        .map { it.toToggle() }
    return if (items.isEmpty()) emptyList() else listOf(SettingSection("Patches", items))
}
