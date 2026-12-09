"""Recolor iron hammer textures into flint (keep wooden handle)."""
from __future__ import annotations

from pathlib import Path

from PIL import Image

BASE = Path(r"C:\Minecraft_Mods\PrimalCraft\src\main\resources\assets\primalcraft\textures\item")

# Flint grayscale ramp (matches flint_plate / flint tool heads)
FLINT = [
    (78, 79, 88),
    (65, 66, 74),
    (54, 55, 62),
    (40, 39, 45),
    (28, 27, 32),
    (16, 15, 18),
]


def is_wood(r: int, g: int, b: int) -> bool:
    if max(r, g, b) < 20:
        return False
    return r > g + 8 and r > b + 15 and g > b


def map_luma(r: int, g: int, b: int) -> tuple[int, int, int]:
    luma = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
    t = max(0.0, min(1.0, luma))
    idx = (1.0 - t) * (len(FLINT) - 1)
    i0 = int(idx)
    i1 = min(len(FLINT) - 1, i0 + 1)
    f = idx - i0
    c0, c1 = FLINT[i0], FLINT[i1]
    return tuple(int(round(c0[i] * (1 - f) + c1[i] * f)) for i in range(3))  # type: ignore[return-value]


def recolor(src_name: str, dst_name: str) -> None:
    img = Image.open(BASE / src_name).convert("RGBA")
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    for x in range(img.width):
        for y in range(img.height):
            r, g, b, a = img.getpixel((x, y))
            if a < 16:
                continue
            if is_wood(r, g, b):
                out.putpixel((x, y), (r, g, b, a))
            else:
                nr, ng, nb = map_luma(r, g, b)
                out.putpixel((x, y), (nr, ng, nb, a))
    out.save(BASE / dst_name)
    print(f"wrote {dst_name}")


if __name__ == "__main__":
    recolor("iron_hammer.png", "flint_hammer.png")
    recolor("iron_hammer_head.png", "flint_hammer_head.png")
