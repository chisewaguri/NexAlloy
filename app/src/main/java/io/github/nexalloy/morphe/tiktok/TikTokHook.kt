package io.github.nexalloy.morphe.tiktok

import io.github.nexalloy.morphe.tiktok.browser.OpenExternalLinks
import io.github.nexalloy.morphe.tiktok.core.DisableScreenCaptureDetection
import io.github.nexalloy.morphe.tiktok.core.DownloadsWithoutWatermark
import io.github.nexalloy.morphe.tiktok.core.StopVideoLooping
import io.github.nexalloy.morphe.tiktok.feed.HideDramaAds
import io.github.nexalloy.morphe.tiktok.feed.HideFeedAds
import io.github.nexalloy.morphe.tiktok.feed.HideSearchAds
import io.github.nexalloy.morphe.tiktok.layout.HideSuggestedAccounts
import io.github.nexalloy.morphe.tiktok.layout.ShowSeekbar
import io.github.nexalloy.morphe.tiktok.sticker.SaveStickersToDownloads

val TikTokPatches = arrayOf(
    HideFeedAds,
    HideSearchAds,
    HideDramaAds,
    DownloadsWithoutWatermark,
    SaveStickersToDownloads,
    DisableScreenCaptureDetection,
    StopVideoLooping,
    ShowSeekbar,
    OpenExternalLinks,
    HideSuggestedAccounts,
)
