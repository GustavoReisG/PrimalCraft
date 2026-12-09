"""8 Minecraft-like 20x20 round wood shields on a 40x80 sheet."""
from __future__ import annotations

import math
from pathlib import Path

from PIL import Image

OUT = Path.home() / "Downloads" / "Escudos.PNG"
CELL = 20
CX = CY = 9.5
R = 9.15

# Quantized dark oak / spruce — few steps, like MC item textures
OUTLINE = (32, 18, 8)
RIM = (48, 28, 12)
SHADOW = (58, 36, 16)
DARK = (74, 46, 22)
MID = (94, 60, 28)
LIGHT = (114, 76, 38)
HI = (132, 92, 48)
SEAM = (38, 22, 10)
STUD = (28, 16, 6)
STUD_H = (140, 100, 54)
BOSS = (52, 32, 14)
BOSS_M = (88, 56, 26)
BOSS_H = (124, 86, 44)

STEPS = [SHADOW, DARK, MID, LIGHT, HI]


def blank() -> Image.Image:
    return Image.new("RGBA", (CELL, CELL), (0, 0, 0, 0))


def d(x: float, y: float) -> float:
    return math.hypot(x - CX, y - CY)


def put(px, x: int, y: int, c: tuple[int, int, int]) -> None:
    if 0 <= x < CELL and 0 <= y < CELL:
        px[x, y] = (*c, 255)


