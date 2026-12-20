#!/usr/bin/env python3
"""Path-agnostic DEX-only patcher for Honor MagicOS Settings.apk (Kena's Spirit Staff).

Builds the Kena's Spirit Staff entry into an unmodified MagicOS Settings.apk without touching
resources.arsc:
  * assembles the Kena smali sources into a new classes<N>.dex (N = first free index),
  * adds one `KenasSpiritStaffHelper.inject(this)` call to HwSystemDashboardFragment.onCreate,
  * keeps every other entry byte-identical (same compression), zipaligns (-P 16) and signs V2/V3.

Usage:
  build_p57_settings.py --src-apk Settings.apk --smali kena/settings_smali --out Settings_kena.apk
Signing (environment, nothing is stored in this file):
  KENA_KS=<keystore.jks> KENA_KS_ALIAS=<alias> KENA_KS_PASS=<password>
Tools: `smali`, `baksmali` on PATH; `zipalign`, `apksigner` from ANDROID_BUILD_TOOLS or PATH.
"""
import argparse
import os
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

DASHBOARD = "com/android/settings/HwSystemDashboardFragment.smali"
ANCHOR = re.compile(
    r"(\.method public onCreate\(Landroid/os/Bundle;\)V\n(?:.*\n)*?"
    r"    invoke-virtual \{p0, p1\}, Landroidx/fragment/app/Fragment;->setHasOptionsMenu\(Z\)V\n)"
)
INJECT = ("\n    invoke-static {p0}, Lcom/android/settings/dada/KenasSpiritStaffHelper;->"
          "inject(Lcom/android/settings/HwSystemDashboardFragment;)V\n")


def tool(name: str) -> str:
    bt = os.environ.get("ANDROID_BUILD_TOOLS")
    if bt and (Path(bt) / name).exists():
        return str(Path(bt) / name)
    found = shutil.which(name)
    if not found:
        sys.exit(f"missing tool: {name} (set ANDROID_BUILD_TOOLS or PATH)")
    return found


def run(cmd, secret=None):
    shown = " ".join("pass:***" if secret and str(c) == f"pass:{secret}" else str(c) for c in cmd)
    print("+", shown, flush=True)
    subprocess.run([str(c) for c in cmd], check=True)


def defined_classes(dex: bytes):
    """Yield the descriptors of the classes a dex defines (class_defs, not mere references)."""
    u32 = lambda off: int.from_bytes(dex[off:off + 4], "little")
    string_ids, type_ids = u32(0x3C), u32(0x44)
    defs_size, defs_off = u32(0x60), u32(0x64)
    for i in range(defs_size):
        type_idx = u32(defs_off + 32 * i)
        str_off = u32(string_ids + 4 * u32(type_ids + 4 * type_idx))
        while dex[str_off] & 0x80:   # skip the uleb128 utf16 length
            str_off += 1
        end = dex.index(b"\0", str_off + 1)
        yield dex[str_off + 1:end]


def dex_holding(apk: zipfile.ZipFile, smali_path: str) -> str:
    cls = ("L" + smali_path[:-len(".smali")] + ";").encode()
    for name in sorted(n for n in apk.namelist() if re.fullmatch(r"classes\d*\.dex", n)):
        data = apk.read(name)
        if cls in data and cls in set(defined_classes(data)):
            return name
    sys.exit(f"{smali_path} is not defined in any dex")


def next_dex_name(apk: zipfile.ZipFile) -> str:
    used = {n for n in apk.namelist() if re.fullmatch(r"classes\d*\.dex", n)}
    n = 2
    while f"classes{n}.dex" in used:
        n += 1
    return f"classes{n}.dex"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--src-apk", required=True, type=Path)
    ap.add_argument("--smali", required=True, type=Path)
    ap.add_argument("--out", required=True, type=Path)
    args = ap.parse_args()
    ks, alias, pw = (os.environ.get(k) for k in ("KENA_KS", "KENA_KS_ALIAS", "KENA_KS_PASS"))
    if not (ks and alias and pw):
        sys.exit("set KENA_KS, KENA_KS_ALIAS and KENA_KS_PASS")

    with tempfile.TemporaryDirectory(prefix="kena_build_") as tmp:
        work = Path(tmp)
        with zipfile.ZipFile(args.src_apk) as src:
            host_dex = dex_holding(src, DASHBOARD)
            new_dex = next_dex_name(src)
            (work / host_dex).write_bytes(src.read(host_dex))

        run(["smali", "a", args.smali, "-o", work / new_dex])
        run(["baksmali", "d", work / host_dex, "-o", work / "host_sm"])
        frag = work / "host_sm" / DASHBOARD
        text = frag.read_text()
        if INJECT.strip() in text:
            sys.exit("source APK is already patched")
        patched, count = ANCHOR.subn(lambda m: m.group(1) + INJECT, text, count=1)
        if count != 1:
            sys.exit("HwSystemDashboardFragment.onCreate anchor not found")
        frag.write_text(patched)
        run(["smali", "a", work / "host_sm", "-o", work / "host_patched.dex"])

        unaligned = work / "unaligned.apk"
        signature = re.compile(r"META-INF/(MANIFEST\.MF|.*\.(SF|RSA|DSA|EC))$")
        with zipfile.ZipFile(args.src_apk) as zin, zipfile.ZipFile(unaligned, "w") as zout:
            for info in zin.infolist():
                if signature.fullmatch(info.filename):
                    continue
                data = (work / "host_patched.dex").read_bytes() if info.filename == host_dex \
                    else zin.read(info.filename)
                zi = zipfile.ZipInfo(info.filename, date_time=info.date_time)
                zi.compress_type = info.compress_type
                zi.external_attr = info.external_attr
                zout.writestr(zi, data)
            zi = zipfile.ZipInfo(new_dex, date_time=(2026, 12, 20, 0, 0, 0))
            zi.compress_type = zipfile.ZIP_DEFLATED
            zout.writestr(zi, (work / new_dex).read_bytes())

        aligned = work / "aligned.apk"
        run([tool("zipalign"), "-P", "16", "-f", "4", unaligned, aligned])
        args.out.parent.mkdir(parents=True, exist_ok=True)
        run([tool("apksigner"), "sign", "--ks", ks, "--ks-key-alias", alias,
             "--ks-pass", f"pass:{pw}", "--key-pass", f"pass:{pw}",
             "--v1-signing-enabled", "false", "--v2-signing-enabled", "true",
             "--v3-signing-enabled", "true", "--out", args.out, aligned], secret=pw)
        idsig = Path(str(args.out) + ".idsig")
        if idsig.exists():
            idsig.unlink()
        run([tool("apksigner"), "verify", args.out])
    print(f"DONE {args.out} {args.out.stat().st_size} B (patched {host_dex}, added {new_dex})")


if __name__ == "__main__":
    main()
