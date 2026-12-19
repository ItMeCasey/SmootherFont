#!/usr/bin/env python3
"""Build SmootherFont's proportionalized, baseline-normalized minecraft_smooth_regular.ttf
from IdreesInc/Miracode v1.0 (SIL Open Font License 1.1).

Usage:
    C:\\Python313\\python.exe scripts/build_minecraft_smooth_font.py [local_miracode.ttf]
"""

from __future__ import annotations

import io
import sys
import urllib.request
from pathlib import Path

from fontTools.ttLib import TTFont

MIRACODE_TTF_URL = "https://github.com/IdreesInc/Miracode/releases/download/v1.0/Miracode.ttf"
MIRACODE_LICENSE_URL = "https://raw.githubusercontent.com/IdreesInc/Miracode/main/LICENSE"

REPO_ROOT = Path(__file__).resolve().parent.parent
FONTS_DIR = REPO_ROOT / "core" / "src" / "main" / "resources" / "assets" / "smootherfont" / "fonts"
OUTPUT_TTF = FONTS_DIR / "minecraft_smooth_regular.ttf"
OUTPUT_LICENSE = FONTS_DIR / "OFL-1.1-Miracode.txt"

Y_SHIFT = -288          # Shifts 'O' from y=[288, 2016] to y=[0, 1728], descenders to [-256, 1216]
TARGET_LSB = 64
SIDEBEARING_TOTAL = 256  # lsb(64) + rsb(192) -> ~1.04 GUI px inter-letter gap at BASE_FONT_SIZE=10.5
SPACE_ADV = 1024         # ~4.15 GUI px at BASE_FONT_SIZE=10.5

NAME_ENTRIES = {
    0: "Copyright (c) 2022 Idrees Hassan (Miracode, SIL OFL 1.1); proportional Minecraft UI metrics adapted for SmootherFont.",
    1: "Minecraft Smooth",
    2: "Regular",
    3: "MinecraftSmooth-Regular-SmootherFont",
    4: "Minecraft Smooth Regular",
    5: "Version 1.0",
    6: "MinecraftSmooth-Regular",
    13: "This Font Software is licensed under the SIL Open Font License, Version 1.1.",
    14: "https://scripts.sil.org/OFL",
}


def download_bytes(url: str) -> bytes:
    req = urllib.request.Request(url, headers={"User-Agent": "SmootherFont-FontBuilder/1.0"})
    with urllib.request.urlopen(req, timeout=30) as resp:
        return resp.read()


def is_box_or_braille(cps: list[int]) -> bool:
    return any((0x2500 <= cp <= 0x259F) or (0x2800 <= cp <= 0x28FF) for cp in cps)


def is_space_glyph(cps: list[int]) -> bool:
    return any(cp in (0x0020, 0x00A0) for cp in cps)


def transform_font(ttf_bytes: bytes) -> TTFont:
    tt = TTFont(io.BytesIO(ttf_bytes))
    cmap = tt.getBestCmap() or {}
    glyph_to_cps: dict[str, list[int]] = {}
    for cp, gname in cmap.items():
        glyph_to_cps.setdefault(gname, []).append(cp)

    glyf = tt["glyf"]
    hmtx = tt["hmtx"].metrics

    for gname in tt.getGlyphOrder():
        gl = glyf[gname]
        if gl.isComposite():
            raise ValueError(f"Unexpected composite glyph in Miracode: {gname}")

        cps = glyph_to_cps.get(gname, [])
        if gl.numberOfContours > 0:
            gl.recalcBounds(glyf)
            if is_box_or_braille(cps):
                gl.coordinates.translate((0, Y_SHIFT))
                gl.recalcBounds(glyf)
            else:
                dx = TARGET_LSB - gl.xMin
                gl.coordinates.translate((dx, Y_SHIFT))
                gl.recalcBounds(glyf)
                width = gl.xMax - gl.xMin
                hmtx[gname] = (width + SIDEBEARING_TOTAL, gl.xMin)
        elif is_space_glyph(cps):
            hmtx[gname] = (SPACE_ADV, 0)

    # Vertical metrics: STBTruetype scale for pixelHeight=10.5 gives capHeight 10.5 * 1728 / 2592 = 7.00 GUI px
    tt["hhea"].ascent = 2160
    tt["hhea"].descent = -432
    tt["hhea"].lineGap = 0

    os2 = tt["OS/2"]
    os2.sTypoAscender = 2160
    os2.sTypoDescender = -432
    os2.sTypoLineGap = 0
    os2.usWinAscent = 2560
    os2.usWinDescent = 512
    if os2.version >= 2:
        os2.sCapHeight = 1728
        os2.sxHeight = 1216

    tt["post"].isFixedPitch = 0

    # Strip OpenType programming ligature tables so ->, ==, TODO: etc. never ligate
    for table in ("GSUB", "GPOS", "GDEF"):
        if table in tt:
            del tt[table]

    name_table = tt["name"]
    for name_id, value in NAME_ENTRIES.items():
        name_table.setName(value, name_id, 3, 1, 0x409)
        name_table.setName(value, name_id, 1, 0, 0)

    return tt


def main() -> int:
    FONTS_DIR.mkdir(parents=True, exist_ok=True)

    if len(sys.argv) > 1:
        local_path = Path(sys.argv[1])
        print(f"Reading local Miracode TTF: {local_path}")
        ttf_bytes = local_path.read_bytes()
    else:
        print(f"Downloading Miracode TTF: {MIRACODE_TTF_URL}")
        ttf_bytes = download_bytes(MIRACODE_TTF_URL)
    print(f"Source TTF size: {len(ttf_bytes)} bytes")

    print(f"Downloading Miracode LICENSE: {MIRACODE_LICENSE_URL}")
    license_bytes = download_bytes(MIRACODE_LICENSE_URL)

    tt = transform_font(ttf_bytes)
    tt.save(str(OUTPUT_TTF))
    OUTPUT_LICENSE.write_bytes(license_bytes)

    print(f"Wrote {OUTPUT_TTF} ({OUTPUT_TTF.stat().st_size} bytes)")
    print(f"Wrote {OUTPUT_LICENSE} ({OUTPUT_LICENSE.stat().st_size} bytes)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
