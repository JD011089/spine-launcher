# Privacy Policy — Spine Launcher

**Last Updated:** December 2026  
**Publisher:** wideloftlabs

Spine Launcher is designed to be **100% on-device and privacy-first**. We do not run servers, collect analytics, serve ads, track your usage, or sell or share personal data.

## Data Handled Locally on Your Device

All settings, decks, custom sub-trays, T9 muscle-memory pins, nicknames, quick notes, and focus checklists are stored solely on your phone using Android Jetpack DataStore. Android cloud Auto Backup is disabled (`android:allowBackup="false"`) so your preferences are never automatically uploaded to cloud servers — you remain in full control via optional manual local `spine_backup.json` export and import. On-device wallpaper color mood analysis and the optional Spine Standby ambient-light sensor (for automatic OLED Sleep Shield) run 100% locally in memory with zero extra permissions and never leave your device.

## Optional Permissions & Why They Are Requested

Every permission below is optional (except listing apps as a home launcher) and only used to power the specific feature you enable:

- **Installed Apps (`QUERY_ALL_PACKAGES`)**: Core home screen functionality required to discover installed apps, launch them, and load optional third-party icon packs. Your app list never leaves your device.
- **Hidden Profiles (`ACCESS_HIDDEN_PROFILES`)**: Optional on Android 15+. Used locally when Spine is your default home launcher to detect and show/hide Work Profile and Private Space tabs in the app drawer.
- **Notification Access (`BIND_NOTIFICATION_LISTENER_SERVICE`)**: Powers live unread badges (numbers or dots), the Quiet Alert Digest, inline `RemoteInput` quick replies, other-deck notification indicators, and Center Dome Now Playing controls. Notification contents are held in memory only and never logged or transmitted.
- **Accessibility Service (`BIND_ACCESSIBILITY_SERVICE`)**: Strictly optional and configured with `canRetrieveWindowContent="false"`. Used solely to execute **Double-Tap to Lock Screen** and **Swipe Down to Expand Notification Shade** when you trigger those gestures. Spine never reads screen content, text input, or personal information.
- **Usage Access (`PACKAGE_USAGE_STATS`)**: Strictly optional. Used locally to compute today's open count and foreground minutes for apps you add to **Mindful "Breathe Pause"**.
- **Calendar (`READ_CALENDAR`)**: Strictly optional. Reads your next upcoming events locally to show on the Home glance pill and Agenda card.
- **Contacts (`READ_CONTACTS`)**: Strictly optional. Queries matching contact names and phone numbers locally when you type in Universal Search or T9 so you can Call or SMS directly.
- **Wallpaper (`SET_WALLPAPER`)**: Used only when you apply a built-in Spine Studio wallpaper or Day/Night custom photo wallpaper directly to your Home or Lock Screen.
- **Bluetooth (`BLUETOOTH_CONNECT`)**: Strictly optional. Used locally to read connected Bluetooth earbud/watch names and battery levels for the Smart Dome's **Devices & Steps** face.
- **Physical Activity (`ACTIVITY_RECOGNITION`)**: Strictly optional. Reads Android's on-device hardware step counter (`TYPE_STEP_COUNTER`) locally to show your daily steps in the **Devices & Steps** dome.
- **Do Not Disturb Access (`ACCESS_NOTIFICATION_POLICY`)**: Strictly optional. Used only when you tap **Do Not Disturb** to toggle Android's local interruption filter.
- **Coarse Location (`ACCESS_COARSE_LOCATION`) & Internet (`INTERNET`)**: Used solely when you configure a weather city or enable local GPS weather to fetch forecasts over HTTPS from [Open-Meteo](https://open-meteo.com/). Approximate coordinates are sent ephemerally only to return the forecast — no personal identifiers or advertising IDs are sent, and nothing is stored by Spine.
- **Install updates (`REQUEST_INSTALL_PACKAGES` — GitHub Edition Only)**: Included **only** in the direct GitHub APK edition (removed completely from the Google Play edition). When you request an update or official icon pack in the GitHub edition, Spine downloads the APK to its private cache and verifies the package, version, SHA-256 checksum, and signer before Android asks you to approve installation.

## Third-Party Services

- **Google Play Edition:** The **only** external network request Spine makes is to [Open-Meteo](https://open-meteo.com/)'s public HTTPS weather API (`api.open-meteo.com` / `geocoding-api.open-meteo.com`) when you opt into live weather.
- **GitHub Direct APK Edition:** In addition to optional Open-Meteo weather, the GitHub edition optionally checks GitHub's public Releases API (`api.github.com/repos/JD011089/spine-launcher/releases/latest`) and `raw.githubusercontent.com/JD011089/spine-launcher/...` for launcher updates and official icon packs.

## Contact

If you have questions or find a privacy/security issue, please open an issue on the [Spine Launcher GitHub repository](https://github.com/JD011089/spine-launcher/issues).
