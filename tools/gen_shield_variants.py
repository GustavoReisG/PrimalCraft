"""Smooth wood small-shield sheet + full-plate material recolors (small + large)."""
from __future__ import annotations

import json
import math
from pathlib import Path

from PIL import Image, ImageFilter

ROOT = Path(__file__).resolve().parents[1]
OUT_ITEM = ROOT / "src/main/resources/assets/primalcraft/textures/item"
OUT_ENTITY = ROOT / "src/main/resources/assets/primalcraft/textures/entity/shield"
OUT_MODELS = ROOT / "src/main/resources/assets/primalcraft/models/item"
VANILLA_OUT = ROOT / "src/main/resources/assets/minecraft/textures/entity"
CACHE = ROOT / "tmp_shield" / "vanilla_nopattern.png"

# Full-plate material ramps (light → dark). Entire colored area is remapped.
MATERIALS = {
    "copper": [
        (236, 168, 125),
        (210, 135, 90),
        (175, 100, 60),
        (140, 75, 42),
        (100, 52, 28),
    ],
    "iron": [
        (230, 230, 235),
        (190, 190, 196),
        (145, 145, 152),
        (100, 100, 108),
        (65, 65, 72),
    ],
    "gold": [
        (255, 235, 140),
        (245, 205, 70),
        (210, 160, 35),
        (165, 120, 25),
        (115, 80, 18),
    ],
    "amethyst": [
        (230, 195, 255),
        (190, 140, 230),
        (150, 95, 195),
        (105, 55, 150),
        (65, 30, 100),
    ],
    "obsidian": [
        (120, 95, 155),
        (85, 60, 120),
        (55, 35, 80),
        (35, 20, 50),
        (20, 12, 30),
    ],
    "diamond": [
        (200, 255, 252),
        (130, 240, 235),
        (70, 200, 210),
        (40, 150, 165),
        (25, 100, 115),
    ],
    "netherite": [
        (140, 125, 120),
        (100, 85, 82),
        (70, 58, 55),
        (45, 36, 34),
        (25, 20, 19),
    ],
}

# Softer oak wood ramp for smoothing the base small shield
WOOD_RAMP = [
    (150, 118, 72),
    (133, 105, 62),
    (117, 90, 48),
    (102, 77, 39),
    (90, 69, 35),
    (79, 57, 25),
]

ITEM_PREFIX = {
    "copper": "copper",
    "iron": "iron",
    "gold": "golden",
    "amethyst": "amethyst",
    "obsidian": "obsidian",
    "diamond": "diamond",
    "netherite": "netherite",
}


def is_locked(r: int, g: int, b: int, a: int) -> bool:
    """Do not touch fully transparent or pure black pixels."""
    if a == 0:
        return True
    if r == 0 and g == 0 and b == 0:
        return True
    return False


def luminance(r: int, g: int, b: int) -> float:
    return 0.299 * r + 0.587 * g + 0.114 * b


def pick_ramp(ramp: list[tuple[int, int, int]], lum: float) -> tuple[int, int, int]:
    t = max(0.0, min(1.0, (lum - 25) / 180.0))
    # light lum → index 0
    idx = int(round((1.0 - t) * (len(ramp) - 1)))
    return ramp[idx]


def smooth_wood(src: Image.Image) -> Image.Image:
    """Reduce noisy pixelation on colored pixels; keep black/transparent intact."""
    src = src.convert("RGBA")
    # Mild blur for averaging, then remap to wood ramp by luminance of blurred color.
    blurred = src.filter(ImageFilter.BoxBlur(1))
    out = src.copy()
    sp, bp, op = src.load(), blurred.load(), out.load()
    w, h = src.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = sp[x, y]
            if is_locked(r, g, b, a):
                continue
            br, bg, bb, _ = bp[x, y]
            # Mix original with blur so grain softens but silhouette stays crisp
            mr = int(r * 0.35 + br * 0.65)
            mg = int(g * 0.35 + bg * 0.65)
            mb = int(b * 0.35 + bb * 0.65)
            c = pick_ramp(WOOD_RAMP, luminance(mr, mg, mb))
            # Slight directional grain (subtle, not noisy)
            if (x + y * 2) % 11 == 0:
                c = tuple(max(0, min(255, c[i] - 8)) for i in range(3))
            elif (x * 2 + y) % 13 == 0:
                c = tuple(max(0, min(255, c[i] + 8)) for i in range(3))
            op[x, y] = (*c, a)
    return out


