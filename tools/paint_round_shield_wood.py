"""Rebuild madeira 20x20 from the hi-res wood model + user's line-art silhouette/umbo."""
from __future__ import annotations

import math
from collections import Counter
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
TMP = ROOT / "tmp_shield"
DL = Path.home() / "Downloads" / "EscudosRedondos"
MODEL = Path(r"C:\Users\Gusta\AppData\Local\Temp\ai-chat-attachment-14174587721195937854.png")
BASE = TMP / "user_base_20.png"
SIZE = 20

PAL = [
    (32, 20, 8),
    (58, 36, 16),
    (88, 56, 24),
    (118, 76, 32),
    (154, 99, 41),   # #9A6329
    (178, 118, 52),
    (204, 142, 68),
]


def lum(c) -> float:
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def load_base(path: Path):
    im = Image.open(path).convert("RGBA")
    px = im.load()
    sil, umbo = set(), {}
    keep = {(255, 255, 255), (109, 69, 31), (54, 35, 17)}
    for y in range(SIZE):
        for x in range(SIZE):
            r, g, b, a = px[x, y]
            if a < 10:
                continue
            sil.add((x, y))
            if (r, g, b) not in keep:
                umbo[(x, y)] = (r, g, b)
    return sil, umbo


def circle_crop(src: np.ndarray) -> Image.Image:
    bg = src[0, 0].astype(int)
    dist = np.abs(src.astype(int) - bg).sum(axis=2)
    ys, xs = np.where(dist > 55)
    cx, cy = float(xs.mean()), float(ys.mean())
    rad = float(np.percentile(np.sqrt((xs - cx) ** 2 + (ys - cy) ** 2), 98.5))
    r = int(math.ceil(rad)) + 1
    x0 = max(0, int(round(cx)) - r)
    y0 = max(0, int(round(cy)) - r)
    x1 = min(src.shape[1], x0 + 2 * r + 1)
    y1 = min(src.shape[0], y0 + 2 * r + 1)
    crop = src[y0:y1, x0:x1]
    h, w = crop.shape[:2]
    yy, xx = np.mgrid[0:h, 0:w]
    ccx, ccy = (w - 1) / 2.0, (h - 1) / 2.0
    keep = ((xx - ccx) ** 2 + (yy - ccy) ** 2 <= (rad + 0.5) ** 2) & (
        np.abs(crop.astype(int) - bg).sum(axis=2) > 40
    )
    out = np.zeros((h, w, 4), dtype=np.uint8)
    out[:, :, :3] = crop
    out[:, :, 3] = np.where(keep, 255, 0)
    return Image.fromarray(out)


def main() -> None:
    TMP.mkdir(parents=True, exist_ok=True)
    DL.mkdir(parents=True, exist_ok=True)

    src = np.array(Image.open(MODEL).convert("RGB"))
    circled = circle_crop(src)
    circled.save(TMP / "model_wood_circled.png")

    sil, umbo = load_base(BASE)
    sp = np.array(circled.resize((SIZE, SIZE), Image.Resampling.BOX).convert("RGBA"))
    sp[:, :, 3] = np.where(sp[:, :, 3] >= 90, 255, 0)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x, y) not in sil:
                sp[y, x, 3] = 0

    opaque = [(x, y) for y in range(SIZE) for x in range(SIZE) if sp[y, x, 3] == 255]
    for y in range(SIZE):
        for x in range(SIZE):
            if (x, y) in sil and sp[y, x, 3] == 0 and opaque:
                ox, oy = min(opaque, key=lambda p: (p[0] - x) ** 2 + (p[1] - y) ** 2)
                sp[y, x] = sp[oy, ox]

    for (x, y), c in umbo.items():
        if (x, y) in sil:
            sp[y, x, :3] = c
            sp[y, x, 3] = 255

    wood_l = [
        lum(sp[y, x, :3])
        for y in range(SIZE)
        for x in range(SIZE)
        if sp[y, x, 3] and (x, y) not in umbo
    ]
    lo, hi = float(np.percentile(wood_l, 5)), float(np.percentile(wood_l, 95))

    def snap(c):
        t = (lum(c) - lo) / max(1.0, hi - lo)
        t = max(0.0, min(1.0, t))
        return PAL[int(round(t * (len(PAL) - 1)))]

    face = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    fp = face.load()
    for y in range(SIZE):
        for x in range(SIZE):
            if sp[y, x, 3] == 0:
                continue
            if (x, y) in umbo:
                fp[x, y] = (*umbo[(x, y)], 255)
            else:
                fp[x, y] = (*snap(sp[y, x, :3]), 255)

    raw = Image.fromarray(sp)
    face.save(TMP / "madeira_from_model_20.png")
    face.resize((400, 400), Image.NEAREST).save(TMP / "madeira_from_model_20_preview.png")
    face.save(DL / "madeira.png")
    face.resize((320, 320), Image.NEAREST).save(DL / "_madeira.png")
    raw.save(DL / "madeira_raw_box.png")
    raw.resize((320, 320), Image.NEAREST).save(DL / "_madeira_raw_box.png")

    panel = Image.new("RGBA", (1260, 420), (30, 30, 34, 255))
    panel.paste(circled.resize((400, 400), Image.NEAREST), (10, 10))
    panel.paste(raw.resize((400, 400), Image.NEAREST), (430, 10))
    panel.paste(face.resize((400, 400), Image.NEAREST), (850, 10))
    panel.save(TMP / "preview_model_rebuild.png")
    panel.save(DL / "_preview_madeira.png")

    for c, n in Counter(
        fp[x, y][:3] for y in range(SIZE) for x in range(SIZE) if fp[x, y][3]
    ).most_common():
        print(f"{n:3d} #{c[0]:02X}{c[1]:02X}{c[2]:02X}")
    print("saved", DL / "madeira.png")


if __name__ == "__main__":
    main()
