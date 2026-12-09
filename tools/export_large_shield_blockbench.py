"""Build large-shield 48x48 atlases: Escudos 22x34 face + material-colored handle."""
from __future__ import annotations

import json
from copy import deepcopy
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
BB_DIR = Path(r"C:\Users\Gusta\Downloads\small_shield_blockbench")
ESCUDOS = Path(r"C:\Users\Gusta\Downloads\Escudos")
BB_MODEL = BB_DIR / "shield - indefensavel.json"
WOOD_ATLAS = ESCUDOS / "madeira2.png"

OUT_ITEM = ROOT / "src/main/resources/assets/primalcraft/textures/item"
OUT_MODELS = ROOT / "src/main/resources/assets/primalcraft/models/item"
OUT_MC_MODELS = ROOT / "src/main/resources/assets/minecraft/models/item"

# Escudos face (22x34) → item prefix. Cobre.png = Ferro retoned.
FACE_FILES = {
    "copper": "Cobre.png",
    "iron": "Ferro.png",
    "gold": "Ouro.png",
    "amethyst": "Ametista.png",
    "obsidian": "Obsidian.png",
    "diamond": "Diamante.png",
    "netherite": "Netherite.png",
}

ITEM_PREFIX = {
    "copper": "copper",
    "iron": "iron",
    "gold": "golden",
    "amethyst": "amethyst",
    "obsidian": "obsidian",
    "diamond": "diamond",
    "netherite": "netherite",
}

BLOCKING_DISPLAY = {
    "thirdperson_righthand": {
        "rotation": [57, -36, 8],
        "translation": [1, 3.75, 6.5],
    },
    "thirdperson_lefthand": {
        "rotation": [57, -36, 8],
        "translation": [1, 3.75, 6.5],
    },
    "firstperson_righthand": {
        "rotation": [0, 0, 10],
        "translation": [1.75, -0.75, 0],
    },
    "firstperson_lefthand": {
        "rotation": [0, 0, 10],
        "translation": [1.75, -0.75, 0],
    },
}


def is_locked(r: int, g: int, b: int, a: int) -> bool:
    return a == 0 or (r == 0 and g == 0 and b == 0)


def luminance(r: int, g: int, b: int) -> float:
    return 0.299 * r + 0.587 * g + 0.114 * b


def palette_from_face(face: Image.Image) -> list[tuple[int, int, int]]:
    """Unique non-locked colors from the face, light → dark by luminance."""
    px = face.load()
    w, h = face.size
    seen: dict[tuple[int, int, int], None] = {}
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if is_locked(r, g, b, a):
                continue
            seen[(r, g, b)] = None
    colors = list(seen.keys())
    colors.sort(key=lambda c: luminance(*c), reverse=True)
    return colors


def pick_from_palette(palette: list[tuple[int, int, int]], lum: float, lo: float, hi: float) -> tuple[int, int, int]:
    if not palette:
        return (128, 128, 128)
    span = max(1.0, hi - lo)
    t = (lum - lo) / span
    t = max(0.0, min(1.0, t))
    # light lum → early palette index
    idx = int(round((1.0 - t) * (len(palette) - 1)))
    return palette[idx]


def recolor_handle(
    handle_src: Image.Image,
    palette: list[tuple[int, int, int]],
) -> Image.Image:
    """Recolor wood handle pixels to the face material palette by luminance."""
    out = handle_src.copy()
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
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if is_locked(r, g, b, a):
                continue
            c = pick_from_palette(palette, luminance(r, g, b), lo, hi)
            px[x, y] = (*c, a)
    return out


def build_atlas(face_22x34: Image.Image, wood_atlas: Image.Image) -> Image.Image:
    """48x48: paste Escudos face at (0,0), then material-colored handle from wood atlas."""
    atlas = Image.new("RGBA", (48, 48), (0, 0, 0, 0))
    face = face_22x34.convert("RGBA")
    if face.size != (22, 34):
        raise ValueError(f"expected 22x34 face, got {face.size}")
    atlas.paste(face, (0, 0), face)

    handle_region = wood_atlas.crop((22, 0, 48, 48))
    palette = palette_from_face(face)
    handle = recolor_handle(handle_region, palette)
    atlas.paste(handle, (22, 0), handle)
    return atlas


