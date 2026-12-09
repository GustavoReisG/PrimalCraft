"""Rebuild the 8 round shields from the reference sheet as clean 20x20 pixel art.

The reference is not real pixel art (its "pixels" vary from 12 to 24 px), so a plain
resize always smears it. Instead each shield is rebuilt by structure:

    ring 0 / ring 1  -> rim      (sampled along the source rim, by angle)
    ring 2           -> groove   (dark ring between rim and face)
    inside           -> face     (planks / facets, sampled from the source face)
    centre           -> umbo     (same clean boss on every shield)

Colours are snapped to a small palette extracted from each shield, so there is no
blur and no in-between tones. Output only goes to tmp_shield and Downloads.
"""
from __future__ import annotations

import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
TMP = ROOT / "tmp_shield" / "round_extract"
SRC = TMP / "source_sheet.png"
DOWNLOADS = Path.home() / "Downloads" / "EscudosRedondos"

# Shield bounding boxes on the 1536x1024 sheet (x0, y0, x1, y1), outline included.
SHIELDS = {
    "madeira": (23, 96, 370, 467),
    "cobre": (406, 96, 751, 468),
    "ferro": (787, 96, 1132, 468),
    "ouro": (1167, 96, 1512, 468),
    "diamante": (23, 603, 370, 976),
    "ametista": (406, 603, 751, 976),
    "obsidiana": (787, 603, 1132, 976),
    "netherite": (1167, 603, 1512, 976),
}

# Silhouette of the Blockbench model plate (316 px), as row widths.
ROW_WIDTHS = [6, 10, 14, 16, 16, 18, 18, 20, 20, 20, 20, 20, 20, 18, 18, 16, 16, 14, 10, 6]
SIZE = 20
C = SIZE / 2.0  # continuous centre

# Source bands, as a fraction of the shield radius (measured on the sheet).
FACE_F = 0.69          # face ends here
GROOVE_F = (0.70, 0.78)
RIM_IN_F = (0.80, 0.89)
RIM_OUT_F = (0.88, 0.95)
FACE_R = 7.25          # target face radius in px that maps onto FACE_F

PALETTE_SIZE = 7

# Umbo (boss) template, 4x4 centred. Digits index UMBO_RAMP.
UMBO = [
    ".32.",
    "2421",
    "1210",
    ".10.",
]
UMBO_RAMP = [(47, 47, 51), (74, 74, 79), (104, 104, 109), (150, 150, 155), (200, 200, 204)]


def silhouette() -> np.ndarray:
    sil = np.zeros((SIZE, SIZE), dtype=bool)
    for y, w in enumerate(ROW_WIDTHS):
        x0 = (SIZE - w) // 2
        sil[y, x0 : x0 + w] = True
    return sil


def ring_depth(sil: np.ndarray) -> np.ndarray:
    """Depth of each pixel from the outside (0 = edge), 8-neighbour erosion."""
    depth = np.full(sil.shape, -1, dtype=int)
    cur = sil.copy()
    d = 0
    while cur.any():
        padded = np.pad(cur, 1, constant_values=False)
        inner = np.ones_like(cur)
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                inner &= padded[1 + dy : 1 + dy + SIZE, 1 + dx : 1 + dx + SIZE]
        depth[cur & ~inner] = d
        cur = inner
        d += 1
    return depth


def lum(c) -> float:
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def kmeans_palette(pixels: np.ndarray, k: int) -> np.ndarray:
    """Deterministic k-means; centres start on luminance quantiles."""
    pixels = pixels.astype(float)
    order = np.argsort(pixels @ np.array([0.299, 0.587, 0.114]))
    centres = pixels[order[((np.arange(k) + 0.5) / k * len(order)).astype(int)]].copy()
    for _ in range(25):
        dist = ((pixels[:, None, :] - centres[None, :, :]) ** 2).sum(axis=2)
        label = dist.argmin(axis=1)
        for i in range(k):
            members = pixels[label == i]
            if len(members):
                centres[i] = members.mean(axis=0)
    centres = centres[np.argsort(centres @ np.array([0.299, 0.587, 0.114]))]
    return np.round(centres).astype(int)


def vote(samples: np.ndarray, palette: np.ndarray) -> int:
    """Index of the palette colour most of the samples snap to."""
    dist = ((samples[:, None, :].astype(float) - palette[None, :, :]) ** 2).sum(axis=2)
    return int(np.bincount(dist.argmin(axis=1), minlength=len(palette)).argmax())


