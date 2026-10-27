#!/usr/bin/env python3
"""Export resources from a user-supplied Game Dev Story APK into the Gradle tree.

Bring-your-own APK: nothing proprietary is shipped in this repo.
Unpacks into app/src/main/:
  - assets/   — encrypted .dat archives, config, support_classes.jar
  - res/      — drawables, raw OGG, snd.inf, layouts

Usage:
  python tools/export_apk_resources.py
  python tools/export_apk_resources.py --apk vendor/gamedev-story-1.2.0.apk
  python tools/export_apk_resources.py --apk D:/path/to/game.apk --dry-run

Default APK search order:
  1. --apk argument
  2. vendor/gamedev-story-1.2.0.apk
"""

from __future__ import annotations

import argparse
import json
import shutil
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP_MAIN = ROOT / "app" / "src" / "main"
VENDOR = ROOT / "vendor"

# Core encrypted archives referenced by GameRuntime / BootLoadScene.
REQUIRED_ASSET_BASENAMES = frozenset(
    {
        "system.dat",
        "game.dat",
        "com.dat",
        "xls.dat",
        "load.dat",
    }
)

# Optional but present in v1.2.0 APK.
OPTIONAL_ASSET_PREFIXES = (
    "assets/support_classes.jar",
    "assets/config.bin",
)


def resolve_apk(explicit: Path | None) -> Path:
    candidates: list[Path] = []
    if explicit is not None:
        candidates.append(explicit)
    candidates.append(VENDOR / "gamedev-story-1.2.0.apk")
    for path in candidates:
        if path.is_file():
            return path.resolve()
    msg = (
        "APK not found. Place gamedev-story-1.2.0.apk in vendor/ or pass --apk PATH.\n"
        "Searched:\n"
        + "\n".join(f"  - {p}" for p in candidates)
    )
    raise FileNotFoundError(msg)


def should_export_zip_entry(name: str) -> bool:
    if name.endswith("/"):
        return False
    if name.startswith("assets/"):
        return True
    if name.startswith("res/"):
        return True
    return False


def export_from_apk(apk_path: Path, dest_main: Path, dry_run: bool) -> dict:
    assets_dir = dest_main / "assets"
    res_dir = dest_main / "res"
    stats = {
        "apk": str(apk_path),
        "assets_written": 0,
        "res_written": 0,
        "asset_files": [],
        "res_files": [],
        "missing_required": [],
    }

    with zipfile.ZipFile(apk_path) as zf:
        entries = [n for n in zf.namelist() if should_export_zip_entry(n)]
        if not dry_run:
            assets_dir.mkdir(parents=True, exist_ok=True)
            res_dir.mkdir(parents=True, exist_ok=True)

        for name in sorted(entries):
            out_path = dest_main / Path(*name.split("/"))
            if dry_run:
                if name.startswith("assets/"):
                    stats["assets_written"] += 1
                    stats["asset_files"].append(name)
                else:
                    stats["res_written"] += 1
                    stats["res_files"].append(name)
                continue

            out_path.parent.mkdir(parents=True, exist_ok=True)
            out_path.write_bytes(zf.read(name))
            if name.startswith("assets/"):
                stats["assets_written"] += 1
                stats["asset_files"].append(name)
            else:
                stats["res_written"] += 1
                stats["res_files"].append(name)

    present_basenames = {
        Path(p).name for p in stats["asset_files"] if p.startswith("assets/")
    }
    stats["missing_required"] = sorted(REQUIRED_ASSET_BASENAMES - present_basenames)
    return stats


def write_manifest(stats: dict, dest: Path) -> None:
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(json.dumps(stats, indent=2) + "\n", encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", type=Path, default=None, help="Path to gamedev-story-1.2.0.apk")
    parser.add_argument("--dest", type=Path, default=APP_MAIN, help="Gradle app/src/main directory")
    parser.add_argument("--dry-run", action="store_true", help="List what would be extracted")
    args = parser.parse_args()

    try:
        apk_path = resolve_apk(args.apk)
    except FileNotFoundError as exc:
        print(exc, file=sys.stderr)
        return 1

    print(f"APK: {apk_path}")
    print(f"Dest: {args.dest.resolve()}")
    if args.dry_run:
        print("(dry run — no files written)")

    stats = export_from_apk(apk_path, args.dest, args.dry_run)

    print(f"assets: {stats['assets_written']} files")
    print(f"res:    {stats['res_written']} files")
    if stats["missing_required"]:
        print("WARNING missing required .dat:", ", ".join(stats["missing_required"]), file=sys.stderr)
        return 2

    if not args.dry_run:
        manifest_path = ROOT / "tools" / "last-export.json"
        write_manifest(stats, manifest_path)
        print(f"Wrote {manifest_path}")

    print("Done.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