def crop_icon(sheet: Image.Image) -> Image.Image:
    face = sheet.crop((0, 0, 22, 34)).resize((10, 14), Image.NEAREST)
    icon = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    icon.paste(face, (3, 1), face)
    return icon


def uv_to_list(uv):
    return [round(v, 5) if isinstance(v, float) else v for v in uv]


def convert_elements(bb_elements: list) -> list:
    out = []
    for el in bb_elements:
        faces = {}
        for side, face in el.get("faces", {}).items():
            entry = {"uv": uv_to_list(face["uv"]), "texture": face["texture"]}
            if "rotation" in face:
                entry["rotation"] = face["rotation"]
            faces[side] = entry
        neo = {
            "name": el.get("name", "element"),
            "from": el["from"],
            "to": el["to"],
            "faces": faces,
        }
        if "rotation" in el:
            neo["rotation"] = el["rotation"]
        out.append(neo)
    return out


def strip_display(display: dict) -> dict:
    keep = (
        "thirdperson_righthand",
        "thirdperson_lefthand",
        "firstperson_righthand",
        "firstperson_lefthand",
        "ground",
        "gui",
        "fixed",
        "head",
    )
    return {k: display[k] for k in keep if k in display}


def build_base_model(bb: dict, entity_tex: str, particle_tex: str) -> dict:
    return {
        "credit": "Made with Blockbench",
        "textures": {"0": entity_tex, "particle": particle_tex},
        "elements": convert_elements(bb["elements"]),
        "display": strip_display(bb.get("display", {})),
    }


def write_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def write_variant(
    base_idle: dict,
    base_blocking: dict,
    model_name: str,
    entity_tex: str,
    particle_tex: str,
    blocking_predicate: dict,
    out_dir: Path,
) -> None:
    idle = deepcopy(base_idle)
    idle["textures"] = {"0": entity_tex, "particle": particle_tex}
    ns = "minecraft" if model_name == "shield" else "primalcraft"
    idle["overrides"] = [{
        "predicate": blocking_predicate,
        "model": f"{ns}:item/{model_name}_blocking",
    }]

    blocking = deepcopy(base_blocking)
    blocking["textures"] = {"0": entity_tex, "particle": particle_tex}
    blocking.pop("overrides", None)

    write_json(out_dir / f"{model_name}.json", idle)
    write_json(out_dir / f"{model_name}_blocking.json", blocking)


def save_variant(sheet: Image.Image, entity_name: str, icon_name: str) -> None:
    sheet.save(OUT_ITEM / f"{entity_name}.png")
    crop_icon(sheet).save(OUT_ITEM / f"{icon_name}.png")


def main() -> None:
    bb = json.loads(BB_MODEL.read_text(encoding="utf-8"))
    wood_atlas = Image.open(WOOD_ATLAS).convert("RGBA")
    OUT_ITEM.mkdir(parents=True, exist_ok=True)

    # Wood: use madeira2 as-is (face + wood handle already correct)
    wood_atlas.save(OUT_ITEM / "large_shield_entity.png")
    crop_icon(wood_atlas).save(OUT_ITEM / "large_shield.png")

    idle = build_base_model(
        bb,
        "primalcraft:item/large_shield_entity",
        "primalcraft:item/large_shield",
    )
    blocking = deepcopy(idle)
    blocking["display"] = {**idle["display"], **BLOCKING_DISPLAY}

    write_variant(
        idle,
        blocking,
        "shield",
        "primalcraft:item/large_shield_entity",
        "primalcraft:item/large_shield",
        {"blocking": 1},
        OUT_MC_MODELS,
    )
    print("wood/vanilla: madeira2 atlas")

    for mat, face_file in FACE_FILES.items():
        prefix = ITEM_PREFIX[mat]
        face = Image.open(ESCUDOS / face_file).convert("RGBA")
        atlas = build_atlas(face, wood_atlas)
        save_variant(atlas, f"{prefix}_large_shield_entity", f"{prefix}_shield")
        write_variant(
            idle,
            blocking,
            f"{prefix}_shield",
            f"primalcraft:item/{prefix}_large_shield_entity",
            f"primalcraft:item/{prefix}_shield",
            {"primalcraft:blocking": 1},
            OUT_MODELS,
        )
        print(mat, "from", face_file)

    print("done")


if __name__ == "__main__":
    main()
