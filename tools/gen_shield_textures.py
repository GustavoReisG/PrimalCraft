"""Generate large/small shield entity + item textures from vanilla shield UV layout."""
from __future__ import annotations

import math
import os
import urllib.request
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT_ENTITY = ROOT / "src/main/resources/assets/primalcraft/textures/entity/shield"
OUT_ITEM = ROOT / "src/main/resources/assets/primalcraft/textures/item"
VANILLA_URL = (
    "https://raw.githubusercontent.com/InventivetalentDev/minecraft-assets/1.20.1/"
    "assets/minecraft/textures/entity/shield_base_nopattern.png"
)
CACHE = ROOT / "tmp_shield" / "vanilla_nopattern.png"

# Material recolors: replace wood browns / iron greys
MATERIALS = {
    "wood": None,  # keep vanilla
    # wood body stays oak-like; metal rim/handle/rivets take the material color
    "copper": {
        "wood": None,
        "metal": [(230, 160, 115), (198, 120, 75), (155, 85, 50), (110, 60, 35)],
        "rivet": (90, 45, 25),
    },
    "iron": {
        "wood": None,
        "metal": [(210, 210, 215), (170, 170, 175), (120, 120, 125), (75, 75, 80)],
        "rivet": (55, 55, 60),
    },
    "gold": {
        "wood": None,
        "metal": [(255, 230, 120), (240, 195, 55), (195, 145, 30), (140, 100, 20)],
        "rivet": (110, 75, 15),
    },
    "amethyst": {
        "wood": None,
        "metal": [(220, 180, 250), (175, 120, 220), (130, 75, 180), (85, 40, 135)],
        "rivet": (55, 25, 90),
    },
    "obsidian": {
        "wood": None,
        "metal": [(100, 80, 130), (70, 50, 95), (45, 30, 65), (28, 16, 42)],
        "rivet": (18, 10, 28),
    },
    "diamond": {
        "wood": None,
        "metal": [(185, 255, 250), (110, 235, 230), (55, 185, 195), (30, 130, 145)],
        "rivet": (20, 90, 105),
    },
    "netherite": {
        "wood": None,
        "metal": [(120, 105, 100), (85, 70, 68), (55, 45, 44), (32, 26, 25)],
        "rivet": (18, 14, 14),
    },
}

ITEM_NAME = {
    "wood": "small_shield",
    "copper": "copper",
    "iron": "iron",
    "gold": "golden",
    "amethyst": "amethyst",
    "obsidian": "obsidian",
    "diamond": "diamond",
    "netherite": "netherite",
}


def ensure_vanilla() -> Image.Image:
    CACHE.parent.mkdir(parents=True, exist_ok=True)
    if not CACHE.exists():
        urllib.request.urlretrieve(VANILLA_URL, CACHE)
    return Image.open(CACHE).convert("RGBA")


def is_metal(r: int, g: int, b: int) -> bool:
    return abs(r - g) < 25 and abs(g - b) < 25 and r + g + b > 220


def is_wood(r: int, g: int, b: int) -> bool:
    return r > g >= b and r > 40 and g > 15


def is_rivet(r: int, g: int, b: int) -> bool:
    # dark grey studs on vanilla
    return abs(r - g) < 20 and abs(g - b) < 20 and 40 < r + g + b < 220 and r < 120


def luminance(r: int, g: int, b: int) -> float:
    return 0.299 * r + 0.587 * g + 0.114 * b


def pick(shades: list[tuple[int, int, int]], lum: float) -> tuple[int, int, int]:
    # map lum 0-255 onto shade list
    t = max(0.0, min(1.0, (lum - 30) / 160.0))
    idx = int(round(t * (len(shades) - 1)))
    return shades[len(shades) - 1 - idx]  # darker lum -> darker shade index


OAK_WOODS = [
    (79, 57, 25),
    (90, 69, 35),
    (102, 77, 39),
    (117, 90, 48),
    (133, 105, 62),
    (148, 118, 70),
]


def is_greyish(r: int, g: int, b: int) -> bool:
    """Metal rim / handle greys that are not already oak browns."""
    return abs(r - g) < 28 and abs(g - b) < 28 and not is_wood(r, g, b)


def to_all_wood(src: Image.Image) -> Image.Image:
    """Classic heater shield with iron rim/boss/handle remapped to oak only."""
    out = src.copy()
    px = out.load()
    w, h = out.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            if is_metal(r, g, b) or is_rivet(r, g, b) or is_greyish(r, g, b):
                c = pick(OAK_WOODS, luminance(r, g, b))
                if (x + y * 3) % 5 == 0:
                    c = tuple(max(0, min(255, c[i] - 8)) for i in range(3))
                px[x, y] = (*c, a)
    return out


