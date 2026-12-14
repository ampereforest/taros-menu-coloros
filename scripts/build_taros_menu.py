#!/usr/bin/env python3
"""
Standalone builder for Taro's Menu on stock ColorOS 17 Settings.apk.
Applies unified smali patches cleanly, compiles all Java sources with javac + d8,
injects bytecode into classes.dex / classes2.dex / classes14.dex, repacks with
16 KB alignment, and optionally signs V1/V2/V3.
"""
from __future__ import annotations

import argparse
import os
import pathlib
import shutil
import subprocess
import tempfile
import zipfile


def run(cmd: list[str], cwd: pathlib.Path | None = None) -> None:
    env = os.environ.copy()
    env.setdefault("JAVA_TOOL_OPTIONS", "-Xmx4g")
    subprocess.run([str(c) for c in cmd], check=True, cwd=str(cwd) if cwd else None, env=env)


def is_sig_file(name: str) -> bool:
    if not name.startswith("META-INF/"):
        return False
    base = name[len("META-INF/"):]
    return "/" not in base and (base == "MANIFEST.MF" or base.endswith((".SF", ".RSA", ".DSA", ".EC")))


def apply_patch(patch_file: pathlib.Path, target_dir: pathlib.Path) -> None:
    run(["patch", "-p1", "--batch", "--forward", "-i", str(patch_file)], cwd=target_dir)


