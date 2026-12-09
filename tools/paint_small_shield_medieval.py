"""Medieval dark-oak buckler — silhouette only, solid contiguous shapes (no speckles)."""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
MASK = Path(r"C:\Users\Gusta\AppData\Local\Temp\ai-chat-attachment-7572371279669038458.png")
OUT_ITEM = ROOT / "src/main/resources/assets/primalcraft/textures/item"
OUT_ENTITY = ROOT / "src/main/resources/assets/primalcraft/textures/entity/shield"
TMP = ROOT / "tmp_shield"

# 4 dark-oak tones
T0 = (22, 13, 6)
T1 = (48, 30, 15)
T2 = (74, 48, 25)
T3 = (108, 72, 38)


def load_sil() -> set[tuple[int, int]]:
    m = Image.open(MASK).convert("RGBA").load()
    return {(x, y) for y in range(20) for x in range(20) if m[x, y][3] >= 10}


def edge(x: int, y: int, sil: set[tuple[int, int]]) -> bool:
    if (x, y) not in sil:
        return False
    for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        if (x + dx, y + dy) not in sil:
            return True
    return False


def put(p, sil, cells: list[tuple[int, int]], color: tuple[int, int, int]) -> None:
    for x, y in cells:
        if (x, y) in sil:
            p[x, y] = (*color, 255)


def paint_front(sil: set[tuple[int, int]]) -> Image.Image:
    img = Image.new("RGBA", (20, 20), (0, 0, 0, 0))
    p = img.load()

    # Base fill — mid oak
    for x, y in sil:
        p[x, y] = (*T2, 255)

    # 3 planks as solid vertical bands
    for x, y in sil:
        if x <= 6:
            p[x, y] = (*T1, 255)
        elif x <= 12:
            p[x, y] = (*T2, 255)
        else:
            p[x, y] = (*T1, 255)

    # Contiguous ridge down each plank (2px wide — not single dots)
    for y in range(20):
        for x in (2, 3, 9, 10, 16, 17):
            if (x, y) in sil and not edge(x, y, sil):
                p[x, y] = (*T3, 255)

    # Plank seams — solid 1px dark lines full height (inside disk)
    for y in range(20):
        for x in (6, 13):
            if (x, y) in sil:
                p[x, y] = (*T0, 255)

    # Iron reinforcing band — solid 2px tall bar
    for y in (9, 10):
        for x in range(20):
            if (x, y) in sil:
                p[x, y] = (*T0, 255)
    # Band face (slightly raised mid strip on the band itself) —  contiguous block
    for x in range(7, 13):
        if (x, 9) in sil:
            p[x, 9] = (*T1, 255)

    # Central umbo — solid 4x4 boss with clear light→dark bevel
    umbo_map = [
        "....",
        ".33.",
        "3321",
        "2100",
        ".00.",
    ]
    # place umbo centered at (8..11, 7..11)
    tones = {"0": T0, "1": T1, "2": T2, "3": T3, ".": None}
    for dy, row in enumerate(umbo_map):
        for dx, ch in enumerate(row):
            if ch == ".":
                continue
            put(p, sil, [(8 + dx, 7 + dy)], tones[ch])

    # Outer rim — solid dark
    for x, y in sil:
        if edge(x, y, sil):
            p[x, y] = (*T0, 255)

    # Inner rim bevel — solid ring of T1 (no holes)
    for x, y in sil:
        if edge(x, y, sil):
            continue
        if any(edge(x + dx, y + dy, sil) for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1))):
            # preserve umbo / band
            if 8 <= x <= 11 and 7 <= y <= 11:
                continue
            if y in (9, 10):
                continue
            p[x, y] = (*T1, 255)

    # Rivets as 2x2 blocks (head + shadow) — never single pixels
    rivets_2x2 = [
        # N
        (8, 1, T3), (9, 1, T3), (8, 2, T0), (9, 2, T0),
        # S
        (8, 17, T3), (9, 17, T3), (8, 18, T0), (9, 18, T0),
        # W
        (1, 8, T3), (2, 8, T3), (1, 9, T0), (2, 9, T0),
        # E
        (17, 8, T3), (18, 8, T3), (17, 9, T0), (18, 9, T0),
        # band rivets L/R
        (3, 9, T3), (4, 9, T3), (3, 10, T0), (4, 10, T0),
        (15, 9, T3), (16, 9, T3), (15, 10, T0), (16, 10, T0),
    ]
    for x, y, c in rivets_2x2:
        if (x, y) in sil:
            p[x, y] = (*c, 255)

    # Re-assert outer rim dark except rivet heads already placed
    for x, y in sil:
        if edge(x, y, sil) and p[x, y][:3] not in (T3, T0):
            p[x, y] = (*T0, 255)
        elif edge(x, y, sil) and p[x, y][:3] not in (T3,):
            # keep shadows as T0; force non-head rim to T0
            if p[x, y][:3] != T3:
                p[x, y] = (*T0, 255)

    return img


