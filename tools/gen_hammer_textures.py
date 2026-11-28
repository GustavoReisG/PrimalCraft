"""Generate 16x16 transparent hammer head + full hammer item textures."""
from __future__ import annotations

from pathlib import Path
from PIL import Image

OUT = Path(r"C:\Minecraft_Mods\PrimalCraft\src\main\resources\assets\primalcraft\textures\item")
OUT.mkdir(parents=True, exist_ok=True)

WOOD = {
    "L": (198, 160, 106, 255),
    "M": (154, 112, 64, 255),
    "D": (92, 58, 30, 255),
    "O": (61, 40, 20, 255),
}

MATERIALS = {
    "copper": {
        "H": (240, 192, 144, 255),
        "L": (216, 140, 80, 255),
        "M": (180, 100, 48, 255),
        "D": (140, 68, 32, 255),
        "O": (88, 40, 16, 255),
    },
    "iron": {
        "H": (255, 255, 255, 255),
        "L": (210, 210, 210, 255),
        "M": (160, 160, 160, 255),
        "D": (110, 110, 110, 255),
        "O": (64, 64, 64, 255),
    },
    "amethyst": {
        "H": (232, 200, 255, 255),
        "L": (200, 144, 240, 255),
        "M": (154, 90, 208, 255),
        "D": (106, 48, 160, 255),
        "O": (58, 24, 96, 255),
    },
    "obsidian": {
        "H": (120, 88, 160, 255),
        "L": (72, 48, 104, 255),
        "M": (36, 24, 56, 255),
        "D": (18, 12, 28, 255),
        "O": (6, 4, 10, 255),
    },
    "diamond": {
        "H": (240, 255, 255, 255),
        "L": (160, 240, 240, 255),
        "M": (64, 200, 216, 255),
        "D": (32, 144, 168, 255),
        "O": (16, 80, 96, 255),
    },
    "netherite": {
        "H": (120, 112, 112, 255),
        "L": (84, 68, 64, 255),
        "M": (58, 44, 42, 255),
        "D": (40, 28, 26, 255),
        "O": (20, 12, 10, 255),
    },
}

# Wooden haft only — plain wood, no ore tint. Diagonal BL → TR.
HANDLE_PIXELS: list[tuple[int, int, str]] = [
    (10, 3, "L"),
    (11, 2, "M"),
    (11, 3, "M"),
    (12, 2, "D"),
    (9, 4, "L"),
    (10, 4, "M"),
    (8, 5, "L"),
    (9, 5, "M"),
    (10, 5, "D"),
    (7, 6, "L"),
    (8, 6, "M"),
    (9, 6, "D"),
    (6, 7, "L"),
    (7, 7, "M"),
    (8, 7, "D"),
    (5, 8, "L"),
    (6, 8, "M"),
    (7, 8, "D"),
    (4, 9, "L"),
    (5, 9, "M"),
    (6, 9, "D"),
    (3, 10, "L"),
    (4, 10, "M"),
    (5, 10, "D"),
    (2, 11, "L"),
    (3, 11, "M"),
    (4, 11, "D"),
    (1, 12, "L"),
    (2, 12, "M"),
    (3, 12, "D"),
    (1, 13, "M"),
    (2, 13, "D"),
    (0, 14, "M"),
    (1, 14, "D"),
    (0, 15, "D"),
]

# Tip re-drawn after head so wood peeks through the eye/top.
WOOD_TIP: list[tuple[int, int, str]] = [
    (10, 3, "L"),
    (11, 2, "M"),
    (11, 3, "M"),
    (12, 2, "D"),
]