class Source:
    def __init__(self, sheet: np.ndarray, box: tuple[int, int, int, int]):
        x0, y0, x1, y1 = box
        self.sheet = sheet
        self.cx, self.cy = (x0 + x1) / 2.0, (y0 + y1) / 2.0
        self.rx, self.ry = (x1 - x0 + 1) / 2.0, (y1 - y0 + 1) / 2.0

    def at(self, fx: float, fy: float) -> np.ndarray:
        """Pixel at normalised shield coords (-1..1)."""
        x = int(round(self.cx + fx * self.rx))
        y = int(round(self.cy + fy * self.ry))
        return self.sheet[y, x]

    def patch(self, fx: float, fy: float, half: float) -> np.ndarray:
        """Square patch around normalised coords; half is in normalised units."""
        xa = int(round(self.cx + (fx - half) * self.rx))
        xb = int(round(self.cx + (fx + half) * self.rx))
        ya = int(round(self.cy + (fy - half) * self.ry))
        yb = int(round(self.cy + (fy + half) * self.ry))
        return self.sheet[ya : yb + 1, xa : xb + 1].reshape(-1, 3)

    def arc(self, angle: float, half_angle: float, f0: float, f1: float) -> np.ndarray:
        """Samples on an arc band (angle in radians, f = fraction of radius)."""
        out = []
        for a in np.linspace(angle - half_angle, angle + half_angle, 9):
            for f in np.linspace(f0, f1, 7):
                out.append(self.at(f * math.cos(a), f * math.sin(a)))
        return np.array(out)

    def body_pixels(self) -> np.ndarray:
        """All pixels inside the rim, umbo excluded, for the palette."""
        out = []
        for fy in np.linspace(-0.95, 0.95, 120):
            for fx in np.linspace(-0.95, 0.95, 120):
                r = math.hypot(fx, fy)
                if r > 0.93 or (abs(fx) < 0.32 and abs(fy) < 0.27):
                    continue
                out.append(self.at(fx, fy))
        return np.array(out)


def rebuild(src: Source, sil: np.ndarray, depth: np.ndarray) -> tuple[Image.Image, np.ndarray]:
    palette = kmeans_palette(src.body_pixels(), PALETTE_SIZE)
    idx = np.full((SIZE, SIZE), -1, dtype=int)

    for y in range(SIZE):
        for x in range(SIZE):
            if not sil[y, x]:
                continue
            dx, dy = x + 0.5 - C, y + 0.5 - C
            rho = math.hypot(dx, dy)
            d = depth[y, x]
            if d <= 2:
                band = (RIM_OUT_F, RIM_IN_F, GROOVE_F)[d]
                angle = math.atan2(dy, dx)
                samples = src.arc(angle, 0.55 / max(rho, 1.0), *band)
            else:
                k = FACE_F / FACE_R
                samples = src.patch(dx * k, dy * k, 0.30 * k)
            idx[y, x] = vote(samples, palette)

    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    px = img.load()
    for y in range(SIZE):
        for x in range(SIZE):
            if idx[y, x] >= 0:
                px[x, y] = (*map(int, palette[idx[y, x]]), 255)
    return img, palette


def draw_umbo(img: Image.Image) -> None:
    px = img.load()
    x0 = y0 = SIZE // 2 - 2
    for dy, row in enumerate(UMBO):
        for dx, ch in enumerate(row):
            if ch != ".":
                px[x0 + dx, y0 + dy] = (*UMBO_RAMP[int(ch)], 255)


def contact_sheet(faces: dict[str, Image.Image], scale: int = 12) -> Image.Image:
    cell = SIZE * scale + 16
    sheet = Image.new("RGBA", (4 * cell, 2 * cell), (28, 27, 31, 255))
    for i, face in enumerate(faces.values()):
        big = face.resize((SIZE * scale, SIZE * scale), Image.NEAREST)
        sheet.paste(big, ((i % 4) * cell + 8, (i // 4) * cell + 8), big)
    return sheet


def main() -> None:
    save_downloads = "--save" in sys.argv
    sheet = np.array(Image.open(SRC).convert("RGB")).astype(int)
    sil = silhouette()
    depth = ring_depth(sil)

    faces: dict[str, Image.Image] = {}
    for name, box in SHIELDS.items():
        face, palette = rebuild(Source(sheet, box), sil, depth)
        draw_umbo(face)
        faces[name] = face
        face.save(TMP / f"{name}_20.png")
        print(name.ljust(10), " ".join("#%02x%02x%02x" % tuple(c) for c in palette))

    contact_sheet(faces).save(TMP / "_all_20_preview.png")

    if save_downloads:
        DOWNLOADS.mkdir(parents=True, exist_ok=True)
        for name, face in faces.items():
            face.save(DOWNLOADS / f"{name}.png")
        contact_sheet(faces, scale=10).save(DOWNLOADS / "_preview.png")
        print("saved to", DOWNLOADS)


if __name__ == "__main__":
    main()
