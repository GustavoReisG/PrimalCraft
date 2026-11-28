#!/usr/bin/env python3
"""Generate chisel / chisel_head / mold / knapping textures from iron_chisel_head.png."""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ITEM = ROOT / "src/main/resources/assets/primalcraft/textures/item"
KNAP = ROOT / "src/main/resources/data/primalcraft/knapping_patterns"

# Dark → light metal ramps (handle stays wooden).
PALETTES: dict[str, list[tuple[int, int, int]]] = {
    "flint": [(28, 28, 30), (48, 48, 50), (72, 72, 74), (100, 100, 102), (140, 140, 142)],
    "copper": [(110, 55, 35), (150, 75, 45), (190, 105, 65), (220, 140, 95), (240, 175, 130)],
    "iron": [],  # keep source
    "golden": [(130, 95, 20), (180, 140, 28), (220, 180, 45), (240, 210, 90), (255, 240, 160)],
    "amethyst": [(55, 20, 75), (95, 40, 130), (140, 75, 185), (175, 120, 220), (215, 170, 250)],
    "diamond": [(25, 95, 115), (45, 155, 175), (70, 200, 220), (130, 230, 245), (195, 250, 255)],
    "obsidian": [(12, 6, 22), (28, 12, 45), (45, 22, 70), (75, 40, 100), (110, 70, 130)],
    "netherite": [(35, 28, 32), (55, 42, 48), (75, 58, 62), (95, 75, 78), (120, 95, 90)],
}

# Place inventory head onto the diagonal wooden handle tip.
HEAD_ON_HANDLE_DX = 2
HEAD_ON_HANDLE_DY = -3


def is_metal(r: int, g: int, b: int, a: int) -> bool:
    if a < 16:
        return False
    return abs(r - g) <= 18 and abs(g - b) <= 18 and abs(r - b) <= 18


def luma(r: int, g: int, b: int) -> float:
    return 0.299 * r + 0.587 * g + 0.114 * b


def map_metal(r: int, g: int, b: int, ramp: list[tuple[int, int, int]]) -> tuple[int, int, int]:
    t = max(0.0, min(1.0, (luma(r, g, b) - 40.0) / (255.0 - 40.0)))
    idx = t * (len(ramp) - 1)
    i0 = int(idx)
    i1 = min(len(ramp) - 1, i0 + 1)
    f = idx - i0
    c0, c1 = ramp[i0], ramp[i1]
    return (
        int(c0[0] + (c1[0] - c0[0]) * f),
        int(c0[1] + (c1[1] - c0[1]) * f),
        int(c0[2] + (c1[2] - c0[2]) * f),
    )


def recolor_head(src: Image.Image, material: str) -> Image.Image:
    ramp = PALETTES[material]
    out = Image.new("RGBA", src.size, (0, 0, 0, 0))
    sp, op = src.load(), out.load()
    for y in range(src.height):
        for x in range(src.width):
            r, g, b, a = sp[x, y]
            if a < 16:
                continue
            if ramp:
                nr, ng, nb = map_metal(r, g, b, ramp)
                op[x, y] = (nr, ng, nb, a)
            else:
                op[x, y] = (r, g, b, a)
    return out


def wood_handle(full_chisel: Image.Image) -> Image.Image:
    """Keep non-metal pixels from the reference full chisel (wooden shaft)."""
    out = Image.new("RGBA", full_chisel.size, (0, 0, 0, 0))
    sp, op = full_chisel.load(), out.load()
    for y in range(full_chisel.height):
        for x in range(full_chisel.width):
            r, g, b, a = sp[x, y]
            if a < 16 or is_metal(r, g, b, a):
                continue
            op[x, y] = (r, g, b, a)
    return out


def compose_chisel(handle: Image.Image, head: Image.Image) -> Image.Image:
    out = handle.copy()
    hp, op = head.load(), out.load()
    for y in range(head.height):
        for x in range(head.width):
            r, g, b, a = hp[x, y]
            if a < 16:
                continue
            dx, dy = x + HEAD_ON_HANDLE_DX, y + HEAD_ON_HANDLE_DY
            if 0 <= dx < out.width and 0 <= dy < out.height:
                op[dx, dy] = (r, g, b, a)
    return out


def knapping_mask(src: Image.Image) -> Image.Image:
    out = Image.new("RGBA", src.size, (0, 0, 0, 255))
    sp, op = src.load(), out.load()
    for y in range(src.height):
        for x in range(src.width):
            r, g, b, a = sp[x, y]
            if a >= 16:
                op[x, y] = (255, 255, 255, 255)
    return out


def make_mold(cavity: Image.Image, clay_path: Path, fired: bool) -> Image.Image:
    base = Image.open(clay_path).convert("RGBA")
    if base.size != cavity.size:
        base = base.resize(cavity.size, Image.NEAREST)
    out = base.copy()
    bp, cp, op = base.load(), cavity.load(), out.load()
    for y in range(out.height):
        for x in range(out.width):
            cr, cg, cb, ca = cp[x, y]
            if cr > 200:  # white cavity
                br, bg, bb, ba = bp[x, y]
                if fired:
                    op[x, y] = (max(0, br - 40), max(0, bg - 45), max(0, bb - 50), ba)
                else:
                    op[x, y] = (max(0, br - 35), max(0, bg - 30), max(0, bb - 25), ba)
    return out


def main() -> None:
    head_src_path = ITEM / "iron_chisel_head.png"
    full_ref_path = ITEM / "iron_chisel.png"
    head_src = Image.open(head_src_path).convert("RGBA")
    full_ref = Image.open(full_ref_path).convert("RGBA")
    handle = wood_handle(full_ref)

    ITEM.mkdir(parents=True, exist_ok=True)
    KNAP.mkdir(parents=True, exist_ok=True)

    clay = ITEM / "clay_mold.png"
    fired_clay = ITEM / "fired_clay_mold.png"
    if not fired_clay.exists():
        fired_clay = clay

    for mat in PALETTES:
        head = recolor_head(head_src, mat)
        head.save(ITEM / f"{mat}_chisel_head.png")
        compose_chisel(handle, head).save(ITEM / f"{mat}_chisel.png")
        print(f"wrote {mat}_chisel(+_head)")

    mask = knapping_mask(head_src)
    mask.save(KNAP / "flint_chisel_head.png")
    print("wrote knapping flint_chisel_head.png")

    make_mold(mask, clay, False).save(ITEM / "clay_mold_chisel_head.png")
    make_mold(mask, fired_clay, True).save(ITEM / "fired_clay_mold_chisel_head.png")
    print("wrote mold textures")


if __name__ == "__main__":
    main()
