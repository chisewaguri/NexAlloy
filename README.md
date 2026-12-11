# NexAlloy

LSPosed module that patches installed Android apps at runtime. Requires root and LSPosed.

[Latest release](https://github.com/chisewaguri/NexAlloy/releases/latest) · [Nightly build](https://github.com/chisewaguri/NexAlloy/releases/tag/autobuild) · [Upstream project](https://github.com/NexAlloy/NexAlloy)

If you are upgrading from ReVancedXposed, export your settings before updating and import them afterward. NexAlloy keeps the same package ID.

## Fork additions

This fork includes all upstream [NexAlloy](https://github.com/NexAlloy/NexAlloy) patches plus extra app patches and opt-in distraction controls.

### Extra apps

- **TikTok and TikTok Global.** Hide feed, splash, search, drama ads, and profile suggestions, download videos and photos without watermarks, save stickers to `Downloads/TikTok`, allow screen recording, add a seek bar, disable looping, and open profile links in your browser.
- **Picsart.** Hide ads, unlock device-checked Premium features, and export without the Picsart watermark.
- **pixiv.** Unlock device-checked Premium features and search by popularity with an optional bookmark minimum.
- **MANGA Plus, Sticker.ly, and 1.1.1.1 + WARP.** Unlock device-checked Deluxe, Plus, and WARP+ flags, disable WARP analytics, or disable WARP certificate pinning.

Features checked on the app's server still require a subscription.

### Distraction controls

All distraction controls are off by default. Enable them in NexAlloy, then force-stop and reopen the app.

- **YouTube.** Block Shorts, replace Home or Explore with Subscriptions, hide related videos, and disable recommended autoplay.
- **Instagram.** Switch Home to Following or hide it completely, hide reposts, stop pagination, and hide Reels, Explore recommendations, and suggested accounts or posts.
- **pixiv.** Hide home recommendations for illustrations and manga or stop their pagination.

## Help and credits

For general module help, see the [NexAlloy FAQ](https://github.com/NexAlloy/NexAlloy/wiki/Frequently-Asked-Questions), [Discord](https://discord.gg/QWUrAA2mKq), or [Telegram](https://t.me/revancedxposed).

NexAlloy is not an official Morphe or ReVanced project. Built with [DexKit](https://luckypray.org/DexKit/en/), [Morphe](https://morphe.software), [ReVanced](https://revanced.app), [Piko](https://github.com/crimera/piko), and patch research from [Metra](https://github.com/icysymmetra/tiktok-patches-for-morphe) and [rushiranpise](https://github.com/rushiranpise/morphe-patches).