def paint_back(sil: set[tuple[int, int]]) -> Image.Image:
    img = Image.new("RGBA", (20, 20), (0, 0, 0, 0))
    p = img.load()
    for x, y in sil:
        if x <= 6:
            p[x, y] = (*T1, 255)
        elif x <= 12:
            p[x, y] = (*T2, 255)
        else:
            p[x, y] = (*T1, 255)
    for y in range(20):
        for x in (6, 13):
            if (x, y) in sil:
                p[x, y] = (*T0, 255)
    # grip braces — solid bars
    for y in (6, 7, 12, 13):
        for x in range(20):
            if (x, y) in sil:
                p[x, y] = (*T0, 255)
    for x, y in sil:
        if edge(x, y, sil):
            p[x, y] = (*T0, 255)
    return img


def build_sheet(front: Image.Image, back: Image.Image, sil: set[tuple[int, int]]) -> Image.Image:
    sheet = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    sp = sheet.load()
    for i in range(20):
        if (i, 0) in sil:
            sp[1 + i, 0] = (*T0, 255)
            sp[21 + i, 0] = (*T1, 255)
        if (0, i) in sil:
            sp[0, 1 + i] = (*T0, 255)
        if (19, i) in sil:
            sp[21, 1 + i] = (*T2, 255)
    sheet.paste(front, (1, 1), front)
    sheet.paste(back, (22, 1), back)

    def fill(x0, y0, w, h, body):
        for yy in range(y0, y0 + h):
            for xx in range(x0, x0 + w):
                border = xx in (x0, x0 + w - 1) or yy in (y0, y0 + h - 1)
                sp[xx, yy] = (*(T0 if border else body), 255)

    fill(50, 0, 2, 6, T1)
    fill(52, 0, 2, 6, T0)
    fill(44, 6, 6, 6, T1)
    fill(50, 6, 2, 6, T2)
    fill(52, 6, 6, 6, T0)
    fill(58, 6, 2, 6, T1)
    return sheet


def main() -> None:
    OUT_ITEM.mkdir(parents=True, exist_ok=True)
    OUT_ENTITY.mkdir(parents=True, exist_ok=True)
    TMP.mkdir(parents=True, exist_ok=True)

    sil = load_sil()
    front = paint_front(sil)
    back = paint_back(sil)
    sheet = build_sheet(front, back, sil)

    sheet.save(OUT_ITEM / "small_shield_entity.png")
    sheet.save(OUT_ENTITY / "small_wood.png")
    front.save(OUT_ITEM / "small_shield.png")

    front.resize((280, 280), Image.NEAREST).save(TMP / "preview_medieval_front.png")
    sil_img = Image.new("RGBA", (20, 20), (0, 0, 0, 0))
    for x, y in sil:
        sil_img.putpixel((x, y), (190, 190, 190, 255))
    cmp = Image.new("RGBA", (580, 280), (16, 16, 16, 255))
    cmp.paste(sil_img.resize((280, 280), Image.NEAREST), (0, 0))
    cmp.paste(front.resize((280, 280), Image.NEAREST), (300, 0))
    cmp.save(TMP / "preview_medieval_compare.png")

    px = front.load()
    key = {T0: "0", T1: "1", T2: "2", T3: "3"}
    for y in range(20):
        print("".join("." if px[x, y][3] == 0 else key[px[x, y][:3]] for x in range(20)))
    print("ok")


if __name__ == "__main__":
    main()
