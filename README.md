# Spine Launcher

An asymmetric, one-handed, minimalist Android home screen launcher built in **Kotlin & Jetpack Compose** — designed for tall flagship phones (Android 12+ / API 31+).

Spine clears away cluttered 5×6 icon grids and floats your 7 daily apps along your thumb edge in sculpted frosted glass, leaving open breathing room for your wallpaper, live glances, and native widgets.

---

## Highlights

- **Floating Thumb-Edge Icon Spine (Right or Left):** 7 ergonomic slots along your thumb arc with optional compact under-icon labels that never clash with bottom shortcuts, plus Android `systemGestureExclusion` so inward swipes don't fight system Back gestures.
- **Bespoke Icon Geometry & Color Contrast:** Mix and match **4 shapes** (`Sculpted Leaf`, `Chamfered Octagon`, `Soft Hex`, `Squircle`) × **5 styles** (`Stained Glass`, `Jewel Rim`, `Vivid Duotone`, `Monochrome`, and `Original Full-Color`), 45+ built-in crisp vector glyphs, and third-party Icon Pack support (`appfilter.xml`).
- **Context Decks & Pinned Anchors:** Switch instantly between **Daily**, **Work**, and **Chill** decks (manually or automatically via schedule & Bluetooth audio) while locking up to **2 Pinned Anchor slots** at the bottom so your core muscle-memory apps never move.
- **Swipe-Inward Sub-Trays & App Shortcuts:** Swipe inward on any Spine icon to reveal 3 customizable hidden sub-apps, native Android **App Shortcuts**, and a live notification peek.
- **Dual Independently-Scrollable Bottom Canvas:**
  1. Swipeable Info Card: **Day Timeline** ↔ **Media Stage** (Play/Pause/Skip + monochrome art) ↔ **Today's Focus Checklist** ↔ **6-Hour Weather Curve** (Open-Meteo, no API key) ↔ **Native Android Widget** (`AppWidgetHost` with live height slider).
  2. Horizontally scrollable **Action Shortcuts Strip**: Quick Note, live 15m Timer, real hardware Torch, Volume, Wi-Fi, Bluetooth, Alarms, and Camera.
- **Quiet Alert Digest + Inline Quick Reply:** Tap the top unread alerts pill to read notifications in one calm frosted sheet and reply inline via native Android `RemoteInput`.
- **Mindful "Breathe Pause" & Screen-Time Pulse:** Tag distraction apps to trigger a serene 3-second breathing ring showing today's open count and foreground minutes before launching.
- **Intentional Bottom-Up T9 Quick-Dial Drawer + Universal Search:** Swipe up anywhere on Home to open Spine's signature translucent **T9 thumb pad** — launch any app in 2 intentional taps with results stacked from the bottom up right above your thumb, plus 1-tap switches to **A–Z Scrubber** and **QWERTY Universal Search** (instant math, offline unit conversions, Contacts, App Shortcuts, and web search).
- **Swipe Right → Google Discover:** Compact `G Feed` header pill + elastic pull-out pill when swiping right on empty canvas.
- **Live Transparent Ergonomics Sliders:** Hold & drag Glass Frost, Icon Size, Rail Height, Clock Size, or Widget Height and watch Settings fade completely away so you tune live over your real wallpaper.
- **1-Tap Studio Mood Presets, Hide Status Bar & JSON Backup:** Export/restore your entire setup as a portable `spine_backup.json` file.

---

## Gesture Cheat Sheet

| Gesture | Action |
| --- | --- |
| **Swipe inward on any Spine icon** | Open 3 custom Sub-Apps + native App Shortcuts + Notification Peek |
| **Swipe up anywhere** (or tap bottom dash) | Open A–Z Scrubber & Universal Search |
| **Swipe right on empty canvas** (or tap `G Feed`) | Pull out & launch Google Discover |
| **Swipe left/right on bottom Info Card** | Cycle Timeline ↔ Media ↔ Focus ↔ Weather ↔ Android Widget |
| **Swipe up/down on the Spine rail** | Cycle Daily ↔ Work ↔ Chill decks |
| **Swipe down on empty canvas** | Expand Android notification shade *(optional)* |
| **Double-tap empty canvas** | Lock screen *(optional Accessibility service)* |
| **Long-press empty canvas** | Open Spine Settings Studio |

---

## Install

1. Download the latest `Spine-vX.Y.Z.apk` (~2.6 MB) from **[GitHub Releases](https://github.com/JD011089/spine-launcher/releases/latest)**.
2. Open the APK on your Android 12+ device and allow installs from your browser/files app if prompted.
3. Follow the 3-step interactive Welcome Tour (15 seconds) and optionally set **Spine** as your Default Home Launcher.

> **Tip:** You can also track updates automatically using [Obtainium](https://github.com/ImranR98/Obtainium) pointed straight at this repository.

---

## Privacy

Spine Launcher is **100% on-device**:
- Zero ads, zero analytics, zero telemetry, zero cloud accounts.
- Every sensitive permission (Notification Access, Usage Access, Accessibility, Calendar, Contacts, Coarse Location) is strictly optional and processed locally.
- Weather fetches forecasts directly from [Open-Meteo](https://open-meteo.com/) only if you set a city or enable location weather.

Read the full [Privacy Policy](PRIVACY.md).

---

## Build from Source

### Requirements
- JDK 17+
- Android SDK (compileSdk 35, minSdk 31)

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

Or configure the matching GitHub Actions repository secrets (`SPINE_KEYSTORE_BASE64`, `SPINE_KEYSTORE_PASSWORD`, `SPINE_KEY_ALIAS`, `SPINE_KEY_PASSWORD`) so pushing a version tag (`git tag v0.9.1 && git push origin v0.9.1`) automatically builds and publishes a signed Release APK on GitHub Releases.

---

## License

Released under the [MIT License](LICENSE).
