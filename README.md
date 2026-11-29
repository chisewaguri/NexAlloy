# NexAlloy

NexAlloy changes how installed Android apps behave. You need a rooted device with LSPosed.

[Latest release](https://github.com/chisewaguri/NexAlloy/releases/latest) · [Nightly build](https://github.com/chisewaguri/NexAlloy/releases/tag/autobuild) · [Upstream project](https://github.com/NexAlloy/NexAlloy)

If you’re upgrading from ReVancedXposed, export your settings before updating and import them into NexAlloy afterward. NexAlloy uses the same package ID.

## Patches

| App | What you can change |
| --- | --- |
| YouTube | Hide ads, skip sponsor segments, see dislike counts, replace titles and thumbnails, play in the background, filter AI channels, and open downloads in another app. |
| YouTube Music | Hide ads and upgrade prompts, play in the background, and switch to audio only. |
| Instagram | Hide ads and choose what appears in your feed. |
| TikTok and TikTok Global | Hide For You ads and profile suggestions, save videos without watermarks, allow recording, add a seek bar, stop looping, and open profile links in your browser. |
| Reddit | Hide ads, remove tracking from share links, and start as a guest. |
| Picsart | Hide ads, unlock Premium features checked on the device, and export photos and videos without the Picsart watermark. All three are on by default. |
| pixiv | Unlock Premium features checked on the device, search by popularity, and hide home recommendations. |
| Sticker.ly, MANGA Plus, Photomath, AllTrails | Unlock features checked on the device for Sticker.ly Plus, MANGA Plus Deluxe, Photomath Plus, and AllTrails Peak. |
| Strava | Unlock subscription features checked on the device and hide upgrade suggestions. |
| Threads | Hide ads. |
| Google Photos | Make the app identify your device as a Pixel XL. |
| 1.1.1.1 + WARP | Change what the app shows for WARP+, turn off analytics, or disable its built-in certificate check. |

### Distraction controls

These settings are off by default. Turn them on in NexAlloy, then close and reopen the app you’re patching.

- **YouTube** can block Shorts, open Subscriptions in place of Home or Explore, hide related videos, and stop recommended autoplay.
- **Instagram** can hide Reels, Explore recommendations, and suggested accounts or posts. You can switch Home to Following, stop pagination, or hide Home posts entirely.
- **pixiv** can hide home recommendations for illustrations and manga or stop their pagination. Optional popular search ranks batches by bookmark count and can miss untagged work.

Anything the app’s server checks still requires a subscription.

### App versions checked in tests

These tests check that NexAlloy can find the code it patches in each APK.

| App | Version |
| --- | --- |
| YouTube | 21.47.483 |
| Instagram | 457.0.0.55.73 |
| TikTok Global | 47.9.3 |
| TikTok Asia | 47.1.4 |
| Picsart | 31.1.6, 31.2.6 |
| pixiv | 6.205.0 |
| Sticker.ly | 3.42.0 |
| MANGA Plus | 2.7.2 |
| 1.1.1.1 + WARP | 6.38.12 |

## Help and credits

For help, use the [NexAlloy FAQ](https://github.com/NexAlloy/NexAlloy/wiki/Frequently-Asked-Questions), [Discord](https://discord.gg/QWUrAA2mKq), or [Telegram](https://t.me/revancedxposed).

NexAlloy is an independent project. It uses [DexKit](https://luckypray.org/DexKit/en/), [Morphe](https://morphe.software), [ReVanced](https://revanced.app), and patch research from [Metra](https://github.com/icysymmetra/tiktok-patches-for-morphe) and [rushiranpise](https://github.com/rushiranpise/morphe-patches).
