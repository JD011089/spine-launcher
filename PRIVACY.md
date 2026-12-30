# Privacy Policy — Spine Launcher

**Last Updated:** December 2026

Spine Launcher is designed to be **100% on-device and privacy-first**. We do not run servers, collect analytics, serve ads, track your usage, or sell or share personal data.

## Data Handled Locally on Your Device

All settings, decks, custom sub-trays, nicknames, quick notes, and focus checklists are stored solely on your phone using Android Jetpack DataStore (and optionally exported by you as a local `spine_backup.json` file). On-device wallpaper color mood analysis and the optional Spine Standby ambient-light sensor (for automatic OLED Sleep Shield) run 100% locally in memory with zero extra permissions and never leave your device.

## Optional Permissions & Why They Are Requested

Every permission below is optional and only used to power the specific feature you enable:

- **Installed Apps (`QUERY_ALL_PACKAGES`)**: Core home screen functionality required to discover installed apps, launch them, and load optional third-party icon packs. Your app list never leaves your device.
- **Hidden Profiles (`ACCESS_HIDDEN_PROFILES`)**: Optional on Android 15+. Used locally when Spine is your default home launcher to detect and show/hide Work Profile and Private Space tabs in the app drawer.
- **Notification Access (`BIND_NOTIFICATION_LISTENER_SERVICE`)**: Powers live unread badges (numbers or dots), the Quiet Alert Digest, inline `RemoteInput` quick replies, other-deck notification indicators, and Center Dome Now Playing controls. Notification contents are held in memory only and never logged or transmitted.
- **Accessibility Service (`BIND_ACCESSIBILITY_SERVICE`)**: Strictly optional and configured with `canRetrieveWindowContent="false"`. Used solely to execute **Double-Tap to Lock Screen** and **Swipe Down to Expand Notification Shade** when you trigger those gestures. Spine never reads screen content, text input, or personal information.
- **Usage Access (`PACKAGE_USAGE_STATS`)**: Strictly optional. Used locally to compute today's open count and foreground minutes for apps you add to **Mindful "Breathe Pause"**.
- **Calendar (`READ_CALENDAR`)**: Strictly optional. Reads your next upcoming events locally to show on the Home glance pill and Agenda card.
- **Contacts (`READ_CONTACTS`)**: Strictly optional. Queries matching contact names and phone numbers locally when you type in Universal Search so you can Call or SMS directly.
- **Wallpaper (`SET_WALLPAPER`)**: Used only when you apply a built-in Spine Studio wallpaper or Day/Night custom photo wallpaper directly to your Home or Lock Screen.
- **Bluetooth (`BLUETOOTH_CONNECT`)**: Strictly optional. Used locally to read connected Bluetooth earbud/watch names and battery levels for the Smart Dome's **Devices & Steps** face.
- **Physical Activity (`ACTIVITY_RECOGNITION`)**: Strictly optional. Reads Android's on-device hardware step counter (`TYPE_STEP_COUNTER`) locally to show your daily steps in the **Devices & Steps** dome.
- **Do Not Disturb Access (`ACCESS_NOTIFICATION_POLICY`)**: Strictly optional. Used only when you tap **Do Not Disturb** inside the Radial Edge Wheel to toggle Android's local interruption filter.
- **Install updates (`REQUEST_INSTALL_PACKAGES`)**: When you request an update, Spine downloads the APK to its private cache and verifies the package, version and signer. Android asks you to approve installation. Daily checks never install updates.
- **Coarse Location (`ACCESS_COARSE_LOCATION`) & Internet (`INTERNET`)**: Used solely when you configure a weather city or enable local weather to fetch forecasts from [Open-Meteo](https://open-meteo.com/), or when you check for or download app updates from GitHub Releases. No personal identifiers or advertising IDs are sent.

## Third-Party Services

The only external network requests Spine makes are:
- [Open-Meteo](https://open-meteo.com/)'s public weather API (`api.open-meteo.com` / `geocoding-api.open-meteo.com`) when live weather is configured.
- GitHub's public Releases API (`api.github.com/repos/JD011089/spine-launcher/releases/latest`) when you manually check for updates or leave automatic daily update checks enabled.
- GitHub Releases and its asset servers when you tap Download update.
- GitHub (`raw.githubusercontent.com/JD011089/spine-launcher/...`) when you open or refresh the optional **Spine Icon Store** or download an official Spine icon pack (verified locally by SHA-256 checksum and package ID before Android prompts to install).

## Contact

If you have questions or find a privacy/security issue, please open an issue on the [Spine Launcher GitHub repository](https://github.com/JD011089/spine-launcher/issues).
