#!/usr/bin/env python3
"""Generate smelter (3x3x3) and work-station JSON models.

Vanilla cubes rotate on one axis only; compound angles are faked by extra boxes.
"""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BLOCK = ROOT / "src/main/resources/assets/primalcraft/models/block"


def faces(tex: str, cull: str | None = None) -> dict:
    out = {}
    for side in ("north", "south", "east", "west", "up", "down"):
        face = {"texture": tex}
        if cull:
            face["cullface"] = cull
        out[side] = face
    return out


def cube(frm: list, to: list, tex: str, *, rot: dict | None = None, name: str | None = None) -> dict:
    el: dict = {"from": frm, "to": to, "faces": faces(tex)}
    if rot:
        el["rotation"] = rot
    if name:
        el["name"] = name
    return el


def write(name: str, model: dict) -> None:
    path = BLOCK / f"{name}.json"
    path.write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")
    print("wrote", path.relative_to(ROOT))


def smelter() -> dict:
    """Centered 3x2x3 kiln. Vanilla JSON only allows from/to in [-16, 32]."""
    els: list[dict] = []

    # Plinth
    els.append(cube([-16, 0, -16], [32, 5, 32], "#brick", name="plinth"))
    els.append(cube([-14, 5, -14], [30, 7, 30], "#brick_top", name="plinth_inset"))

    # Outer shell (hollow), mouth on -Z
    els.append(cube([-14, 7, -14], [-8, 26, 30], "#brick", name="wall_west"))
    els.append(cube([24, 7, -14], [30, 26, 30], "#brick", name="wall_east"))
    els.append(cube([-8, 7, 24], [24, 26, 30], "#brick", name="wall_south"))
    els.append(cube([-8, 7, -14], [8, 26, -8], "#brick", name="front_west"))
    els.append(cube([16, 7, -14], [24, 26, -8], "#brick", name="front_east"))
    els.append(cube([8, 20, -14], [16, 26, -8], "#brick", name="lintel"))

    # Corner pillars
    els.append(cube([-16, 5, -16], [-12, 26, -12], "#brick", name="pillar_nw"))
    els.append(cube([28, 5, -16], [32, 26, -12], "#brick", name="pillar_ne"))
    els.append(cube([-16, 5, 28], [-12, 26, 32], "#brick", name="pillar_sw"))
    els.append(cube([28, 5, 28], [32, 26, 32], "#brick", name="pillar_se"))

    # Mouth frame (iron)
    els.append(cube([7, 7, -16], [9, 21, -13], "#iron", name="mouth_left"))
    els.append(cube([15, 7, -16], [17, 21, -13], "#iron", name="mouth_right"))
    els.append(cube([7, 19, -16], [17, 22, -13], "#iron", name="mouth_top"))

    # Hearth + glow
    els.append(cube([8, 7, -8], [16, 9, 12], "#coal", name="hearth"))
    els.append(cube([9, 9, -6], [15, 13, 8], "#magma", name="embers"))
    els.append(cube([-8, 7, 18], [24, 22, 24], "#blackstone", name="inner_back"))

    # Bands (one axis only — Blockbench's limit)
    els.append(cube([-15, 14, -16], [31, 16, -14], "#iron", name="band_front"))
    els.append(cube([-15, 14, 30], [31, 16, 32], "#iron", name="band_back"))
    els.append(cube([-16, 14, -15], [-14, 16, 31], "#iron", name="band_west"))
    els.append(cube([30, 14, -15], [32, 16, 31], "#iron", name="band_east"))

    # Roof
    els.append(cube([-14, 26, -14], [30, 30, 30], "#brick_top", name="roof"))
    els.append(cube(
        [-16, 24, -16], [-10, 30, 32], "#brick",
        rot={"angle": 45, "axis": "z", "origin": [-14, 28, 8]},
        name="eave_west",
    ))
    els.append(cube(
        [26, 24, -16], [32, 30, 32], "#brick",
        rot={"angle": -45, "axis": "z", "origin": [30, 28, 8]},
        name="eave_east",
    ))

    # Short chimney (fits under y=32)
    els.append(cube([6, 30, 6], [18, 32, 18], "#brick", name="chimney"))
    els.append(cube([8, 26, 8], [16, 30, 16], "#blackstone", name="flue"))

    for name, x, z in (
        ("pad_nw", -8, -8),
        ("pad_ne", 18, -8),
        ("pad_sw", -8, 18),
        ("pad_se", 18, 18),
    ):
        els.append(cube([x, 30, z], [x + 6, 31, z + 6], "#iron", name=name))

    return {
        "credit": "PrimalCraft smelter — 3x2x3 brick kiln (vanilla JSON box is -16..32)",
        "textures": {
            "particle": "minecraft:block/bricks",
            "brick": "minecraft:block/bricks",
            "brick_top": "minecraft:block/bricks",
            "iron": "minecraft:block/iron_block",
            "coal": "minecraft:block/coal_block",
            "magma": "minecraft:block/magma",
            "blackstone": "minecraft:block/blackstone",
        },
        "elements": els,
        "display": {
            "gui": {"rotation": [30, 225, 0], "translation": [0, -1, 0], "scale": [0.22, 0.22, 0.22]},
            "ground": {"translation": [0, 2, 0], "scale": [0.14, 0.14, 0.14]},
            "fixed": {"rotation": [0, 180, 0], "scale": [0.2, 0.2, 0.2]},
            "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.14, 0.14, 0.14]},
            "firstperson_righthand": {"rotation": [0, 45, 0], "scale": [0.16, 0.16, 0.16]},
        },
    }


