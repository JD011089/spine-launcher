# Spine Launcher

A spatial, one-handed, **Material 3 Expressive** Android home screen launcher built in **Kotlin & Jetpack Compose** — crafted for tall phones (Android 12+ / API 31+).

Spine replaces cluttered icon grids with **3 distinct one-handed layouts** (**Thumb Arc**, **Orbit Dial**, and **Spine Rail**) anchored around customizable **Daily**, **Work**, and **Chill** decks, an interactive **Living Halo Center Dome**, and a fast **bottom-up T9 Quick-Dial Drawer**.

---

## Highlights

- **3 One-Handed Home Layouts (Switch Anytime in 1 Tap):**
  - **Thumb Arc (Default):** A floating, frosted-glass **Futuristic Crescent Island Dock** hovering above the gesture bar with 6 arched app orbs, 4 customizable quick-action or app shortcut buttons, and a recessed interactive **Center Dome**.
  - **Orbit Dial:** A central glowing spatial glass hub surrounded by 6 orbiting app satellites.
  - **Spine Rail:** The signature floating left- or right-edge vertical rail paired with a clean side canvas (`Timeline`, `Media`, `Focus`, `Weather`, `Widget`, or `Clean`).
- **Interactive Center Dome & Living Halo Ring:** Swipe up or down on the center dome/hub to switch between **T9 Quick-Dial / Clock**, **Music** (album art, big playback controls, wavy Material 3 Expressive live playback progress halo, and preferred music player picker), **Focus Timer**, and **Live Weather** (temperature- and condition-tinted halo + tap to launch **Google Weather**, **Samsung Weather**, or any weather app). Your active face stays remembered instead of resetting.
- **Material 3 Expressive Widgets & Android App Widgets:** Place built-in Material 3 Expressive home cards (**Weather Bloom**, **Music Wave**, **Agenda & Battery**, or **Focus & Note**) or any native Android widget right on your home screen.
- **Customizable Daily / Work / Chill Decks + Hide Deck Pills:** Pick, reorder, or rename apps per deck, enable **Smart Auto-Decks** by schedule or Bluetooth audio, or **Hide Deck Pills** across all 3 views for an ultra-minimal look—with an optional **Other-Deck Notification Indicator** that lets you know when a hidden deck has unread alerts.
- **Auto Day/Night Themes, Material You & Studio Wallpapers:** Follow your phone's automatic Light/Dark schedule (or force Dark/Light), pull dynamic Material You accents, choose from 10 built-in Light & Dark **Spine Studio Wallpapers**, or pair separate **Day & Night** Studio wallpapers or custom photos that swap automatically with your device theme.
- **Layout-Matched Charging Animation & Screen Saver:** Plugging in plays a smooth charging animation matched to your layout (**Thumb Arc** wavy dome, **Orbit Dial** pulse rings, or **Spine Rail** rising liquid rail)—plus an optional **Spine Charging** Android Screen Saver with OLED burn-in protection for your lock screen.
- **Live Notification Badges (Numbers or Dots) + Quiet Alert Digest:** Choose unread **Numbers (`1`–`9+`)**, subtle **Dots**, or **Off** on your app icons—with automatic listener reconnect, full group-summary & messaging app support, plus a calm frosted Alert Digest with inline `RemoteInput` quick replies.
- **Intentional Bottom-Up T9 Quick-Dial Drawer & Universal Search:** Swipe up anywhere (or tap the T9 dome) to launch apps in 2 thumb taps, or switch in 1 tap to the **A–Z Scrubber** and **QWERTY Universal Search** (instant math, offline unit conversions, Contacts, App Shortcuts, and web search).
- **Separate & Hideable Android Profiles:** Keep **Work Profile** and **Private Space** apps cleanly separated in the app drawer—or hide specific profiles completely until you need them.
- **Bespoke Icon Geometry, Color Contrast & Icon Packs:** Customize **Circle / Squircle** orbs on Thumb Arc or **4 shapes** (`Sculpted Leaf`, `Chamfered Octagon`, `Soft Hex`, `Squircle`) × **5 finishes** (`Stained Glass`, `Jewel Rim`, `Vivid Duotone`, `Monochrome`, `Original`) on Orbit Dial & Spine Rail, plus 45+ crisp built-in vector glyphs and third-party Icon Packs (`appfilter.xml`).
- **Long-Press Sub-Trays & App Shortcuts:** Long-press any home app icon to reveal up to 3 custom sub-apps, native Android **App Shortcuts**, and a live notification peek.
- **Mindful "Breathe Pause" & Screen-Time Pulse:** Tag distraction apps to show a 3-second breathing ring with today's open count and foreground minutes before launching.
- **Searchable 6-Category Settings Hub & Live Transparent Sliders:** Quickly find any option via instant search or browse **Home & Decks**, **Theme & Wallpaper**, **Icons, Badges & Sizes**, **App Drawer & Privacy**, **Gestures & Weather**, and **System & Updates**—holding any size or glass slider fades Settings away so you preview live over your wallpaper.
- **1-Tap Studio Mood Presets, In-App Updates, JSON Backup & GitHub Feedback:** Apply curated presets (`Obsidian Frost`, `Alabaster Minimal`, `Jewel Editorial`, `Monochrome Pure`), check for GitHub updates & read plain-English "What's New" notes right inside Settings, export/restore your full setup via `spine_backup.json`, and send bug reports or feature ideas directly to GitHub Issues.

