# Privacy Policy — Spine Launcher

**Last Updated:** December 2026

Spine Launcher is designed to be **100% on-device and privacy-first**. We do not run servers, collect analytics, serve ads, track your usage, or sell or share personal data.

## Data Handled Locally on Your Device

All settings, decks, custom sub-trays, nicknames, quick notes, and focus checklists are stored solely on your phone using Android Jetpack DataStore (and optionally exported by you as a local `spine_backup.json` file).

## Optional Permissions & Why They Are Requested

Every permission below is optional and only used to power the specific feature you enable:

- **Installed Apps (`QUERY_ALL_PACKAGES`)**: Core home screen functionality required to discover installed apps, launch them, and load optional third-party icon packs. Your app list never leaves your device.
- **Notification Access (`BIND_NOTIFICATION_LISTENER_SERVICE`)**: Powers unread dots, the Quiet Alert Digest, inline `RemoteInput` quick replies, and Media Stage playback controls. Notification contents are held in memory only and never logged or transmitted.
- **Accessibility Service (`BIND_ACCESSIBILITY_SERVICE`)**: Strictly optional and configured with `canRetrieveWindowContent="false"`. Used solely to execute **Double-Tap to Lock Screen** and **Swipe Down to Expand Notification Shade** when you trigger those gestures. Spine never reads screen content, text input, or personal information.
- **Usage Access (`PACKAGE_USAGE_STATS`)**: Strictly optional. Used locally to compute today's open count and foreground minutes for apps you add to **Mindful "Breathe Pause"**.
- **Calendar (`READ_CALENDAR`)**: Strictly optional. Reads your next 3 upcoming events locally to show on the Day Timeline card.
- **Contacts (`READ_CONTACTS`)**: Strictly optional. Queries matching contact names and phone numbers locally when you type in Universal Search so you can Call or SMS directly.
- **Coarse Location (`ACCESS_COARSE_LOCATION`) & Internet (`INTERNET`)**: Used solely when you configure a weather city or enable local weather to fetch forecasts from [Open-Meteo](https://open-meteo.com/). No personal identifiers or advertising IDs are sent.

## Third-Party Services

The only external network request Spine makes is to Open-Meteo's public weather API (`api.open-meteo.com` / `geocoding-api.open-meteo.com`) when live weather is configured.

## Contact

If you have questions or find a privacy/security issue, please open an issue on the Spine Launcher GitHub repository.
