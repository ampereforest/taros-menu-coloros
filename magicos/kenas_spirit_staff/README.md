# Kena's Spirit Staff (Honor MagicOS port)

The MagicOS counterpart of Taro's Menu. It adds one native entry, **Settings > System & updates >
Kena's Spirit Staff**, under *Software update*. Its first feature is the same memory-killer floor
control that Taro's Menu ships for ColorOS 17.

The page uses the stock Honor widgets (`HwSwitch`, `HwSeekBar`, card list), so it looks like the
rest of MagicOS Settings. The patch touches dex code only: `resources.arsc` is not modified.

## Features

- **Disable memory killer**: switch plus a `0–500 MB` slider in `50 MB` steps.
  - The switch writes `persist.sys.dada.disable_mem_killer` (`0`/`1`).
  - The slider writes `persist.sys.dada.mem_killer_floor_mb`.
  - Init reacts to those property changes and starts `dada_memkiller_ctl` once.
    That program rewrites `sys.lmk.minfree_levels`, and init then asks `lmkd` to re-read it.
  - Nothing runs in the background: no daemon, no polling loop.
- **Slider edge feedback**: reaching `0 MB` or `500 MB` with a finger plays
  `haptic.common.slider_continue`. This is the haptic the Honor framework `SeekBar` plays at its
  limits, so the edge feels the same as on the Display & brightness slider.
  - The intermediate 50 MB steps stay silent.
  - The haptic is skipped when *Haptic feedback* is turned off in Settings.

## Layout

| Path | Purpose |
| :--- | :--- |
| `settings_smali/com/android/settings/dada/` | `KenasSpiritStaffHelper` (adds the entry), `KenasSpiritStaffFragment` (page), `KenasSpiritStaffPreference` (switch, slider, summary, edge haptic) |
| `backend/daemons/dada_memkiller_ctl.c` | One-shot C helper. It reads the two properties, computes the LMKD minfree levels and sets `sys.lmk.minfree_levels`. It needs only `libc`/`libdl`. |
| `backend/init/dada_memkiller.rc` | Init property triggers that start the one-shot helper and set `lmkd.reinit` |
| `backend/selinux/dada_memkiller_plat_sepolicy.cil` | `dada_memkiller` domain (append to `plat_sepolicy.cil`; label `/system/bin/dada_memkiller_ctl` as `dada_memkiller_exec`) |
| `scripts/build_kenas_spirit_staff.py` | Builds the patched `Settings.apk` from a stock MagicOS `Settings.apk` |

## Building `Settings.apk`

Requirements:
- `smali` and `baksmali` on `PATH`;
- `zipalign` and `apksigner` from Android build-tools (on `PATH`, or set `ANDROID_BUILD_TOOLS`);
- a signing key that your system image accepts for `/system/priv-app/Settings`.

```bash
export KENA_KS=/path/to/keystore.jks KENA_KS_ALIAS=<alias> KENA_KS_PASS=<password>
python3 scripts/build_kenas_spirit_staff.py \
  --src-apk /path/to/stock/Settings.apk \
  --smali settings_smali \
  --out /path/to/Settings_kena.apk
```

The script does the following:
1. Assembles the smali sources into the next free `classesN.dex`.
2. Finds the dex that defines `HwSystemDashboardFragment` and adds one
   `KenasSpiritStaffHelper.inject(this)` call to its `onCreate`.
3. Copies every other entry unchanged, with its original compression.
4. Aligns the APK to 16 KiB and signs it with APK signature scheme v2 and v3.

The keystore password is read only from the environment, and the script masks it in its log
output.

## Building the helper

```bash
aarch64-linux-android34-clang -O2 -Wall -Wextra -o dada_memkiller_ctl backend/daemons/dada_memkiller_ctl.c
```

Install it as `/system/bin/dada_memkiller_ctl` (`0755`, `root:shell`). Add
`backend/init/dada_memkiller.rc` to `/system/etc/init/`.

## Checking it on a device

1. Open **Settings > System & updates > Kena's Spirit Staff**. The entry sits directly under
   *Software update*, in the same card.
2. Turn on **Disable memory killer**. Check that `getprop persist.sys.dada.disable_mem_killer`
   prints `1` and that the slider row appears.
3. Drag the slider fully left, then fully right.
   - Expected: one crisp edge haptic at `0 MB` and one at `500 MB`, with nothing in between.
   - `logcat` shows `HnVibratorManagerService: setHwVibrator on: ... type is haptic.common.slider_continue` for each edge.
   - `getprop persist.sys.dada.mem_killer_floor_mb` follows the slider in 50 MB steps.
4. Turn the switch off again. The property returns to `0` and the default memory killer comes back.
