# Taro's Menu for ColorOS 17

Native COUI customization hub integrated into **Settings > Additional settings > Taro's Menu** on ColorOS 17 (`Settings.apk` + rootless `init`/SELinux backends).

## Screenshots

| Taro's Menu | Custom About Device Card | Color Wheel & Visibility | About Device |
| :---: | :---: | :---: | :---: |
| ![Taro's Menu](docs/screenshots/01_taros_menu.png) | ![Custom about device card](docs/screenshots/02_custom_about_card.png) | ![Color wheel](docs/screenshots/03_custom_about_color_wheel.png) | ![About device](docs/screenshots/04_about_device_card.png) |

## Included Features

- **Disable memory killer** — Zero-loop, event-driven native C LMKD floor controller (`0–500 MB` slider in `50 MB` steps). See the dedicated repository [**ampereforest/disable_lmkd_coloros**](https://github.com/ampereforest/disable_lmkd_coloros) for standalone documentation, SELinux CIL, and `MemFillTest`.
- **Disable cutout** — Toggle display cutout override cleanly via `Settings.Global.cos17_disable_cutout`.
- **Enable CPU boost** — Lifts WALT `smart_freq` IPC frequency ceilings via `persist.sys.oplus.cpu_boost` (triggered in `init`, zero background loops).
- **Enable Oplus Camera** — One-tap toggle for `com.oplus.camera` package state.
- **ANGLE graphics driver** — Quick entry to the per-app OpenGL-on-Vulkan ANGLE driver manager.
- **New about device card** — Switches `About device` to a full-bleed modern card layout with interactive spring press feedback.
- **Custom about device card** — Live preview (`ColorOS1506.mp4` default orb), custom image/video import + audio toggle, smooth `0–100%` RenderEffect blur slider, 3 visibility toggles (`Hide ColorOS`, `Hide version`, smart auto-hide `Hide Version up to date`), native ColorOS Color Wheel text/logo tint, and one-tap Reset.
- **Dirty flash workaround** — Schedules a one-shot early-boot `/data/system/package_cache` cleanup (`sys.cos17.run_pkg_clean=1`) to recover cleanly after dirty ROM updates.

## Repository Layout

| Path | Purpose |
| :--- | :--- |
| `patches/` | Unified `.patch` files for stock ColorOS 17 `Settings.apk` (`MoreSystemSettingsFragment`, `OplusSettingsGateway`, `AboutDeviceOtaUpdatePreference`) and `services.jar` |
| `settings/src/` | Complete Java sources for `TaroMenuFragment`, feature toggles, and Custom About Device Card |
| `settings/stubs/` | Minimal compile-time Android/COUI stubs for standalone `javac` + `d8` builds |
| `backend/` | Rootless native C one-shot helpers (`cos17_memkiller_ctl.c`, `cos17_dexopt_once.c`), `init` `.rc` triggers, SELinux CIL, and `services.jar` observer |
| `magicos/kenas_spirit_staff/` | **Kena's Spirit Staff**: the Honor MagicOS port of the memory-killer control (Settings > System & updates), with smali sources, backend, builder and docs. See its [README](magicos/kenas_spirit_staff/README.md). |
| `scripts/build_taros_menu.py` | End-to-end Python builder that patches stock `Settings.apk`, compiles Java sources, and outputs a 16 KB-aligned APK |

## Building

```bash
python3 scripts/build_taros_menu.py \
  --stock-apk /path/to/stock_Settings.apk \
  --out-apk /path/to/Settings_taro.apk \
  --work-dir /tmp/taro_build \
  --android-jar /path/to/android.jar \
  --d8 /path/to/d8 \
  --baksmali /path/to/baksmali \
  --smali /path/to/smali \
  --zipalign /path/to/zipalign \
  --apksigner-jar /path/to/apksigner.jar \
  --keystore /path/to/release.p12 \
  --keypass "<password>"
```

## Notes

- Source-only repository (no prebuilt APKs or JARs).
- Backend triggers are strictly event-driven one-shot `init` actions — zero polling loops or `service.sh` daemons.