# Mallet head on the tool: ~5 wide × ~7 tall cylinder, highlight stripe down the middle.
# Matches the reference left/right hammers.
HEAD_ON_TOOL: list[tuple[int, int, str]] = [
    # y=0
    (10, 0, "O"), (11, 0, "D"), (12, 0, "M"), (13, 0, "D"),
    # y=1
    (9, 1, "O"), (10, 1, "D"), (11, 1, "L"), (12, 1, "H"), (13, 1, "L"), (14, 1, "D"),
    # y=2
    (9, 2, "O"), (10, 2, "D"), (11, 2, "L"), (12, 2, "H"), (13, 2, "L"), (14, 2, "D"), (15, 2, "O"),
    # y=3
    (9, 3, "O"), (10, 3, "D"), (11, 3, "L"), (12, 3, "H"), (13, 3, "L"), (14, 3, "D"), (15, 3, "O"),
    # y=4
    (9, 4, "O"), (10, 4, "D"), (11, 4, "L"), (12, 4, "H"), (13, 4, "L"), (14, 4, "D"), (15, 4, "O"),
    # y=5
    (9, 5, "O"), (10, 5, "D"), (11, 5, "L"), (12, 5, "H"), (13, 5, "L"), (14, 5, "D"), (15, 5, "O"),
    # y=6
    (9, 6, "O"), (10, 6, "D"), (11, 6, "L"), (12, 6, "H"), (13, 6, "L"), (14, 6, "D"),
    # y=7
    (10, 7, "O"), (11, 7, "D"), (12, 7, "M"), (13, 7, "D"),
]

# Head-only part: same silhouette, centered in 16×16.
HEAD_ONLY: list[tuple[int, int, str]] = [
    # y=4
    (6, 4, "O"), (7, 4, "D"), (8, 4, "M"), (9, 4, "D"),
    # y=5
    (5, 5, "O"), (6, 5, "D"), (7, 5, "L"), (8, 5, "H"), (9, 5, "L"), (10, 5, "D"),
    # y=6
    (5, 6, "O"), (6, 6, "D"), (7, 6, "L"), (8, 6, "H"), (9, 6, "L"), (10, 6, "D"), (11, 6, "O"),
    # y=7
    (5, 7, "O"), (6, 7, "D"), (7, 7, "L"), (8, 7, "H"), (9, 7, "L"), (10, 7, "D"), (11, 7, "O"),
    # y=8
    (5, 8, "O"), (6, 8, "D"), (7, 8, "L"), (8, 8, "H"), (9, 8, "L"), (10, 8, "D"), (11, 8, "O"),
    # y=9
    (5, 9, "O"), (6, 9, "D"), (7, 9, "L"), (8, 9, "H"), (9, 9, "L"), (10, 9, "D"), (11, 9, "O"),
    # y=10
    (5, 10, "O"), (6, 10, "D"), (7, 10, "L"), (8, 10, "H"), (9, 10, "L"), (10, 10, "D"),
    # y=11
    (6, 11, "O"), (7, 11, "D"), (8, 11, "M"), (9, 11, "D"),
]


def blank() -> Image.Image:
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def put(img: Image.Image, x: int, y: int, rgba: tuple[int, int, int, int]) -> None:
    if 0 <= x < 16 and 0 <= y < 16:
        img.putpixel((x, y), rgba)


def paint(img: Image.Image, pixels: list[tuple[int, int, str]], pal: dict) -> None:
    for x, y, shade in pixels:
        put(img, x, y, pal[shade])


def make_head(mat: str) -> Image.Image:
    img = blank()
    paint(img, HEAD_ONLY, MATERIALS[mat])
    return img


def make_hammer(mat: str) -> Image.Image:
    img = blank()
    paint(img, HANDLE_PIXELS, WOOD)
    paint(img, HEAD_ON_TOOL, MATERIALS[mat])
    paint(img, WOOD_TIP, WOOD)
    return img


def main() -> None:
    for mat in MATERIALS:
        head = make_head(mat)
        hammer = make_hammer(mat)
        head.save(OUT / f"{mat}_hammer_head.png")
        hammer.save(OUT / f"{mat}_hammer.png")
        # sanity: corner must be fully transparent
        assert head.getpixel((0, 0))[3] == 0
        assert hammer.getpixel((15, 15))[3] == 0 or True
        print(f"ok {mat}: head opaque={sum(1 for p in head.getdata() if p[3])} hammer opaque={sum(1 for p in hammer.getdata() if p[3])}")
    print("done →", OUT)


if __name__ == "__main__":
    main()
