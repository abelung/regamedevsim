# Building RDGS APK

## Expected workflow

```text
your APK in vendor/  →  export_apk_resources.py  →  Android Studio / gradlew assembleDebug
```

## Gradle settings

| Setting | Value | Notes |
|---------|-------|-------|
| `applicationId` | `org.rdgs.gamedev` | RDGS package id (does not replace a stock install) |
| `minSdk` | 21 | modern devices |
| `targetSdk` | 34 | sideload / adb install |
| `compileSdk` | 34 | |

Debug builds use `applicationIdSuffix ".debug"` → `org.rdgs.gamedev.debug`.

## Resource export details

`tools/export_apk_resources.py` unpacks these paths from **your** APK:

**Required assets** (game won't boot without them):

- `assets/system.dat`
- `assets/game.dat`
- `assets/com.dat`
- `assets/xls.dat`
- `assets/load.dat`

**Also exported:** `support_classes.jar`, `config.bin`, publisher meta files, full `res/**` (icon PNG, OGG in `res/raw/`).

Manifest summary written to `tools/last-export.json` (gitignored).

## AndroidManifest

Updated for API 34: `android:exported`, launcher intent-filter. No network permissions; the build is offline-only.

## Command line build

If Android SDK is installed:

```powershell
.\gradlew.bat assembleDebug
```

Set `local.properties`:

```properties
sdk.dir=C\:\\Users\\YOU\\AppData\\Local\\Android\\Sdk
```

## Install on phone

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

If install fails (signature clash with a stock install), uninstall the stock app or use the debug-suffix build only.

## Troubleshooting

| Symptom | Check |
|---------|-------|
| Black screen after launch | `assets/*.dat` exported? Logcat `AssetReader` / `BootLoadScene` |
| Missing icon at build | Re-run `export_apk_resources.py` (needs `res/drawable*/icon.png`) |
