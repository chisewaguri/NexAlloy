<div align="center">
  <h1>NexAlloy</h1>
  <a href="https://discord.gg/QWUrAA2mKq"><img alt="Discord Server" src="https://img.shields.io/badge/Discord%20Server-5865F2.svg?logo=discord&logoColor=white"></a>
  <a href="https://t.me/revancedxposed"><img alt="Telegram Channel" src="https://img.shields.io/badge/Telegram_Channel-blue.svg?logo=telegram&logoColor=white"></a>
  <a href="https://github.com/NexAlloy/NexAlloy/releases/latest"><img alt="GitHub Downloads" src="https://img.shields.io/endpoint?url=https%3A%2F%2Fshields.chsbuffer.workers.dev%2F%3Frepos%3DNexAlloy%2FNexAlloy%26cacheSeconds%3D3600"></a>
  <a href="https://github.com/NexAlloy/NexAlloy"><img alt="GitHub Stars" src="https://img.shields.io/github/stars/NexAlloy/NexAlloy"></a>  
  <br>
</div>

**ChsBuffer's LSPosed module, powered by Morphe, ReVanced, and beyond.**  
> [!CAUTION]
> **Migration Notice:** This project has evolved from **ReVancedXposed** to **NexAlloy**. 
> 
> **Upgrading:** We’ve kept the original Package ID for your convenience. You can install this as an update, but **you must manually export your settings from the old version and import them into the new one** to keep your configuration.

>[!IMPORTANT]  
> - This is **NOT an official Morphe or ReVanced project**, do not ask their developers for help.  
> - **Root access** is strictly **required** to use this module!
> - **Having issues?** Check the **[FAQ](https://github.com/NexAlloy/NexAlloy/wiki/Frequently-Asked-Questions)** before reporting.

## Downloads

- **Release build**: [Download](https://github.com/NexAlloy/NexAlloy/releases/latest)
- **Nightly build**: [Download](https://github.com/NexAlloy/NexAlloy/releases/tag/autobuild)

<sub>If you've joined the YouTube beta program, please try the nightly build before reporting an issue.</sub>

> [!TIP]
> **Volunteers wanted:** Help test [nightly builds](https://nightly.link/NexAlloy/NexAlloy/workflows/android/main)
> and [report crashes, regressions, or broken patches](https://github.com/NexAlloy/NexAlloy/issues/new/choose).
> Use the [debug build](https://nightly.link/NexAlloy/NexAlloy/workflows/android/main/nexalloy-ci-debug-apk.zip) when reporting issues.
> Your feedback helps us catch issues before release and improve the quality of stable builds.

## Patches

### YouTube

- Remove ads
- SponsorBlock
- Return YouTube Dislike
- DeArrow (alternative titles and thumbnails)
- Remove background playback restrictions
- AI channel filtering and reporting (AiSList)
- Add to queue
- Swipe controls
- Seekbar
- Remove share links tracking query parameter
- Open system share sheet
- Hide and change navigation buttons
- Remember video quality changes
- Show video quality button
- Show advanced video quality menu
- Copy video url video player button
- Copy video titles and comments
- Open external downloader app
- Custom playback speed
- Remember playback speed
- Playback speed dialog button
- Hide layout components
- Hide feed flyout menu items
- Hide video action buttons
- Disable Shorts resuming on startup
- Disable video codecs
- Disable auto captions
- Bypass image region restrictions
- Change start page
- Channel search
- Channel whitelist
- Block Shorts cards, the Shorts tab and navigation into the Shorts player
- Open Subscriptions in place of Home or Explore recommendations
- Hide related videos and stop recommended videos from autoplaying

### YouTube Music
- Remove music video ads
- Remove background playback restrictions
- Hide upgrade button
- Hide 'Get Music Premium' label
- Enable exclusive audio playback

### Reddit
- Hide ads
- Sanitize sharing links
- Start as guest

### TikTok
- Hide For You feed ads
- Downloads without watermark
- Disable screen capture detection
- Stop video looping
- Show seekbar
- Open profile links externally
- Hide profile recommendations

### Google Photos
- Spoof Pixel XL

### Photomath
- Unlock plus

### Instagram
- Hide ads
- Hide Reels on Home and in navigation, including the profile Reels tab and dedicated Reels links
- Remove Explore recommendations while keeping search available
- Hide suggested home content and suggested accounts
- Request a Following-only home feed
- Disable home feed pagination or remove home feed posts entirely

### Threads
- Hide ads

### Strava
- Unlock subscription features
- Disable subscription suggestions

### AllTrails
- Enable Peak membership

### MANGA Plus
- Unlock Deluxe

### 1.1.1.1
- Spoof WARP+ Unlimited UI
- Disable analytics
- Disable SSL pinning

### Sticker.ly
- Unlock Plus

### pixiv
- Unlock locally checked Premium features. Server-side features, including full popularity sorting, still require a Premium subscription.
- Free popular search (optional): shows Pixiv's preview first, then paginated popularity-tag results. It removes duplicates, checks actual bookmark counts and ranks unseen works in stable batches. One batch is prefetched, and recent results are cached in memory. Set a minimum bookmark count in NexAlloy's pixiv settings, then restart pixiv. Use keyword, AI and date filters. Untagged works may be missed, and results are not a complete global ranking. Other filters and gender-specific rankings keep normal server search.
- Hide home illustration and manga recommendations or disable their pagination

### Picsart

- Hide banner and interstitial ads controlled by Picsart's shared ad gate.
- Enable the local Premium subscription flag by default. Server-validated features still require a subscription.
- Hide the built-in watermark on local photo and video exports by default.

### Distraction controls

The distraction controls are off by default. Enable them in the relevant app's patch list in NexAlloy, then restart the target app. Instagram's Following and pagination controls are separate. Following requests use Instagram's native feed source. Mutual-only filtering is unavailable.

### Local patch compatibility

These APK versions passed the fingerprint suite. Fingerprint tests verify that patch targets resolve in the APK.

| App | Tested version |
| --- | --- |
| pixiv | 6.205.0 |
| Sticker.ly | 3.42.0 |
| MANGA Plus | 2.7.2 |
| 1.1.1.1 + WARP | 6.38.12 |
| TikTok Global | 47.9.3 |
| TikTok Asia | 47.1.4 |
| Instagram | 457.0.0.55.73 |
| YouTube | 21.47.483 |
| Picsart | 31.1.6, 31.2.6 |

## Supports
[![Discord Server](https://img.shields.io/badge/Join-Discord-5865F2.svg?logo=discord)](https://discord.gg/QWUrAA2mKq)  
[![FAQ](https://img.shields.io/badge/Read-FAQ-orange.svg?logo=github)](https://github.com/NexAlloy/NexAlloy/wiki/Frequently-Asked-Questions)  
or [Create an issue](https://github.com/NexAlloy/NexAlloy/issues/new/choose)

## ⭐ Credits

[DexKit](https://luckypray.org/DexKit/en/): a high-performance dex runtime parsing library.  
[Morphe](https://morphe.software): Transform Your Android Apps  
[ReVanced](https://revanced.app): Continuing the legacy of Vanced at [revanced.app](https://revanced.app)

[Metra TikTok patches](https://github.com/icysymmetra/tiktok-patches-for-morphe): TikTok patch behavior and fingerprints.  
[rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches): MANGA Plus, 1.1.1.1, Sticker.ly, and Picsart patch research.
