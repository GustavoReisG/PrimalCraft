"""Generate bow_limb molds/parts + material bow/crossbow/trident textures."""
from __future__ import annotations

import json
import zipfile
from io import BytesIO
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ITEM = ROOT / "src/main/resources/assets/primalcraft/textures/item"
ENTITY = ROOT / "src/main/resources/assets/primalcraft/textures/entity"
MODELS = ROOT / "src/main/resources/assets/primalcraft/models/item"
PATTERNS = ROOT / "src/main/resources/data/primalcraft/knapping_patterns"
JAR = Path(r"C:\Users\Gusta\.gradle\caches\forge_gradle\minecraft_repo\versions\1.20.1\client-extra.jar")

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

FLINT_RAMP = [
    (92, 89, 94),
    (75, 73, 81),
    (47, 45, 51),
    (34, 32, 37),
    (22, 19, 23),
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

BOW_FRAMES = ["bow", "bow_pulling_0", "bow_pulling_1", "bow_pulling_2"]
CROSSBOW_FRAMES = [
    "crossbow_standby",
    "crossbow_pulling_0",
    "crossbow_pulling_1",
    "crossbow_pulling_2",
    "crossbow_arrow",
    "crossbow_firework",
]


def luminance(r: int, g: int, b: int) -> float:
    return (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0


def pick_ramp(ramp: list[tuple[int, int, int]], lum: float) -> tuple[int, int, int]:
    if len(ramp) == 1:
        return ramp[0]
    t = max(0.0, min(1.0, lum))
    # light → early index
    idx = (1.0 - t) * (len(ramp) - 1)
    i0 = int(idx)
    i1 = min(i0 + 1, len(ramp) - 1)
    f = idx - i0
    c0, c1 = ramp[i0], ramp[i1]
    return (
        int(c0[0] * (1 - f) + c1[0] * f),
        int(c0[1] * (1 - f) + c1[1] * f),
        int(c0[2] * (1 - f) + c1[2] * f),
    )


def is_wood_brown(r: int, g: int, b: int, a: int) -> bool:
    """True for warm brown wood; false for grey string/metal fittings."""
    if a < 16:
        return False
    chroma = max(r, g, b) - min(r, g, b)
    if chroma < 18:
        return False
    return r >= g - 8 and g >= b - 8 and r >= b + 8


def load_vanilla(path: str) -> Image.Image:
    with zipfile.ZipFile(JAR) as z:
        return Image.open(BytesIO(z.read(path))).convert("RGBA")


def extract_wood(src: Image.Image) -> Image.Image:
    out = Image.new("RGBA", src.size, (0, 0, 0, 0))
    sp, op = src.load(), out.load()
    w, h = src.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = sp[x, y]
            if is_wood_brown(r, g, b, a):
                op[x, y] = (r, g, b, 255)
    return out


def extract_alpha(src: Image.Image) -> Image.Image:
    out = Image.new("RGBA", src.size, (0, 0, 0, 0))
    sp, op = src.load(), out.load()
    w, h = src.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = sp[x, y]
            if a > 0:
                op[x, y] = (r, g, b, 255)
    return out


def recolor_opaque(src: Image.Image, ramp: list[tuple[int, int, int]]) -> Image.Image:
    out = src.copy()
    px = out.load()
    w, h = out.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a < 16:
                continue
            c = pick_ramp(ramp, luminance(r, g, b))
            px[x, y] = (*c, 255)
    return out


def recolor_wood_keep_rest(src: Image.Image, ramp: list[tuple[int, int, int]]) -> Image.Image:
    out = src.copy()
    px = out.load()
    w, h = out.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if not is_wood_brown(r, g, b, a):
                continue
            c = pick_ramp(ramp, luminance(r, g, b))
            px[x, y] = (*c, a)
    return out


def save_mask(src: Image.Image, path: Path) -> None:
    mask = Image.new("RGBA", src.size, (0, 0, 0, 255))
    sp, mp = src.load(), mask.load()
    w, h = src.size
    for y in range(h):
        for x in range(w):
            if sp[x, y][3] >= 16:
                mp[x, y] = (255, 255, 255, 255)
    path.parent.mkdir(parents=True, exist_ok=True)
    mask.save(path)
    print("wrote", path.relative_to(ROOT))


def mold_tex_from_blank(src: Image.Image, blank: Image.Image) -> Image.Image:
    """Clay/fired blank with bow-limb pixels punched transparent (same as other molds)."""
    out = blank.copy()
    sp, px = src.load(), out.load()
    w, h = src.size
    for y in range(h):
        for x in range(w):
            if sp[x, y][3] >= 16:
                px[x, y] = (0, 0, 0, 0)
    return out


def write_model(path: Path, texture: str, parent: str = "minecraft:item/generated",
                overrides: list | None = None, display: dict | None = None) -> None:
    data: dict = {"parent": parent, "textures": {"layer0": texture}}
    if display:
        data["display"] = display
    if overrides:
        data["overrides"] = overrides
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


BOW_DISPLAY = {
    "thirdperson_righthand": {
        "rotation": [-80, 260, -40],
        "translation": [-1, -2, 2.5],
        "scale": [0.9, 0.9, 0.9],
    },
    "thirdperson_lefthand": {
        "rotation": [-80, -280, 40],
        "translation": [-1, -2, 2.5],
        "scale": [0.9, 0.9, 0.9],
    },
    "firstperson_righthand": {
        "rotation": [0, -90, 25],
        "translation": [1.13, 3.2, 1.13],
        "scale": [0.68, 0.68, 0.68],
    },
    "firstperson_lefthand": {
        "rotation": [0, 90, -25],
        "translation": [1.13, 3.2, 1.13],
        "scale": [0.68, 0.68, 0.68],
    },
}

CROSSBOW_DISPLAY = {
    "thirdperson_righthand": {
        "rotation": [-90, 0, -60],
        "translation": [2, 0.1, -3],
        "scale": [0.9, 0.9, 0.9],
    },
    "thirdperson_lefthand": {
        "rotation": [-90, 0, 30],
        "translation": [2, 0.1, -3],
        "scale": [0.9, 0.9, 0.9],
    },
    "firstperson_righthand": {
        "rotation": [-90, 0, -55],
        "translation": [1.13, 3.2, 1.13],
        "scale": [0.68, 0.68, 0.68],
    },
    "firstperson_lefthand": {
        "rotation": [-90, 0, 35],
        "translation": [1.13, 3.2, 1.13],
        "scale": [0.68, 0.68, 0.68],
    },
}


def main() -> None:
    ITEM.mkdir(parents=True, exist_ok=True)
    ENTITY.mkdir(parents=True, exist_ok=True)
    MODELS.mkdir(parents=True, exist_ok=True)
    PATTERNS.mkdir(parents=True, exist_ok=True)

    bow = load_vanilla("assets/minecraft/textures/item/bow.png")
    wood_limb = extract_wood(bow)
    wood_limb.save(ITEM / "_bow_limb_wood.png")

    # Knapping mask + flint limb
    save_mask(wood_limb, PATTERNS / "flint_bow_limb.png")
    flint_limb = recolor_opaque(wood_limb, FLINT_RAMP)
    flint_limb.save(ITEM / "flint_bow_limb.png")
    write_model(MODELS / "flint_bow_limb.json", "primalcraft:item/flint_bow_limb")
    print("wrote flint_bow_limb")

    # Clay molds: blank clay / fired clay with limb cavity transparent
    clay_blank = Image.open(ITEM / "clay_mold.png").convert("RGBA")
    fired_blank = Image.open(ITEM / "fired_clay_mold.png").convert("RGBA")
    mold_tex_from_blank(wood_limb, clay_blank).save(ITEM / "clay_mold_bow_limb.png")
    mold_tex_from_blank(wood_limb, fired_blank).save(ITEM / "fired_clay_mold_bow_limb.png")
    write_model(MODELS / "clay_mold_bow_limb.json", "primalcraft:item/clay_mold_bow_limb")
    write_model(MODELS / "fired_clay_mold_bow_limb.json", "primalcraft:item/fired_clay_mold_bow_limb")
    print("wrote clay molds")

    # Material limbs
    for key, ramp in MATERIALS.items():
        prefix = ITEM_PREFIX[key]
        limb = recolor_opaque(wood_limb, ramp)
        name = f"{prefix}_bow_limb"
        limb.save(ITEM / f"{name}.png")
        write_model(MODELS / f"{name}.json", f"primalcraft:item/{name}")
        print("wrote", name)

    # Material bows (all pull frames)
    bow_srcs = {frame: load_vanilla(f"assets/minecraft/textures/item/{frame}.png") for frame in BOW_FRAMES}
    for key, ramp in MATERIALS.items():
        prefix = ITEM_PREFIX[key]
        for frame in BOW_FRAMES:
            tex_name = frame if frame != "bow" else "bow"
            out_name = f"{prefix}_{tex_name}"
            recolor_wood_keep_rest(bow_srcs[frame], ramp).save(ITEM / f"{out_name}.png")
            write_model(MODELS / f"{out_name}.json", f"primalcraft:item/{out_name}", display=BOW_DISPLAY)
        # main bow overrides
        write_model(
            MODELS / f"{prefix}_bow.json",
            f"primalcraft:item/{prefix}_bow",
            display=BOW_DISPLAY,
            overrides=[
                {"predicate": {"pulling": 1}, "model": f"primalcraft:item/{prefix}_bow_pulling_0"},
                {"predicate": {"pulling": 1, "pull": 0.65}, "model": f"primalcraft:item/{prefix}_bow_pulling_1"},
                {"predicate": {"pulling": 1, "pull": 0.9}, "model": f"primalcraft:item/{prefix}_bow_pulling_2"},
            ],
        )
        print("wrote", prefix, "bow set")

    # Material crossbows
    xb_srcs = {
        frame: load_vanilla(f"assets/minecraft/textures/item/{frame}.png") for frame in CROSSBOW_FRAMES
    }
    for key, ramp in MATERIALS.items():
        prefix = ITEM_PREFIX[key]
        for frame in CROSSBOW_FRAMES:
            out_name = f"{prefix}_{frame}"
            recolor_wood_keep_rest(xb_srcs[frame], ramp).save(ITEM / f"{out_name}.png")
            write_model(MODELS / f"{out_name}.json", f"primalcraft:item/{out_name}", display=CROSSBOW_DISPLAY)
        write_model(
            MODELS / f"{prefix}_crossbow.json",
            f"primalcraft:item/{prefix}_crossbow_standby",
            display=CROSSBOW_DISPLAY,
            overrides=[
                {"predicate": {"pulling": 1}, "model": f"primalcraft:item/{prefix}_crossbow_pulling_0"},
                {"predicate": {"pulling": 1, "pull": 0.58}, "model": f"primalcraft:item/{prefix}_crossbow_pulling_1"},
                {"predicate": {"pulling": 1, "pull": 1.0}, "model": f"primalcraft:item/{prefix}_crossbow_pulling_2"},
                {"predicate": {"charged": 1}, "model": f"primalcraft:item/{prefix}_crossbow_arrow"},
                {"predicate": {"charged": 1, "firework": 1}, "model": f"primalcraft:item/{prefix}_crossbow_firework"},
            ],
        )
        print("wrote", prefix, "crossbow set")

    # Tridents: item + entity from alpha>0
    trident_item = extract_alpha(load_vanilla("assets/minecraft/textures/item/trident.png"))
    trident_entity = extract_alpha(load_vanilla("assets/minecraft/textures/entity/trident.png"))
    for key, ramp in MATERIALS.items():
        prefix = ITEM_PREFIX[key]
        item_tex = recolor_opaque(trident_item, ramp)
        ent_tex = recolor_opaque(trident_entity, ramp)
        item_tex.save(ITEM / f"{prefix}_trident.png")
        ent_tex.save(ENTITY / f"{prefix}_trident.png")
        write_model(MODELS / f"{prefix}_trident.json", f"primalcraft:item/{prefix}_trident")
        print("wrote", prefix, "trident")

    # cleanup helper
    helper = ITEM / "_bow_limb_wood.png"
    if helper.exists():
        helper.unlink()

    print("done")


if __name__ == "__main__":
    main()