def main() -> int:
    ap = argparse.ArgumentParser(description="Build Taro's Menu into stock ColorOS 17 Settings.apk")
    ap.add_argument("--stock-apk", required=True, type=pathlib.Path)
    ap.add_argument("--out-apk", required=True, type=pathlib.Path)
    ap.add_argument("--work-dir", required=True, type=pathlib.Path, help="Isolated build directory")
    ap.add_argument("--android-jar", required=True, type=pathlib.Path)
    ap.add_argument("--d8", required=True, type=pathlib.Path)
    ap.add_argument("--baksmali", required=True, type=pathlib.Path)
    ap.add_argument("--smali", required=True, type=pathlib.Path)
    ap.add_argument("--zipalign", required=True, type=pathlib.Path)
    ap.add_argument("--apksigner-jar", type=pathlib.Path)
    ap.add_argument("--keystore", type=pathlib.Path)
    ap.add_argument("--keypass", type=str)
    args = ap.parse_args()

    repo_root = pathlib.Path(__file__).resolve().parent.parent
    work = args.work_dir.resolve()
    if work.exists():
        shutil.rmtree(work)
    work.mkdir(parents=True)

    # 1. Compile stubs + Taro's Menu Java sources -> d8 -> baksmali
    stub_cls = work / "stub_cls"
    src_cls = work / "src_cls"
    dex_out = work / "compiled_dex"
    smali_compiled = work / "compiled_smali"
    for d in (stub_cls, src_cls, dex_out, smali_compiled):
        d.mkdir(parents=True)

    stubs = sorted(str(p) for p in (repo_root / "settings/stubs").rglob("*.java"))
    sources = sorted(str(p) for p in (repo_root / "settings/src").rglob("*.java"))
    print(f"[1/6] Compiling {len(stubs)} stubs + {len(sources)} Taro's Menu Java sources...")
    run(["javac", "-source", "11", "-target", "11", "-cp", str(args.android_jar),
         "-d", str(stub_cls), *stubs])
    run(["javac", "-source", "11", "-target", "11",
         "-cp", f"{args.android_jar}{os.pathsep}{stub_cls}",
         "-d", str(src_cls), *sources])

    class_files = sorted(str(p) for p in src_cls.rglob("*.class"))
    run([str(args.d8), "--min-api", "33", "--lib", str(args.android_jar),
         "--output", str(dex_out), *class_files])
    run([str(args.baksmali), "d", "-o", str(smali_compiled), str(dex_out / "classes.dex")])

    # 2. Disassemble stock classes.dex, classes2.dex, classes14.dex
    print("[2/6] Disassembling stock Settings.apk DEX slices (classes, classes2, classes14)...")
    with zipfile.ZipFile(args.stock_apk, "r") as zf:
        for dn in ("classes.dex", "classes2.dex", "classes14.dex"):
            (work / dn).write_bytes(zf.read(dn))

    s1, s2, s14 = work / "s1", work / "s2", work / "s14"
    run([str(args.baksmali), "d", "-o", str(s1), str(work / "classes.dex")])
    run([str(args.baksmali), "d", "-o", str(s2), str(work / "classes2.dex")])
    run([str(args.baksmali), "d", "-o", str(s14), str(work / "classes14.dex")])

    # 3. Apply clean unified smali patches
    print("[3/6] Applying unified smali patches...")
    patches = repo_root / "patches"
    apply_patch(patches / "settings_MoreSystemSettingsFragment_TaroMenu.patch", s2)
    apply_patch(patches / "settings_OplusSettingsGateway_TaroMenu.patch", s2)
    apply_patch(patches / "settings_AboutDeviceOtaUpdatePreference_CustomAboutCard.patch", s14)

    # 4. Copy compiled Taro's Menu smali classes into their target DEX slices
    print("[4/6] Installing compiled smali classes...")
    # classes.dex: development/memkiller/* + display/hdr/HdrLevelSeekBar*
    for rel in [
        "com/oplus/settings/feature/othersettings/development/memkiller",
        "com/oplus/settings/feature/display/hdr",
    ]:
        src_d = smali_compiled / rel
        dst_d = s1 / rel
        dst_d.mkdir(parents=True, exist_ok=True)
        for sf in src_d.glob("*.smali"):
            shutil.copy2(sf, dst_d / sf.name)

    # classes2.dex: othersettings/taro/*
    taro_rel = "com/oplus/settings/feature/othersettings/taro"
    (s2 / taro_rel).mkdir(parents=True, exist_ok=True)
    for sf in (smali_compiled / taro_rel).glob("*.smali"):
        shutil.copy2(sf, s2 / taro_rel / sf.name)

    # classes14.dex: widget/preference/{CustomAboutBannerController,NewAboutCardHelper}* + shared CustomAboutMediaView/TaroCustomAboutPrefs
    wp_rel = "com/oplus/settings/widget/preference"
    (s14 / wp_rel).mkdir(parents=True, exist_ok=True)
    for sf in (smali_compiled / wp_rel).glob("*.smali"):
        shutil.copy2(sf, s14 / wp_rel / sf.name)
    (s14 / taro_rel).mkdir(parents=True, exist_ok=True)
    for pat in ("CustomAboutMediaView*.smali", "TaroCustomAboutPrefs*.smali"):
        for sf in (smali_compiled / taro_rel).glob(pat):
            shutil.copy2(sf, s14 / taro_rel / sf.name)

    # 5. Reassemble DEXes
    print("[5/6] Assembling patched DEXes...")
    new_c1, new_c2, new_c14 = work / "new_classes.dex", work / "new_classes2.dex", work / "new_classes14.dex"
    run([str(args.smali), "a", "-o", str(new_c1), str(s1)])
    run([str(args.smali), "a", "-o", str(new_c2), str(s2)])
    run([str(args.smali), "a", "-o", str(new_c14), str(s14)])

    # 6. Repack APK, 16 KB zipalign, optional V1/V2/V3 sign
    print("[6/6] Repacking, 16 KB aligning, and verifying APK...")
    unsigned = work / "Settings_unsigned.apk"
    aligned = work / "Settings_aligned.apk"
    replacements = {
        "classes.dex": new_c1.read_bytes(),
        "classes2.dex": new_c2.read_bytes(),
        "classes14.dex": new_c14.read_bytes(),
    }
    with zipfile.ZipFile(args.stock_apk, "r") as zin, zipfile.ZipFile(unsigned, "w") as zout:
        for info in zin.infolist():
            if is_sig_file(info.filename):
                continue
            data = replacements.get(info.filename)
            if data is None:
                data = zin.read(info.filename)
            ni = zipfile.ZipInfo(info.filename, date_time=(2009, 1, 1, 0, 0, 0))
            ni.compress_type = info.compress_type
            ni.external_attr = info.external_attr
            zout.writestr(ni, data)

    run([str(args.zipalign), "-f", "-P", "16", "4", str(unsigned), str(aligned)])
    run([str(args.zipalign), "-c", "-P", "16", "4", str(aligned)])

    args.out_apk.parent.mkdir(parents=True, exist_ok=True)
    if args.apksigner_jar and args.keystore and args.keypass:
        run([
            "java", "-jar", str(args.apksigner_jar), "sign",
            "--ks", str(args.keystore),
            "--ks-pass", f"pass:{args.keypass}",
            "--v1-signing-enabled", "true",
            "--v2-signing-enabled", "true",
            "--v3-signing-enabled", "true",
            "--out", str(args.out_apk),
            str(aligned),
        ])
        run(["java", "-jar", str(args.apksigner_jar), "verify", "--verbose", str(args.out_apk)])
    else:
        shutil.copy2(aligned, args.out_apk)

    print(f"[DONE] Built Taro's Menu Settings.apk -> {args.out_apk} ({args.out_apk.stat().st_size:,} B)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