def recolor_full(src: Image.Image, ramp: list[tuple[int, int, int]]) -> Image.Image:
    """Paint every non-black/non-transparent pixel with material ramp by luminance."""
    out = src.copy()
    px = out.load()
    w, h = out.size
    lums = []
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if is_locked(r, g, b, a):
                continue
            lums.append(luminance(r, g, b))
    if not lums:
        return out
    lo, hi = min(lums), max(lums)
    span = max(1.0, hi - lo)

    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if is_locked(r, g, b, a):
                continue
            # Normalize within this sheet so soft wood still spans the full ramp.
            t = (luminance(r, g, b) - lo) / span
            idx = int(round((1.0 - t) * (len(ramp) - 1)))
            px[x, y] = (*ramp[idx], a)
    return out


def crop_small_icon(sheet: Image.Image) -> Image.Image:
    """Front face ~ (1,1)-(21,21) on the BB entity sheet."""
    return sheet.crop((1, 1, 21, 21))


def crop_large_icon(sheet: Image.Image) -> Image.Image:
    face = sheet.crop((1, 1, 13, 23)).resize((10, 14), Image.NEAREST)
    icon = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    icon.paste(face, (3, 1), face)
    return icon


def write_small_models(prefix: str, entity_tex: str, particle_tex: str):
    idle_src = json.loads((OUT_MODELS / "small_shield.json").read_text(encoding="utf-8"))
    block_src = json.loads((OUT_MODELS / "small_shield_blocking.json").read_text(encoding="utf-8"))

    idle = json.loads(json.dumps(idle_src))
    idle["textures"] = {
        "0": entity_tex,
        "particle": particle_tex,
    }
    idle["overrides"] = [{
        "predicate": {"primalcraft:blocking": 1},
        "model": f"primalcraft:item/{prefix}_small_shield_blocking",
    }]

    blocking = json.loads(json.dumps(block_src))
    blocking["textures"] = {
        "0": entity_tex,
        "particle": particle_tex,
    }
    # blocking has no overrides
    if "overrides" in blocking:
        del blocking["overrides"]

    (OUT_MODELS / f"{prefix}_small_shield.json").write_text(
        json.dumps(idle, indent=2), encoding="utf-8")
    (OUT_MODELS / f"{prefix}_small_shield_blocking.json").write_text(
        json.dumps(blocking, indent=2), encoding="utf-8")


def main():
    OUT_ITEM.mkdir(parents=True, exist_ok=True)
    OUT_ENTITY.mkdir(parents=True, exist_ok=True)

    wood_path = OUT_ITEM / "small_shield_entity.png"
    wood = Image.open(wood_path).convert("RGBA")
    wood_smooth = smooth_wood(wood)
    wood_smooth.save(wood_path)
    wood_smooth.save(OUT_ENTITY / "small_wood.png")
    crop_small_icon(wood_smooth).save(OUT_ITEM / "small_shield.png")
    print("smoothed small wood")

    # Large wood base (classic heater) — prefer existing large_wood / minecraft override
    large_wood_path = OUT_ENTITY / "large_wood.png"
    if large_wood_path.exists():
        large_wood = Image.open(large_wood_path).convert("RGBA")
    else:
        large_wood = Image.open(CACHE).convert("RGBA")
    # Keep large wood as-is structurally; ensure saved
    large_wood.save(large_wood_path)
    VANILLA_OUT.mkdir(parents=True, exist_ok=True)
    large_wood.save(VANILLA_OUT / "shield_base_nopattern.png")
    large_wood.save(VANILLA_OUT / "shield_base.png")

    for mat, ramp in MATERIALS.items():
        prefix = ITEM_PREFIX[mat]

        # Small: full-plate recolor of smoothed wood sheet
        small = recolor_full(wood_smooth, ramp)
        small.save(OUT_ITEM / f"{prefix}_small_shield_entity.png")
        # gold entity file uses "gold" in entity folder historically
        ent_key = "gold" if mat == "gold" else mat
        small.save(OUT_ENTITY / f"small_{ent_key}.png")
        crop_small_icon(small).save(OUT_ITEM / f"{prefix}_small_shield.png")

        write_small_models(
            prefix,
            f"primalcraft:item/{prefix}_small_shield_entity",
            f"primalcraft:item/{prefix}_small_shield",
        )
        print("small", mat)

        # Large classic: full-plate recolor
        large = recolor_full(large_wood, ramp)
        large.save(OUT_ENTITY / f"large_{ent_key}.png")
        crop_large_icon(large).save(OUT_ITEM / f"{prefix}_shield.png")
        print("large", mat)

    print("done")


if __name__ == "__main__":
    main()
