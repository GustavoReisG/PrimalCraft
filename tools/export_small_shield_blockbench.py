"""Export Blockbench .bbmodel + 64x64 entity sheet for the 20x20 round small shield."""
from __future__ import annotations

import json
import math
import uuid
from pathlib import Path

from PIL import Image

DL = Path.home() / "Downloads" / "small_shield_blockbench"
FACE = Path.home() / "Downloads" / "small_shield_20.png"
SIZE = 20
TEX = 64

WOOD_DARK = (86, 64, 30)
WOOD_MID = (112, 86, 44)
WOOD_LIGHT = (138, 108, 58)
WOOD_RIM_D = (72, 52, 22)
WOOD_RIM_L = (124, 96, 50)
BOSS_D = (96, 72, 34)
BOSS_L = (150, 120, 68)
GRAIN = (78, 56, 24)


def paint_face(front: bool, reuse: Image.Image | None = None) -> Image.Image:
    if front and reuse is not None:
        return reuse.copy()
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    px = img.load()
    cx = cy = (SIZE - 1) / 2.0
    radius = SIZE / 2.0 - 0.35
    plank_w = max(3, SIZE // 5)
    for y in range(SIZE):
        for x in range(SIZE):
            d = math.hypot(x - cx, y - cy)
            if d > radius:
                continue
            if d > radius - 1.7:
                if d > radius - 0.65:
                    c = WOOD_RIM_L if x + y < SIZE - 1 else WOOD_RIM_D
                else:
                    c = WOOD_RIM_D if (x + y) % 2 == 0 else tuple(
                        min(255, WOOD_RIM_D[i] + 10) for i in range(3))
            elif front:
                plank = (x // plank_w) % 2
                c = WOOD_LIGHT if plank else WOOD_MID
                if (x + y * 2) % 9 == 0:
                    c = WOOD_DARK
                if (x * 3 + y) % 11 == 0:
                    c = GRAIN
            else:
                plank = (x // plank_w) % 2
                c = WOOD_MID if plank else WOOD_DARK
                if (x + y) % 5 == 0:
                    c = GRAIN
            bd = math.hypot(x - cx, y - cy)
            if front and bd <= SIZE * 0.14:
                if bd < SIZE * 0.055:
                    c = BOSS_L
                elif bd < SIZE * 0.1:
                    c = tuple((BOSS_L[i] + BOSS_D[i]) // 2 for i in range(3))
                else:
                    c = BOSS_D
            if front:
                ring = radius - SIZE * 0.18
                if abs(d - ring) < 0.7:
                    ang = math.atan2(y - cy, x - cx)
                    for k in range(8):
                        target = -math.pi + k * (math.pi / 4)
                        if abs((ang - target + math.pi) % (2 * math.pi) - math.pi) < 0.22:
                            c = GRAIN
                            break
            px[x, y] = (*c, 255)
    return img


def fill_rect(sp, x0: int, y0: int, w: int, h: int, color: tuple[int, int, int], noise: bool = False):
    for y in range(h):
        for x in range(w):
            c = color
            if noise and (x + y * 3) % 4 == 0:
                c = tuple(max(0, color[i] - 12) for i in range(3))
            elif noise and (x * 2 + y) % 5 == 0:
                c = tuple(min(255, color[i] + 10) for i in range(3))
            sp[x0 + x, y0 + y] = (*c, 255)


def build_entity_sheet(front: Image.Image, back: Image.Image) -> Image.Image:
    """64x64 UV sheet for plate 20x20x1 @ (0,0) + handle 2x6x6 @ (44,0)."""
    sheet = Image.new("RGBA", (TEX, TEX), (0, 0, 0, 0))
    sp = sheet.load()
    cx = cy = (SIZE - 1) / 2.0
    radius = SIZE / 2.0 - 0.35

    def in_disk(x: float, y: float) -> bool:
        return math.hypot(x - cx, y - cy) <= radius

    # Edge strips only on circle silhouette (no square corners).
    for i in range(SIZE):
        if in_disk(i, 0):
            sp[1 + i, 0] = (*WOOD_RIM_D, 255)   # down
            sp[21 + i, 0] = (*WOOD_DARK, 255)   # up
        if in_disk(0, i):
            sp[0, 1 + i] = (*WOOD_DARK, 255)    # west
        if in_disk(SIZE - 1, i):
            sp[21, 1 + i] = (*WOOD_RIM_L, 255)  # east

    sheet.paste(front, (1, 1), front)   # north
    sheet.paste(back, (22, 1), back)    # south

    # Handle UV @ (44,0) for 2x6x6
    fill_rect(sp, 50, 0, 2, 6, WOOD_MID, True)    # down
    fill_rect(sp, 52, 0, 2, 6, WOOD_DARK, True)   # up
    fill_rect(sp, 44, 6, 6, 6, WOOD_MID, True)    # west
    fill_rect(sp, 50, 6, 2, 6, WOOD_LIGHT, True)  # north
    fill_rect(sp, 52, 6, 6, 6, WOOD_DARK, True)   # east
    fill_rect(sp, 58, 6, 2, 6, WOOD_MID, True)    # south
    for y in range(8, 12):
        for x in range(44, 50):
            r, g, b, a = sp[x, y]
            if a:
                sp[x, y] = (max(0, r - 20), max(0, g - 16), max(0, b - 10), a)
    return sheet


def face_uv(u0: int, v0: int, u1: int, v1: int) -> dict:
    return {"uv": [u0, v0, u1, v1], "texture": 0}


def build_bbmodel(tex_path: Path) -> dict:
    plate_uuid = str(uuid.uuid4())
    handle_uuid = str(uuid.uuid4())
    tex_uuid = str(uuid.uuid4())
    root_uuid = str(uuid.uuid4())

    plate_faces = {
        "north": face_uv(1, 1, 21, 21),
        "east": face_uv(21, 1, 22, 21),
        "south": face_uv(22, 1, 42, 21),
        "west": face_uv(0, 1, 1, 21),
        "up": face_uv(21, 0, 41, 1),
        "down": face_uv(1, 0, 21, 1),
    }
    handle_faces = {
        "north": face_uv(50, 6, 52, 12),
        "east": face_uv(52, 6, 58, 12),
        "south": face_uv(58, 6, 60, 12),
        "west": face_uv(44, 6, 50, 12),
        "up": face_uv(52, 0, 54, 6),
        "down": face_uv(50, 0, 52, 6),
    }

    return {
        "meta": {
            "format_version": "4.10",
            "model_format": "free",
            "box_uv": False,
        },
        "name": "small_shield",
        "model_identifier": "",
        "visible_box": [1.25, 1.25, 0],
        "variable_placeholders": "",
        "variable_placeholder_buttons": [],
        "timeline_setups": [],
        "unhandled_root_fields": {},
        "resolution": {"width": TEX, "height": TEX},
        "elements": [
            {
                "name": "plate",
                "box_uv": False,
                "rescale": False,
                "locked": False,
                "from": [-10, -10, -2],
                "to": [10, 10, -1],
                "autouv": 0,
                "color": 2,
                "origin": [0, 0, 0],
                "faces": plate_faces,
                "uuid": plate_uuid,
            },
            {
                "name": "handle",
                "box_uv": False,
                "rescale": False,
                "locked": False,
                "from": [-1, -3, -1],
                "to": [1, 3, 5],
                "autouv": 0,
                "color": 5,
                "origin": [0, 0, 0],
                "faces": handle_faces,
                "uuid": handle_uuid,
            },
        ],
        "outliner": [
            {
                "name": "small_shield",
                "origin": [0, 0, 0],
                "color": 0,
                "uuid": root_uuid,
                "export": True,
                "mirror_uv": False,
                "isOpen": True,
                "locked": False,
                "visibility": True,
                "autouv": 0,
                "children": [plate_uuid, handle_uuid],
            }
        ],
        "textures": [
            {
                "path": str(tex_path).replace("\\", "/"),
                "name": "small_shield_entity.png",
                "folder": "",
                "namespace": "",
                "id": "0",
                "group": "",
                "width": TEX,
                "height": TEX,
                "uv_width": TEX,
                "uv_height": TEX,
                "particle": False,
                "use_as_default": False,
                "layers_enabled": False,
                "sync_to_project": "",
                "render_mode": "default",
                "render_sides": "auto",
                "frame_time": 1,
                "frame_order_type": "loop",
                "frame_order": "",
                "frame_interpolate": False,
                "visible": True,
                "internal": False,
                "saved": True,
                "uuid": tex_uuid,
                "relative_path": "./small_shield_entity.png",
            }
        ],
    }


def build_java_model() -> dict:
    """Minecraft Java item model (also importable in Blockbench)."""
    return {
        "credit": "PrimalCraft — small round shield (20x20)",
        "texture_size": [64, 64],
        "textures": {
            "0": "small_shield_entity",
            "particle": "small_shield_entity",
        },
        "elements": [
            {
                "name": "plate",
                "from": [6, 6, 6],
                "to": [26, 26, 7],
                "rotation": {"angle": 0, "axis": "y", "origin": [16, 16, 16]},
                "faces": {
                    "north": {"uv": [1, 1, 21, 21], "texture": "#0"},
                    "east": {"uv": [21, 1, 22, 21], "texture": "#0"},
                    "south": {"uv": [22, 1, 42, 21], "texture": "#0"},
                    "west": {"uv": [0, 1, 1, 21], "texture": "#0"},
                    "up": {"uv": [21, 0, 41, 1], "texture": "#0"},
                    "down": {"uv": [1, 0, 21, 1], "texture": "#0"},
                },
            },
            {
                "name": "handle",
                "from": [15, 13, 7],
                "to": [17, 19, 13],
                "rotation": {"angle": 0, "axis": "y", "origin": [16, 16, 16]},
                "faces": {
                    "north": {"uv": [50, 6, 52, 12], "texture": "#0"},
                    "east": {"uv": [52, 6, 58, 12], "texture": "#0"},
                    "south": {"uv": [58, 6, 60, 12], "texture": "#0"},
                    "west": {"uv": [44, 6, 50, 12], "texture": "#0"},
                    "up": {"uv": [52, 0, 54, 6], "texture": "#0"},
                    "down": {"uv": [50, 0, 52, 6], "texture": "#0"},
                },
            },
        ],
        "display": {
            "thirdperson_righthand": {
                "rotation": [0, 90, 0],
                "translation": [0, 0, 0],
                "scale": [0.85, 0.85, 0.85],
            },
            "firstperson_righthand": {
                "rotation": [0, 180, 5],
                "translation": [0, 0, 0],
                "scale": [1.05, 1.05, 1.05],
            },
            "gui": {
                "rotation": [15, -25, -5],
                "translation": [0, 0, 0],
                "scale": [0.75, 0.75, 0.75],
            },
            "fixed": {
                "rotation": [0, 180, 0],
                "translation": [0, 0, 0],
                "scale": [0.55, 0.55, 0.55],
            },
        },
    }


def main():
    DL.mkdir(parents=True, exist_ok=True)

    reuse = None
    if FACE.exists():
        im = Image.open(FACE).convert("RGBA")
        if im.size == (SIZE, SIZE):
            reuse = im

    front = paint_face(True, reuse)
    back = paint_face(False)
    sheet = build_entity_sheet(front, back)

    tex_path = DL / "small_shield_entity.png"
    sheet.save(tex_path)
    front.save(DL / "small_shield_20.png")
    sheet.resize((512, 512), Image.NEAREST).save(DL / "preview_entity_sheet.png")

    bb_path = DL / "small_shield.bbmodel"
    bb_path.write_text(json.dumps(build_bbmodel(tex_path), indent="\t"), encoding="utf-8")

    java_path = DL / "small_shield.json"
    java_path.write_text(json.dumps(build_java_model(), indent=2), encoding="utf-8")

    print("Wrote", DL)
    for p in sorted(DL.iterdir()):
        print(f"  {p.name} ({p.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
