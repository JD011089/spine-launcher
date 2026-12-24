# Spine Launcher

A spatial, one-handed, minimalist Android home screen launcher built in **Kotlin & Jetpack Compose** — designed for tall flagship phones (Android 12+ / API 31+).

Spine 2.0 replaces cluttered 5×6 icon grids with the **Orbit Dial Spatial Hub** — a living glass core surrounded by your 6 favorite orbiting apps per mode (**Daily**, **Work**, **Chill**) — paired with an **intentional bottom-up T9 Quick-Dial Drawer** and a 1-tap toggle back to the classic **Spine Rail** layout.

---

## Highlights

- **Orbit Dial Spatial Hub (New in v2.0.0):** A glowing ambient glass core anchored in your thumb zone showing the live clock, weather, battery, and Now Playing — surrounded by 6 customizable orbiting app satellites. Tap the hub for T9 Quick-Dial, or swipe left/right on the hub to rotate between **Daily**, **Work**, and **Chill** decks.
- **Classic Spine Rail Option:** Prefer the signature floating thumb-edge vertical rail? Switch between **Orbit Dial** and **Spine Rail** anytime in 1 tap.
- **Per-Deck App Customization:** Pick the exact apps shown for **Daily**, **Work**, and **Chill** directly from the Home deck bar (tap the edit pencil or long-press any deck pill) or Settings — plus Smart Auto-Decks by schedule & Bluetooth audio.
- **Notification Numbers or Dots:** Choose live unread **Numbers (`1`–`9+`)**, subtle **Dots**, or **Off** on your app icons.
- **Intentional Bottom-Up T9 Quick-Dial Drawer + Universal Search:** Tap the center hub or swipe up anywhere to open Spine's translucent **T9 thumb pad** — launch any app in 2 intentional taps with results stacked from the bottom up right above your thumb, plus 1-tap switches to **A–Z Scrubber** and **QWERTY Universal Search** (instant math, offline unit conversions, Contacts, App Shortcuts, and web search).
- **Bespoke Icon Geometry & Color Contrast:** Mix and match **4 shapes** (`Sculpted Leaf`, `Chamfered Octagon`, `Soft Hex`, `Squircle`) × **5 styles** (`Stained Glass`, `Jewel Rim`, `Vivid Duotone`, `Monochrome`, and `Original Full-Color`), 45+ built-in crisp vector glyphs, and third-party Icon Pack support (`appfilter.xml`).
- **Long-Press Sub-Trays & App Shortcuts:** Long-press any app icon to reveal 3 customizable sub-apps, native Android **App Shortcuts**, and a live notification peek.
- **Quiet Alert Digest + Inline Quick Reply:** Tap the top unread alerts pill to read notifications in one calm frosted sheet and reply inline via native Android `RemoteInput`.
- **Mindful "Breathe Pause" & Screen-Time Pulse:** Tag distraction apps to trigger a serene 3-second breathing ring showing today's open count and foreground minutes before launching.
- **Swipe Right → Google Discover:** Compact `G` header button + elastic pull-out pill when swiping right on empty canvas.
- **Simple 4-Tab Settings with Live Transparent Sliders:** Clean **Home · Style · Tools · System** tabs — hold & drag Glass Frost, Icon Size, or Clock Size and watch Settings fade completely away so you tune live over your real wallpaper.
- **1-Tap Studio Mood Presets, Hide Status Bar & JSON Backup:** Export/restore your entire setup as a portable `spine_backup.json` file.

---

## Gesture Cheat Sheet

| Gesture | Action |
| --- | --- |
| **Tap Center Orbit Hub** (or swipe up anywhere) | Open T9 Quick-Dial Drawer (with 1-tap A–Z & QWERTY) |
| **Swipe left/right on Orbit Hub** | Rotate Daily ↔ Work ↔ Chill orbiting decks |
| **Long-press any deck pill** (or tap edit icon) | Customize exact apps for Daily, Work, or Chill |
| **Long-press any app icon** | Open 3 custom Sub-Apps + native App Shortcuts + Notification Peek |
| **Swipe right on empty canvas** (or tap `G`) | Pull out & launch Google Discover |
| **Swipe down on empty canvas** | Expand Android notification shade *(optional)* |
| **Double-tap empty canvas** | Lock screen *(optional Accessibility service)* |
| **Long-press empty canvas** (or tap tune icon) | Open 4-Tab Spine Settings |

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
