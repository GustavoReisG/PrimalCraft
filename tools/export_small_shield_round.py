"""Export round small-shield Blockbench model + Escudos atlases into the mod."""
from __future__ import annotations

import json
from copy import deepcopy
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT_MODELS = ROOT / "src/main/resources/assets/primalcraft/models/item"
OUT_TEX = ROOT / "src/main/resources/assets/primalcraft/textures/item"
ESCUDOS = Path(r"C:\Users\Gusta\Downloads\Escudos Redondos")
SRC = ESCUDOS / "Shield_Defensável.json"

# Hand / mob blocking poses from the previous small_shield_blocking model
BLOCKING_DISPLAY = {
    "thirdperson_righthand": {"rotation": [57, -36, 8], "translation": [1, 4.75, 6.5]},
    "thirdperson_lefthand": {"rotation": [57, -36, 8], "translation": [1, 4.75, 6.5]},
    "firstperson_righthand": {"rotation": [0, 0, 10], "translation": [-3, 3.75, 0]},
    "firstperson_lefthand": {"rotation": [0, 0, 10], "translation": [-3, 3.75, 0]},
}

VARIANTS = [
    ("madeira.PNG", "small_shield"),
    ("Cobre.PNG", "copper_small_shield"),
    ("Ferro.PNG", "iron_small_shield"),
    ("Ouro.PNG", "golden_small_shield"),
    ("Ametista.PNG", "amethyst_small_shield"),
    ("Obsidian.PNG", "obsidian_small_shield"),
    ("Diamante.PNG", "diamond_small_shield"),
    ("Netherite.PNG", "netherite_small_shield"),
]


def convert_element(el: dict) -> dict:
    rot = el.get("rotation")
    if isinstance(rot, dict) and "x" in rot and "angle" not in rot:
        raise ValueError(
            f"Free rotation still present on {el.get('name')}: {rot}. "
            "Bake it in Blockbench first (Transform > Rotate)."
        )

    faces = {}
    for side, face in el.get("faces", {}).items():
        entry = {"uv": list(face["uv"]), "texture": "#0"}
        if "rotation" in face:
            entry["rotation"] = face["rotation"]
        faces[side] = entry

    out = {
        "name": el.get("name", "element"),
        "from": el["from"],
        "to": el["to"],
        "faces": faces,
    }
    if rot:
        out["rotation"] = {
            "angle": rot.get("angle", 0),
            "axis": rot.get("axis", "y"),
            "origin": rot.get("origin", [8, 0, 8]),
        }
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


def crop_icon(atlas: Image.Image) -> Image.Image:
    return atlas.crop((0, 0, 20, 20)).resize((16, 16), Image.NEAREST)


def main() -> None:
    bb = json.loads(SRC.read_text(encoding="utf-8"))
    elements = [convert_element(el) for el in bb["elements"]]

    idle_display = strip_display(bb.get("display", {}))
    blocking_display = {**idle_display, **BLOCKING_DISPLAY}

    OUT_MODELS.mkdir(parents=True, exist_ok=True)
    OUT_TEX.mkdir(parents=True, exist_ok=True)

    print("elements", len(elements))
    print("plate0", elements[0]["from"], "->", elements[0]["to"])

    for src_name, model_name in VARIANTS:
        atlas = Image.open(ESCUDOS / src_name).convert("RGBA")
        atlas.save(OUT_TEX / f"{model_name}_entity.png")
        crop_icon(atlas).save(OUT_TEX / f"{model_name}.png")

        entity_path = f"primalcraft:item/{model_name}_entity"
        particle_path = f"primalcraft:item/{model_name}"

        idle = {
            "credit": "Made with Blockbench",
            "textures": {"0": entity_path, "particle": particle_path},
            "elements": deepcopy(elements),
            "display": deepcopy(idle_display),
            "overrides": [{
                "predicate": {"primalcraft:blocking": 1},
                "model": f"primalcraft:item/{model_name}_blocking",
            }],
        }
        blocking = {
            "credit": "Made with Blockbench",
            "textures": {"0": entity_path, "particle": particle_path},
            "elements": deepcopy(elements),
            "display": deepcopy(blocking_display),
        }

        (OUT_MODELS / f"{model_name}.json").write_text(
            json.dumps(idle, indent=2) + "\n", encoding="utf-8"
        )
        (OUT_MODELS / f"{model_name}_blocking.json").write_text(
            json.dumps(blocking, indent=2) + "\n", encoding="utf-8"
        )
        print("wrote", model_name)

    print("done")


if __name__ == "__main__":
    main()
