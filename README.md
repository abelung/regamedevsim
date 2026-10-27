# RDGS — Rebuild Game Dev Story (Android)

**RDGS** is a Gradle project that builds an installable Android APK from this repository’s Java sources plus **your own** Game Dev Story v1.2.0 assets.

This repo ships **source and build tooling only**. Game data (encrypted `.dat` archives, audio, icons) is **not** included — you export them locally from a copy you own.

## Legal

- **Game Dev Story** and its assets are property of their respective rights holders (Ikarsoft / Kairosoft).
- Place your legally obtained APK under `vendor/` (gitignored). Do not commit binaries or exported assets.
- Use for personal builds only. Do not redistribute rebuilt APKs that contain proprietary assets.
- See [LICENSE](LICENSE).

## Quick start

### 1. Prerequisites

- [Android Studio](https://developer.android.com/studio) (Ladybug+ recommended)
- JDK 17 (bundled with Android Studio)
- Python 3.10+
- A legally owned **Game Dev Story** Android APK (v1.2.0)

### 2. Place your APK

```text
vendor/gamedev-story-1.2.0.apk
```

### 3. Export resources

```powershell
python tools/export_apk_resources.py
```

Writes into `app/src/main/`:

| Path | Content |
|------|---------|
| `assets/` | `system.dat`, `game.dat`, `com.dat`, `xls.dat`, `load.dat`, … |
| `res/` | icon, layouts, `res/raw/*.ogg`, `snd.inf` |

XML under `app/src/main/res/values*` is kept in git; binary drawables come from the export.

### 4. Build

1. **File → Open** → this repository in Android Studio
2. Let Gradle sync
3. **Build → Build Bundle(s) / APK(s) → Build APK(s)**
4. Output: `app/build/outputs/apk/debug/app-debug.apk`

Or from the command line (with Android SDK configured):

```powershell
.\gradlew.bat assembleDebug
```

Install: enable USB debugging → **Run**, or `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

## Project layout

```text
rdgs/
├── README.md
├── LICENSE
├── docs/BUILD.md
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/             ← application sources
│       ├── assets/           ← from export (local only)
│       └── res/              ← XML in git + binary from export
├── tools/
│   └── export_apk_resources.py
└── vendor/                   ← your APK here (gitignored)
```

## Package / version

| Item | Value |
|------|-------|
| Package | `org.rdgs.gamedev` |
| Target game version | 1.2.0 (versionCode 21) |
| Debug id | `org.rdgs.gamedev.debug` |

## Status

**Experimental.** Goal: runnable debug APK on modern Android (minSdk 21) using locally exported assets. See [docs/BUILD.md](docs/BUILD.md).