def shade(x: int, y: int, mode: str) -> tuple[int, int, int]:
    nx = (x - CX) / R
    ny = (y - CY) / R
    # top-left light, hard-stepped
    light = 0.50 - 0.30 * nx - 0.40 * ny

    if mode == "plank_h":
        light += 0.08 if (y // 3) % 2 == 0 else -0.06
    elif mode == "plank_v":
        light += 0.08 if (x // 3) % 2 == 0 else -0.06
    elif mode == "radial":
        light += 0.04 * math.sin(math.atan2(ny, nx) * 4)

    # MC wood speckles
    n = (x * 7 + y * 13) & 15
    if n == 0:
        light -= 0.10
    elif n == 3:
        light += 0.08
    elif n == 8:
        light -= 0.05

    idx = int(max(0.0, min(0.999, light)) * (len(STEPS) - 1))
    return STEPS[idx]


def fill(px, mode: str, rim: int = 2) -> None:
    for y in range(CELL):
        for x in range(CELL):
            dd = d(x, y)
            if dd > R:
                continue
            if dd > R - 0.85:
                put(px, x, y, OUTLINE)
            elif dd > R - rim:
                put(px, x, y, RIM)
            else:
                put(px, x, y, shade(x, y, mode))


def ring(px, r_out: float, r_in: float, color) -> None:
    for y in range(CELL):
        for x in range(CELL):
            dd = d(x, y)
            if r_in < dd <= r_out and px[x, y][3]:
                put(px, x, y, color)


def umbo(px, rad: float = 2.2) -> None:
    for y in range(CELL):
        for x in range(CELL):
            dd = d(x, y)
            if dd > rad:
                continue
            nx = (x - CX) / rad
            ny = (y - CY) / rad
            light = 0.48 - 0.4 * nx - 0.5 * ny
            if dd > rad - 0.7:
                c = OUTLINE
            elif light > 0.55:
                c = BOSS_H
            elif light > 0.18:
                c = BOSS_M
            else:
                c = BOSS
            put(px, x, y, c)


def stud(px, x: int, y: int) -> None:
    if not (0 <= x < CELL and 0 <= y < CELL):
        return
    if px[x, y][3] == 0 or d(x, y) > R - 1.2:
        return
    put(px, x, y, STUD)
    # tiny highlight NW — classic MC stud cue
    hx, hy = x - 1, y - 1
    if 0 <= hx < CELL and 0 <= hy < CELL and px[hx, hy][3] and d(hx, hy) < R - 1.5:
        put(px, hx, hy, STUD_H)


def rivet_ring(px, radius: float, n: int) -> None:
    for i in range(n):
        ang = -math.pi / 2 + i * (2 * math.pi / n)
        stud(px, int(round(CX + math.cos(ang) * radius)), int(round(CY + math.sin(ang) * radius)))


def seams_h(px, ys=(5, 8, 11, 14)) -> None:
    for y in ys:
        for x in range(CELL):
            if px[x, y][3] and d(x, y) < R - 2.0:
                put(px, x, y, SEAM)


def seams_v(px, xs=(5, 8, 11, 14)) -> None:
    for x in xs:
        for y in range(CELL):
            if px[x, y][3] and d(x, y) < R - 2.0:
                put(px, x, y, SEAM)


def cross(px) -> None:
    for y in range(CELL):
        for x in range(CELL):
            if not px[x, y][3] or d(x, y) > R - 2:
                continue
            if abs(x - CX) < 0.75 or abs(y - CY) < 0.75:
                put(px, x, y, SEAM)
            elif abs(x - CX) < 1.6 or abs(y - CY) < 1.6:
                r, g, b, a = px[x, y]
                put(px, x, y, (max(0, r - 20), max(0, g - 14), max(0, b - 8)))


def xband(px) -> None:
    for y in range(CELL):
        for x in range(CELL):
            if not px[x, y][3] or d(x, y) > R - 2:
                continue
            a = abs((x - CX) - (y - CY))
            b = abs((x - CX) + (y - CY))
            if a < 0.75 or b < 0.75:
                put(px, x, y, SEAM)
            elif a < 1.45 or b < 1.45:
                r, g, b0, _ = px[x, y]
                put(px, x, y, (max(0, r - 18), max(0, g - 12), max(0, b0 - 8)))


def darken(px, amt: int = 8) -> None:
    for y in range(CELL):
        for x in range(CELL):
            r, g, b, a = px[x, y]
            if a:
                put(px, x, y, (max(0, r - amt), max(0, g - amt + 1), max(0, b - amt + 2)))


def make(i: int) -> Image.Image:
    im = blank()
    px = im.load()

    if i == 0:  # plain
        fill(px, "radial")
        umbo(px)
    elif i == 1:  # horizontal planks + rivets
        fill(px, "plank_h")
        seams_h(px)
        rivet_ring(px, R - 3.0, 8)
        umbo(px, 2.0)
    elif i == 2:  # inner ring
        fill(px, "radial")
        ring(px, R - 3.0, R - 3.9, RIM)
        umbo(px)
    elif i == 3:  # cross
        fill(px, "radial")
        cross(px)
        umbo(px)
    elif i == 4:  # double rings
        fill(px, "radial")
        ring(px, R - 2.5, R - 3.4, SHADOW)
        ring(px, 4.9, 4.0, RIM)
        umbo(px, 1.9)
    elif i == 5:  # studded
        fill(px, "plank_h")
        rivet_ring(px, R - 2.7, 8)
        rivet_ring(px, 4.0, 6)
        umbo(px, 1.8)
    elif i == 6:  # X
        fill(px, "radial")
        xband(px)
        ring(px, 3.5, 2.6, RIM)
        umbo(px, 2.0)
    else:  # vertical planks, thicker rim
        fill(px, "plank_v", rim=3)
        seams_v(px)
        darken(px, 7)
        rivet_ring(px, R - 3.4, 8)
        umbo(px, 2.3)

    return im


def main() -> None:
    sheet = Image.new("RGBA", (40, 80), (0, 0, 0, 0))
    for i in range(8):
        tile = make(i)
        sheet.paste(tile, ((i % 2) * CELL, (i // 2) * CELL), tile)
    sheet.save(OUT)
    print("saved", OUT, sheet.size)
    prev = Path.home() / "Downloads" / "Escudos_preview.png"
    sheet.resize((400, 800), Image.NEAREST).save(prev)
    print("preview", prev)


if __name__ == "__main__":
    main()