def work_station() -> dict:
    els: list[dict] = []
    # Legs
    for name, x, z in (("leg_nw", 1, 1), ("leg_ne", 12, 1), ("leg_sw", 1, 12), ("leg_se", 12, 12)):
        els.append(cube([x, 0, z], [x + 3, 15, z + 3], "#log", name=name))
    # Stretchers
    els.append(cube([4, 3, 2], [12, 5, 4], "#log", name="rail_n"))
    els.append(cube([4, 3, 12], [12, 5, 14], "#log", name="rail_s"))
    els.append(cube([2, 3, 4], [4, 5, 12], "#log", name="rail_w"))
    els.append(cube([12, 3, 4], [14, 5, 12], "#log", name="rail_e"))
    # Stone apron (crafting-table height)
    els.append(cube([0, 14, 0], [16, 16, 16], "#stone", name="apron"))
    # Wooden top — a bit taller than a crafting table
    els.append(cube([0, 16, 0], [16, 19, 16], "#planks", name="top"))
    # Rim
    els.append(cube([0, 18.5, 0], [16, 19.5, 1], "#log", name="rim_n"))
    els.append(cube([0, 18.5, 15], [16, 19.5, 16], "#log", name="rim_s"))
    els.append(cube([0, 18.5, 1], [1, 19.5, 15], "#log", name="rim_w"))
    els.append(cube([15, 18.5, 1], [16, 19.5, 15], "#log", name="rim_e"))

    return {
        "credit": "PrimalCraft work station — 1x1, taller than a crafting table",
        "textures": {
            "particle": "minecraft:block/oak_planks",
            "planks": "minecraft:block/oak_planks",
            "log": "minecraft:block/oak_log",
            "stone": "minecraft:block/cobblestone",
        },
        "elements": els,
        "display": {
            "gui": {"rotation": [30, 225, 0], "scale": [0.55, 0.55, 0.55]},
            "ground": {"translation": [0, 3, 0], "scale": [0.28, 0.28, 0.28]},
            "fixed": {"scale": [0.5, 0.5, 0.5]},
            "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.35, 0.35, 0.35]},
            "firstperson_righthand": {"rotation": [0, 45, 0], "scale": [0.4, 0.4, 0.4]},
        },
    }


def main() -> None:
    BLOCK.mkdir(parents=True, exist_ok=True)
    write("smelter", smelter())
    write("work_station", work_station())


if __name__ == "__main__":
    main()
