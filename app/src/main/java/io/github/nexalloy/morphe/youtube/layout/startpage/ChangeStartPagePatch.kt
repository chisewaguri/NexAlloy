package io.github.nexalloy.morphe.youtube.layout.startpage

import android.content.Intent
import app.morphe.extension.shared.settings.preference.SortedListPreference
import app.morphe.extension.youtube.patches.ChangeStartPagePatch
import io.github.nexalloy.morphe.shared.misc.settings.preference.ListPreference
import io.github.nexalloy.morphe.shared.misc.settings.preference.noTitleUnsortedPreferenceCategory
import io.github.nexalloy.morphe.youtube.misc.settings.PreferenceScreen
import io.github.nexalloy.patch
import io.github.nexalloy.scopedHook

@Volatile
internal var skipHomeGuideMilestone = false

internal val GuideMilestoneHook = patch {
    // A cold guide otherwise waits for Home before populating the navigation bars.
    GuideRequestFingerprint.hookMethod(scopedHook(::guideMilestoneMethod.method) {
        after {
            if (it.args[0] == 1074004527 || it.args[0] == 268698159) {
                it.result = if (skipHomeGuideMilestone) 1
                else ChangeStartPagePatch.overrideGuideMilestone(it.result as Int)
            }
        }
    })
}

val changeStartPagePatch = patch(
    name = "Change start page",
    description = "Adds an option to set which page the app opens in instead of the homepage.",
) {
    PreferenceScreen.NAVIGATION.addPreferences(
        noTitleUnsortedPreferenceCategory(
            ListPreference(
                key = "morphe_change_start_page",
                tag = SortedListPreference::class.java
            )
        )
    )

    // Hook browseId.
    BrowseIdFingerprint.hookMethod(scopedHook(::browserIdProtoBuilder.member){
        before {
            it.args[0] = ChangeStartPagePatch.overrideBrowseId(it.args[0] as String)
        }
    })

    // There is no browserId assigned to Shorts and Search.
    // Just hook the Intent action.
    IntentActionFingerprint.hookMethod {
        before {
            ChangeStartPagePatch.overrideIntentAction(it.args[0] as Intent)
        }
    }

    dependsOn(GuideMilestoneHook)
}
