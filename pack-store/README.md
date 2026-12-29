# Spine Icon Pack Store

This folder powers the built-in **Spine Icon Store** inside **Settings → Icon packs & style** in Spine Launcher.

## How it works

1. Spine Launcher fetches `pack-store/catalog.json` from this repository (`main` branch).
2. Each entry displays a preview banner, icon count, version badge, and install state (**Download**, **Update**, or **Apply / Active**).
3. Before launching Android's package installer, Spine downloads the APK into a private cache directory, verifies:
   - The download URL is HTTPS on an allowed GitHub host (`github.com` / `objects.githubusercontent.com` / `raw.githubusercontent.com`).
   - The file's **SHA-256** digest matches `sha256` in `catalog.json`.
   - The APK's `packageName` and `versionCode` match the catalog entry.
4. Once installed or updated, Spine automatically detects the package change, invalidates stale cached icons, and refreshes the pack list so the new icons appear immediately.

## Adding a new icon pack

1. Upload your signed icon pack APK to a GitHub Release on `JD011089/spine-launcher` (for example, a dedicated `packs-v1` release).
2. Compute its SHA-256 and byte size:
   ```bash
   sha256sum MyPack_v1.apk
   stat -c '%s' MyPack_v1.apk
   ```
3. Add a preview banner (recommended `800×420` WebP) under `pack-store/previews/<pack-id>.webp`.
4. Append an entry to the `packs` array in `pack-store/catalog.json` and push to `main`. Every Spine Launcher user will see the new pack immediately when they tap **Refresh** in **Settings → Icon packs & style**.