def recolor(src: Image.Image, mat: dict | None) -> Image.Image:
    if mat is None:
        return to_all_wood(src)
    out = src.copy()
    px = out.load()
    w, h = out.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            lum = luminance(r, g, b)
            if is_rivet(r, g, b):
                px[x, y] = (*mat["rivet"], a)
            elif is_metal(r, g, b):
                px[x, y] = (*pick(mat["metal"], lum), a)
            elif is_wood(r, g, b) and mat.get("wood"):
                px[x, y] = (*pick(mat["wood"], lum), a)
            # else keep vanilla oak wood
    return out


PLATE = 16  # round buckler plate size (w=h); depth stays 1


def paint_small_sheet(base: Image.Image, mat: dict | None) -> Image.Image:
    """Build a 64x64 sheet for 16x16x1 circular plate + handle at texOffs(36,0)."""
    all_wood = mat is None
    raw = base.load()
    src = recolor(base, mat)
    sheet = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    sp = sheet.load()
    bp = src.load()

    # Classify on vanilla colors, sample from recolored pixels (so copper metal still counts).
    woods, metals, rivets = [], [], []
    for y in range(64):
        for x in range(64):
            rr, rg, rb, ra = raw[x, y]
            if ra == 0:
                continue
            r, g, b, a = bp[x, y]
            if is_rivet(rr, rg, rb):
                rivets.append((r, g, b))
            elif is_metal(rr, rg, rb):
                metals.append((r, g, b))
            elif is_wood(rr, rg, rb):
                woods.append((r, g, b))

    def avg(cols, fallback):
        if not cols:
            return fallback
        n = len(cols)
        return tuple(sum(c[i] for c in cols) // n for i in range(3))

    wood_mid = avg(woods, (112, 86, 44))

    def shade(c, f):
        return tuple(max(0, min(255, int(c[i] * f))) for i in range(3))

    wood_dark = shade(wood_mid, 0.75)
    wood_light = shade(wood_mid, 1.2)
    if all_wood:
        # Wooden rim / boss / studs — no iron on the buckler.
        rim_mid = shade(wood_mid, 0.85)
        rim_dark = shade(wood_mid, 0.65)
        rim_light = shade(wood_mid, 1.1)
        stud = shade(wood_mid, 0.55)
    else:
        rim_mid = avg(metals, (180, 180, 185))
        rim_dark = shade(rim_mid, 0.7)
        rim_light = shade(rim_mid, 1.15)
        stud = avg(rivets, (70, 70, 75))

    # Copy handle (26,0) → (36,0); wood tier already remapped to oak in recolor().
    for y in range(16):
        for x in range(16):
            r, g, b, a = bp[26 + x, y]
            if a:
                sp[36 + x, y] = (r, g, b, a)

    # Inscribed circle in PLATE×PLATE; leave corners fully transparent.
    cx = cy = (PLATE - 1) / 2.0
    radius = PLATE / 2.0 - 0.35  # ~7.65 for 16 — fills the plate without square corners

    def in_disk(x: float, y: float) -> bool:
        return math.hypot(x - cx, y - cy) <= radius

    def paint_face(ox: int, oy: int, front: bool):
        for y in range(PLATE):
            for x in range(PLATE):
                d = math.hypot(x - cx, y - cy)
                if d > radius:
                    sp[ox + x, oy + y] = (0, 0, 0, 0)
                    continue
                # rim
                if d > radius - 1.35:
                    if d > radius - 0.55:
                        c = rim_light if x + y < PLATE - 1 else rim_dark
                    else:
                        c = rim_mid
                    sp[ox + x, oy + y] = (*c, 255)
                    continue
                # face fill
                if front:
                    if all_wood:
                        plank = (x // 3) % 2
                        c = wood_light if plank else wood_mid
                        if (x + y * 2) % 7 == 0:
                            c = wood_dark
                    else:
                        g = (x * 3 + y) % 4
                        c = wood_light if g == 0 else wood_dark if g == 1 else wood_mid
                    if abs(d - (radius - 3.2)) < 0.6 and (x + y) % 3 == 0:
                        c = stud
                else:
                    c = wood_dark if (x + y) % 2 == 0 else wood_mid
                sp[ox + x, oy + y] = (*c, 255)

        # center boss
        mid0, mid1 = PLATE // 2 - 2, PLATE // 2 + 2
        for y in range(mid0, mid1):
            for x in range(mid0, mid1):
                if sp[ox + x, oy + y][3] == 0:
                    continue
                c = rim_light if (x, y) in ((PLATE // 2 - 1, PLATE // 2 - 1),
                                           (PLATE // 2 - 1, PLATE // 2)) else rim_mid
                if front:
                    sp[ox + x, oy + y] = (*c, 255)

    # Cube net for d=1,w=16,h=16 @ texOffs(0,0):
    # Only paint edge-strip texels that sit on the circle — full strips make square corners.
    for i in range(PLATE):
        if in_disk(i, 0):
            sp[1 + i, 0] = (*rim_mid, 255)       # down
            sp[17 + i, 0] = (*rim_dark, 255)     # up
        if in_disk(0, i):
            sp[0, 1 + i] = (*rim_dark, 255)      # west
        if in_disk(PLATE - 1, i):
            sp[17, 1 + i] = (*rim_light, 255)    # east

    paint_face(1, 1, True)    # north/front
    paint_face(18, 1, False)  # south/back
    return sheet


def item_from_face(sheet: Image.Image, large: bool) -> Image.Image:
    """Front face for w×h×1 @ texOffs(0,0) starts at (1,1)."""
    icon = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    if large:
        face = sheet.crop((1, 1, 13, 23))  # 12×22
        face = face.resize((10, 14), Image.NEAREST)
        icon.paste(face, (3, 1), face)
    else:
        # 16×16 circular face maps 1:1 onto the item icon
        face = sheet.crop((1, 1, 1 + PLATE, 1 + PLATE))
        icon.paste(face, (0, 0), face)
    return icon


def paint_small_item_icon(size: int = 20) -> Image.Image:
    """Circular all-wood buckler face (default 20×20 for Blockbench)."""
    icon = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    ip = icon.load()
    cx = cy = (size - 1) / 2.0
    radius = size / 2.0 - 0.35
    wood_dark = (86, 64, 30)
    wood_mid = (112, 86, 44)
    wood_light = (138, 108, 58)
    wood_rim_d = (72, 52, 22)
    wood_rim_l = (124, 96, 50)
    boss_d = (96, 72, 34)
    boss_l = (150, 120, 68)
    grain = (78, 56, 24)
    plank_w = max(3, size // 5)

    for y in range(size):
        for x in range(size):
            d = math.hypot(x - cx, y - cy)
            if d > radius:
                continue
            if d > radius - 1.7:
                if d > radius - 0.65:
                    c = wood_rim_l if x + y < size - 1 else wood_rim_d
                else:
                    c = wood_rim_d if (x + y) % 2 == 0 else tuple(
                        min(255, wood_rim_d[i] + 10) for i in range(3))
            else:
                plank = (x // plank_w) % 2
                c = wood_light if plank else wood_mid
                if (x + y * 2) % 9 == 0:
                    c = wood_dark
                if (x * 3 + y) % 11 == 0:
                    c = grain
                if x + y < size - 6 and (x * y) % 6 == 0:
                    c = tuple(min(255, c[i] + 14) for i in range(3))
            bd = math.hypot(x - cx, y - cy)
            if bd <= size * 0.14:
                if bd < size * 0.055:
                    c = boss_l
                elif bd < size * 0.1:
                    c = tuple((boss_l[i] + boss_d[i]) // 2 for i in range(3))
                else:
                    c = boss_d
            ring = radius - size * 0.18
            if abs(d - ring) < 0.7:
                ang = math.atan2(y - cy, x - cx)
                for k in range(8):
                    target = -math.pi + k * (math.pi / 4)
                    if abs((ang - target + math.pi) % (2 * math.pi) - math.pi) < 0.22:
                        c = grain
                        break
            ip[x, y] = (*c, 255)
    return icon


def main():
    OUT_ENTITY.mkdir(parents=True, exist_ok=True)
    OUT_ITEM.mkdir(parents=True, exist_ok=True)
    vanilla = ensure_vanilla()

    # Override vanilla classic shield so the stock heater is oak-only (no iron rim).
    vanilla_out = ROOT / "src/main/resources/assets/minecraft/textures/entity"
    vanilla_out.mkdir(parents=True, exist_ok=True)
    all_wood = to_all_wood(vanilla)
    all_wood.save(vanilla_out / "shield_base_nopattern.png")
    all_wood.save(vanilla_out / "shield_base.png")

    for tier, mat in MATERIALS.items():
        large = recolor(vanilla, mat)
        large.save(OUT_ENTITY / f"large_{tier}.png")

        small = paint_small_sheet(vanilla, mat)
        small.save(OUT_ENTITY / f"small_{tier}.png")

        # item icons
        if tier == "wood":
            paint_small_item_icon().save(OUT_ITEM / "small_shield.png")
        else:
            name = ITEM_NAME[tier]
            item_from_face(large, True).save(OUT_ITEM / f"{name}_shield.png")
            item_from_face(small, False).save(OUT_ITEM / f"{name}_small_shield.png")

        print("wrote", tier)

    print("done")


if __name__ == "__main__":
    main()