---

## Gesture Cheat Sheet

| Gesture | Action |
| --- | --- |
| **Swipe up on empty canvas** (or tap T9/Clock center hub) | Open T9 Quick-Dial Drawer (with 1-tap A–Z & QWERTY Search) |
| **Swipe up / down on Center Dome / Hub** | Cycle between T9/Clock, Music, Focus Timer, and Live Weather |
| **Tap / Long-press Music or Weather Dome** | Launch your preferred Music or Weather app (long-press to change it) |
| **Swipe left / right on Deck area / Orbit Hub** | Switch between **Daily**, **Work**, and **Chill** decks |
| **Long-press any deck pill** (or open Settings → Home & Decks) | Customize exact apps, order, and names for Daily, Work, or Chill |
| **Long-press any app icon** | Open up to 3 custom Sub-Apps + native App Shortcuts + Notification Peek |
| **Long-press any Thumb Arc shortcut button** | Reassign that wing slot to any Quick Action or App |
| **Swipe right on empty canvas** (or tap `G`) | Pull out & launch Google Discover *(optional)* |
| **Swipe down on empty canvas** | Expand Android notification shade *(optional)* |
| **Double-tap empty canvas** | Lock screen *(optional Accessibility service)* |
| **Long-press empty canvas** (or tap Settings icon) | Open Searchable Spine Settings Hub |

---

## Install

1. Download the latest `Spine-vX.Y.Z.apk` (~3.3 MB) from **[GitHub Releases](https://github.com/JD011089/spine-launcher/releases/latest)**.
2. Open the APK on your Android 12+ device and allow installs from your browser or files app if prompted.
3. Follow the quick interactive Welcome Tour and optionally set **Spine** as your Default Home Launcher.

> **Tip:** Spine includes a built-in update checker under **Settings → System & Updates**, or you can track releases automatically with [Obtainium](https://github.com/ImranR98/Obtainium).

---

## Feedback & Issues

Have a feature idea or ran into a bug? Open an issue directly on **[GitHub Issues](https://github.com/JD011089/spine-launcher/issues)** (or tap **Send Feedback** inside **Settings → System & Updates**).

---

## Privacy

Spine Launcher is **100% on-device**:
- Zero ads, zero analytics, zero telemetry, zero cloud accounts.
- Every sensitive permission (Notification Access, Usage Access, Accessibility, Calendar, Contacts, Coarse Location) is strictly optional and processed locally.
- Weather fetches forecasts directly from [Open-Meteo](https://open-meteo.com/) only if you set a city or enable location weather, and optional update checks only query GitHub's public Releases API.

Read the full [Privacy Policy](PRIVACY.md).

---

## Build from Source

### Requirements
- JDK 17+ (CI uses JDK 21)
- Android SDK (`compileSdk 35`, `minSdk 31`)

### Commands

```bash
# Run JVM unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build minified release APK (uses debug key fallback unless signing is configured)
./gradlew assembleRelease
```

### Signed Release Builds (Local or GitHub Actions)

Create a local `keystore.properties` (git-ignored) at the project root:

```properties
storeFile=release.keystore
storePassword=your-store-password
keyAlias=spine
keyPassword=your-key-password
```

Or configure the matching GitHub Actions repository secrets (`SPINE_KEYSTORE_BASE64`, `SPINE_KEYSTORE_PASSWORD`, `SPINE_KEY_ALIAS`, `SPINE_KEY_PASSWORD`) so pushing a version tag (`git tag v2.4.7 && git push origin v2.4.7`) automatically builds and publishes a signed Release APK on GitHub Releases.

---

## License

Released under the [MIT License](LICENSE).
