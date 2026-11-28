#!/usr/bin/env python3
"""Generate PrimalCraft clay jar block models (same UV rules as clay_jar)."""
from __future__ import annotations

import json
import sys
from pathlib import Path

DISPLAY = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.625, 0.625, 0.625]},
    "ground": {"translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
    "fixed": {"scale": [0.5, 0.5, 0.5]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 2, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 2, 0], "scale": [0.4, 0.4, 0.4]},
}


def hole_for(outer: int, layer_index: int) -> int:
    if outer <= 0:
        return 0
    return 0 if layer_index == 0 else max(0, outer - 2)


def face(uv: list[float], texture: str = "#clay") -> dict:
    return {"uv": uv, "texture": texture}


def solid(y: int, inset: float, size: float) -> dict:
    a, b = inset, inset + size
    top = 16 - y
    bot = 15 - y
    return {
        "from": [a, y, a],
        "to": [b, y + 1, b],
        "faces": {
            "up": face([a, a, b, b]),
            "down": face([a, b, b, a]),
            "north": face([b, top, a, bot]),
            "south": face([a, top, b, bot]),
            "west": face([a, top, b, bot]),
            "east": face([a, top, b, bot]),
        },
    }


def ring(y: int, inset: float, size: float, hole_inset: float, hole: float) -> list[dict]:
    outer_hi = inset + size
    hole_hi = hole_inset + hole
    top = 16 - y
    bot = 15 - y
    els: list[dict] = []

    # north (thin z strip)
    els.append({
        "from": [inset, y, inset],
        "to": [outer_hi, y + 1, hole_inset],
        "faces": {
            "up": face([inset, inset, outer_hi, hole_inset]),
            "down": face([inset, hole_inset, outer_hi, inset]),
            "north": face([outer_hi, top, inset, bot]),
            "south": face([inset, top, outer_hi, bot]),
            "west": face([inset, top, hole_inset, bot]),
            "east": face([16 - hole_inset, top, 16 - inset, bot]),
        },
    })
    # south
    els.append({
        "from": [inset, y, hole_hi],
        "to": [outer_hi, y + 1, outer_hi],
        "faces": {
            "up": face([inset, hole_hi, outer_hi, outer_hi]),
            "down": face([inset, outer_hi, outer_hi, hole_hi]),
            "north": face([outer_hi, top, inset, bot]),
            "south": face([inset, top, outer_hi, bot]),
            "west": face([hole_hi, top, outer_hi, bot]),
            "east": face([inset, top, hole_inset, bot]),
        },
    })
    # west
    els.append({
        "from": [inset, y, hole_inset],
        "to": [hole_inset, y + 1, hole_hi],
        "faces": {
            "up": face([inset, hole_inset, hole_inset, hole_hi]),
            "down": face([inset, hole_hi, hole_inset, hole_inset]),
            "west": face([hole_inset, top, hole_hi, bot]),
            "east": face([hole_inset, top, hole_hi, bot]),
        },
    })
    # east
    els.append({
        "from": [hole_hi, y, hole_inset],
        "to": [outer_hi, y + 1, hole_hi],
        "faces": {
            "up": face([hole_hi, hole_inset, outer_hi, hole_hi]),
            "down": face([hole_hi, hole_hi, outer_hi, hole_inset]),
            "west": face([hole_inset, top, hole_hi, bot]),
            "east": face([hole_inset, top, hole_hi, bot]),
        },
    })
    return els


def build_elements(outers_bottom_to_top: list[int]) -> list[dict]:
    elements: list[dict] = []
    for layer, outer in enumerate(outers_bottom_to_top):
        hole = hole_for(outer, layer)
        if outer <= 0 or hole >= outer:
            continue
        inset = (16 - outer) / 2
        if hole <= 0:
            elements.append(solid(layer, inset, float(outer)))
        else:
            hole_inset = (16 - hole) / 2
            elements.extend(ring(layer, inset, float(outer), hole_inset, float(hole)))
    return elements


def write_model(path: Path, credit: str, texture: str, outers_top_to_bottom: list[int]) -> None:
    outers_bt = list(reversed(outers_top_to_bottom))
    model = {
        "credit": credit,
        "textures": {"clay": texture, "particle": texture},
        "elements": build_elements(outers_bt),
        "display": DISPLAY,
    }
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {path} ({len(model['elements'])} elements)")


# Patterns (outer diameters top→bottom = LVL16…LVL1)
LARGE = [6, 8, 10, 12, 14, 14, 14, 14, 14, 14, 14, 14, 14, 14, 12, 10]
MEDIUM = [0, 0, 6, 8, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 8]
SMALL = [0, 0, 0, 0, 0, 0, 6, 8, 10, 10, 10, 10, 10, 10, 10, 8]
TINY = [0, 0, 0, 0, 0, 0, 0, 0, 6, 8, 8, 8, 8, 8, 8, 6]


def main() -> None:
    root = Path(__file__).resolve().parents[1] / "src/main/resources/assets/primalcraft/models/block"
    write_all = "--all" in sys.argv
    if write_all:
        write_model(root / "clay_large_jar.json", "PrimalCraft clay large jar", "minecraft:block/clay", LARGE)
        write_model(root / "fired_clay_large_jar.json", "PrimalCraft fired clay large jar", "minecraft:block/terracotta", LARGE)
    if write_all or "--medium" in sys.argv:
        write_model(root / "clay_medium_jar.json", "PrimalCraft clay medium jar", "minecraft:block/clay", MEDIUM)
        write_model(root / "fired_clay_medium_jar.json", "PrimalCraft fired clay medium jar", "minecraft:block/terracotta", MEDIUM)
    write_model(root / "clay_small_jar.json", "PrimalCraft clay small jar", "minecraft:block/clay", SMALL)
    write_model(root / "fired_clay_small_jar.json", "PrimalCraft fired clay small jar", "minecraft:block/terracotta", SMALL)
    write_model(root / "clay_tiny_jar.json", "PrimalCraft clay tiny jar", "minecraft:block/clay", TINY)
    write_model(root / "fired_clay_tiny_jar.json", "PrimalCraft fired clay tiny jar", "minecraft:block/terracotta", TINY)


if __name__ == "__main__":
    main()
