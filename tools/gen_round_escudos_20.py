"""Hand-painted 20x20 round shields — literal pixel maps, dump to PNG only."""
from pathlib import Path

from PIL import Image

OUT = Path(r"C:\Users\Gusta\Downloads\EscudosRedondos")

# Silhouette = reference ring layout.
# Letters are colors. '.' = transparent.
# O outer rim | I inner rim | wood/metal fill letters | rivet R/H/S


def save(name: str, grid: list[str], pal: dict[str, tuple[int, int, int]]) -> None:
    img = Image.new("RGBA", (20, 20), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(grid):
        if len(row) != 20:
            raise ValueError(f"{name} y={y} len={len(row)} row={row!r}")
        for x, ch in enumerate(row):
            if ch == ".":
                continue
            if ch not in pal:
                raise KeyError(f"{name} unknown '{ch}' at {x},{y}")
            px[x, y] = (*pal[ch], 255)
    img.save(OUT / f"{name}.png")
    print("wrote", name)


# -----------------------------------------------------------------------------
# MADEIRA
# O/I dark oak rim
# A seam  B dark plank  C mid  D light  E highlight
# S rivet shade  R rivet body  H rivet highlight
# -----------------------------------------------------------------------------
MADEIRA = [
    ".......OOOOOO.......",
    ".....OOCDDDDCCOO.....",
    "...OOCBCCDDDCCBCOO...",
    "..OCDDDIIIIIIIDDDCO..",
    "..OCDIIBCCDDCBIIDCO..",
    ".OCDIBCCDEDCCDDBIDCO.",
    ".OCDIBIIBCCBIIEBIDCO.",
    "OCDIBIBCCDDECCBIBIDCO",
    "OCDIBCCDDRRHDDCCBIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBCCDDRRSDDCCBIDCO",
    "OCBIBIBCCDDECCBIBIDCO",
    ".OCBIBIIBCCBIIEBIBCO.",
    ".OCBIBCCBCCDCCCBIBCO.",
    "..OCBIIBCCDDCBIICBO..",
    "..OCBBBIIIIIIIBBBCO..",
    "...OOCBCCDCCBCCBOO...",
    ".....OOCBBBBCOO.....",
    ".......OOOOOO.......",
]
MADEIRA_PAL = {
    "O": (48, 30, 14),
    "I": (62, 40, 20),
    "A": (58, 36, 18),
    "B": (78, 50, 24),
    "C": (98, 66, 34),
    "D": (120, 84, 46),
    "E": (142, 102, 56),
    "R": (86, 56, 28),
    "H": (118, 82, 44),
    "S": (40, 24, 12),
}

# -----------------------------------------------------------------------------
# FERRO — brushed metal, cool grey
# -----------------------------------------------------------------------------
FERRO = [
    ".......OOOOOO.......",
    ".....OOCDDDDCCOO.....",
    "...OOCBCCDDDCCBCOO...",
    "..OCDDDIIIIIIIDDDCO..",
    "..OCDIIBCCDDCBIIDCO..",
    ".OCDIBCCDEDCCDDBIDCO.",
    ".OCDIBIIBCCBIIEBIDCO.",
    "OCDIBIBCCDDECCBIBIDCO",
    "OCDIBCCDDRRHDDCCBIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBCCDDRRSDDCCBIDCO",
    "OCBIBIBCCDDECCBIBIDCO",
    ".OCBIBIIBCCBIIEBIBCO.",
    ".OCBIBCCBCCDCCCBIBCO.",
    "..OCBIIBCCDDCBIICBO..",
    "..OCBBBIIIIIIIBBBCO..",
    "...OOCBCCDCCBCCBOO...",
    ".....OOCBBBBCOO.....",
    ".......OOOOOO.......",
]
FERRO_PAL = {
    "O": (42, 44, 50),
    "I": (72, 76, 84),
    "B": (110, 114, 122),
    "C": (150, 154, 162),
    "D": (186, 190, 198),
    "E": (214, 218, 224),
    "R": (130, 134, 142),
    "H": (200, 204, 212),
    "S": (58, 62, 70),
}

# -----------------------------------------------------------------------------
# COBRE — same strokes as ferro, copper + 2 patina dots (P)
# -----------------------------------------------------------------------------
COBRE = [
    ".......OOOOOO.......",
    ".....OOCDDDDCCOO.....",
    "...OOCBCCDDDCCBCOO...",
    "..OCDDDIIIIIIIDDDCO..",
    "..OCDIIBCCDDCBIIDCO..",
    ".OCDIBCCDEDCCDDPIDCO.",
    ".OCDIBIIBCCBIIEBIDCO.",
    "OCDIBIBCCDDECCBIBIDCO",
    "OCDIBCCDDRRHDDCCBIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBPCDRHRHRHDCCIDCO",
    "OCBIBCCDDRRSDDCCBIDCO",
    "OCBIBIBCCDDECCBIBIDCO",
    ".OCBIBIIBCCBIIEBIBCO.",
    ".OCBIBCCBCCDCCCBIBCO.",
    "..OCBIIBCCDDCBIICBO..",
    "..OCBBBIIIIIIIBBBCO..",
    "...OOCBCCDCCBCCBOO...",
    ".....OOCBBBBCOO.....",
    ".......OOOOOO.......",
]
COBRE_PAL = {
    "O": (84, 42, 22),
    "I": (118, 60, 32),
    "B": (150, 78, 42),
    "C": (186, 106, 58),
    "D": (214, 136, 80),
    "E": (236, 164, 108),
    "P": (92, 114, 82),
    "R": (168, 90, 48),
    "H": (220, 148, 90),
    "S": (70, 34, 18),
}

# -----------------------------------------------------------------------------
# OURO
# -----------------------------------------------------------------------------
OURO = [
    ".......OOOOOO.......",
    ".....OOCDDDDCCOO.....",
    "...OOCBCCDDECCBCOO...",
    "..OCDDDIIIIIIIDDDCO..",
    "..OCDIIBCCDDCBIIDCO..",
    ".OCDIBCCDEDCCDDBIDCO.",
    ".OCDIBIIBCCBIIEBIDCO.",
    "OCDIBIBCCDDECCBIBIDCO",
    "OCDIBCCDDRRHDDCCBIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBCCDDRRSDDCCBIDCO",
    "OCBIBIBCCDDECCBIBIDCO",
    ".OCBIBIIBCCBIIEBIBCO.",
    ".OCBIBCCBCCDCCCBIBCO.",
    "..OCBIIBCCDDCBIICBO..",
    "..OCBBBIIIIIIIBBBCO..",
    "...OOCBCCDCCBCCBOO...",
    ".....OOCBBBBCOO.....",
    ".......OOOOOO.......",
]
OURO_PAL = {
    "O": (108, 68, 12),
    "I": (150, 100, 20),
    "B": (186, 136, 28),
    "C": (220, 176, 42),
    "D": (240, 204, 78),
    "E": (255, 232, 130),
    "R": (196, 148, 32),
    "H": (255, 220, 110),
    "S": (96, 60, 10),
}

# -----------------------------------------------------------------------------
# DIAMANTE
# -----------------------------------------------------------------------------
DIAMANTE = [
    ".......OOOOOO.......",
    ".....OOCDDDDCCOO.....",
    "...OOCBCCDDECCBCOO...",
    "..OCDDDIIIIIIIDDDCO..",
    "..OCDIIBCCDDCBIIDCO..",
    ".OCDIBCCDEDCCDDBIDCO.",
    ".OCDIBIIBCCBIIEBIDCO.",
    "OCDIBIBCCDDECCBIBIDCO",
    "OCDIBCCDDRRHDDCCBIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBCCDDRRSDDCCBIDCO",
    "OCBIBIBCCDDECCBIBIDCO",
    ".OCBIBIIBCCBIIEBIBCO.",
    ".OCBIBCCBCCDCCCBIBCO.",
    "..OCBIIBCCDDCBIICBO..",
    "..OCBBBIIIIIIIBBBCO..",
    "...OOCBCCDCCBCCBOO...",
    ".....OOCBBBBCOO.....",
    ".......OOOOOO.......",
]
DIAMANTE_PAL = {
    "O": (16, 72, 82),
    "I": (36, 120, 132),
    "B": (52, 168, 176),
    "C": (92, 210, 214),
    "D": (150, 240, 238),
    "E": (220, 255, 252),
    "R": (70, 180, 188),
    "H": (190, 250, 248),
    "S": (18, 70, 80),
}

# -----------------------------------------------------------------------------
# NETHERITE — quiet dark metal, clear rims, one purple fleck, readable boss
# -----------------------------------------------------------------------------
NETHERITE = [
    ".......OOOOOO.......",
    ".....OOCBBBBCOO.....",
    "...OOCBCCBBCCBCOO...",
    "..OCBBBIIIIIIIBBBCO..",
    "..OCBIIBCCBCBIIBCO..",
    ".OCBIBCCBCCBCCBIBCO.",
    ".OCBIBIIBCCBIIBBIBCO.",
    "OCBIBIBCCBBCCBIBIBCO",
    "OCBIBCCBBRRHBBCCIBCO",
    "OCBIBCCBRHRHRHBCCBCO",
    "OCBIBPCBRHRHRHBCCBCO",
    "OCBIBCCBBRRSBBCCIBCO",
    "OCBIBIBCCBBCCBIBIBCO",
    ".OCBIBIIBCCBIIBBIBCO.",
    ".OCBIBCCBCCBCCBIBCO.",
    "..OCBIIBCCBCBIIBCO..",
    "..OCBBBIIIIIIIBBBCO..",
    "...OOCBCCBBCCBCOO...",
    ".....OOCBBBBCOO.....",
    ".......OOOOOO.......",
]
NETHERITE_PAL = {
    "O": (12, 10, 12),
    "I": (40, 32, 34),
    "B": (58, 46, 46),
    "C": (78, 62, 60),
    "P": (92, 48, 118),
    "R": (70, 56, 54),
    "H": (110, 90, 86),
    "S": (22, 16, 18),
}

# -----------------------------------------------------------------------------
# OBSIDIAN — dark glass, purple streaks
# -----------------------------------------------------------------------------
OBSIDIAN = [
    ".......OOOOOO.......",
    ".....OOCBBBBCOO.....",
    "...OOCBCCDCCBCOO...",
    "..OCBBBIIIIIIIBBBCO..",
    "..OCBIIBCCDDCIIBCO..",
    ".OCBIBCCBDECBCCIBCO.",
    ".OCBIBIIBCCBIIBBIBCO.",
    "OCBIBIBCCBDCCBIBIBCO",
    "OCBIBCCBBRRHBBCCIBCO",
    "OCBIBCCBRHRHRHBCCBCO",
    "OCBIBCCBRHRHRHBCCBCO",
    "OCBIBCCBBRRSBBCCIBCO",
    "OCBIBIBCCBDCCBIBIBCO",
    ".OCBIBIIBCCBIIBBIBCO.",
    ".OCBIBCCBCCBCCBIBCO.",
    "..OCBIIBCCDDCIIBCO..",
    "..OCBBBIIIIIIIBBBCO..",
    "...OOCBCCBBCCBCOO...",
    ".....OOCBBBBCOO.....",
    ".......OOOOOO.......",
]
OBSIDIAN_PAL = {
    "O": (6, 2, 14),
    "I": (24, 10, 42),
    "B": (36, 14, 58),
    "C": (58, 24, 92),
    "D": (110, 64, 168),
    "E": (160, 110, 210),
    "R": (70, 32, 110),
    "H": (140, 90, 196),
    "S": (10, 4, 20),
}

# -----------------------------------------------------------------------------
# AMETISTA
# -----------------------------------------------------------------------------
AMETISTA = [
    ".......OOOOOO.......",
    ".....OOCDDDDCCOO.....",
    "...OOCBCCDDECCBCOO...",
    "..OCDDDIIIIIIIDDDCO..",
    "..OCDIIBCCDDCBIIDCO..",
    ".OCDIBCCDEDCCDDBIDCO.",
    ".OCDIBIIBCCBIIEBIDCO.",
    "OCDIBIBCCDDECCBIBIDCO",
    "OCDIBCCDDRRHDDCCBIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBCCDRHRHRHDCCIDCO",
    "OCBIBCCDDRRSDDCCBIDCO",
    "OCBIBIBCCDDECCBIBIDCO",
    ".OCBIBIIBCCBIIEBIBCO.",
    ".OCBIBCCBCCDCCCBIBCO.",
    "..OCBIIBCCDDCBIICBO..",
    "..OCBBBIIIIIIIBBBCO..",
    "...OOCBCCDCCBCCBOO...",
    ".....OOCBBBBCOO.....",
    ".......OOOOOO.......",
]
AMETISTA_PAL = {
    "O": (42, 18, 72),
    "I": (78, 36, 128),
    "B": (118, 64, 172),
    "C": (156, 96, 206),
    "D": (190, 140, 230),
    "E": (230, 200, 255),
    "R": (140, 80, 190),
    "H": (210, 180, 245),
    "S": (48, 20, 80),
}


VARIANTS = [
    ("madeira", MADEIRA, MADEIRA_PAL),
    ("ferro", FERRO, FERRO_PAL),
    ("cobre", COBRE, COBRE_PAL),
    ("ouro", OURO, OURO_PAL),
    ("diamante", DIAMANTE, DIAMANTE_PAL),
    ("netherite", NETHERITE, NETHERITE_PAL),
    ("obsidian", OBSIDIAN, OBSIDIAN_PAL),
    ("ametista", AMETISTA, AMETISTA_PAL),
]


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    names = []
    for name, grid, pal in VARIANTS:
        # normalize rows that may have drifted — hard fail instead
        save(name, grid, pal)
        names.append(name)

    scale, gap = 8, 6
    strip = Image.new(
        "RGBA",
        (len(names) * 20 * scale + (len(names) - 1) * gap, 20 * scale),
        (24, 24, 24, 255),
    )
    for i, name in enumerate(names):
        im = Image.open(OUT / f"{name}.png").resize((20 * scale, 20 * scale), Image.NEAREST)
        strip.paste(im, (i * (20 * scale + gap), 0), im)
    strip.save(OUT / "_preview.png")
    Image.open(OUT / "madeira.png").resize((200, 200), Image.NEAREST).save(OUT / "_madeira.png")
    Image.open(OUT / "netherite.png").resize((200, 200), Image.NEAREST).save(OUT / "_netherite.png")
    print("saved", OUT)


if __name__ == "__main__":
    main()
