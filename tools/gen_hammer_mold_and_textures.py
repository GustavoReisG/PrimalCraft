"""Generate hammer mold assets, molten copper/iron textures, obsidian plate texture."""
from __future__ import annotations

import zipfile
from pathlib import Path
from PIL import Image, ImageEnhance

ROOT = Path(r"C:\Minecraft_Mods\PrimalCraft")
ITEM = ROOT / "src/main/resources/assets/primalcraft/textures/item"
BLOCK = ROOT / "src/main/resources/assets/primalcraft/textures/block"
PATTERNS = ROOT / "src/main/resources/data/primalcraft/knapping_patterns"
JAR = Path(r"C:\Users\Gusta\.gradle\caches\forge_gradle\minecraft_repo\versions\1.20.1\client-extra.jar")

# Same silhouette as item textures (iron/flint_hammer_head) — diagonal mallet head
HEAD = {
    (5, 3), (6, 3),
    (4, 4), (5, 4), (6, 4), (7, 4),
    (3, 5), (4, 5), (5, 5), (6, 5), (7, 5), (8, 5),
    (3, 6), (4, 6), (5, 6), (6, 6), (7, 6), (8, 6),
    (4, 7), (5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (10, 7),
    (5, 8), (6, 8), (7, 8), (8, 8), (9, 8), (10, 8), (11, 8),
    (7, 9), (8, 9), (9, 9), (10, 9), (11, 9), (12, 9),
    (7, 10), (8, 10), (9, 10), (10, 10), (11, 10), (12, 10),
    (8, 11), (9, 11), (10, 11), (11, 11),
    (9, 12), (10, 12),
}


def blank(rgba=(0, 0, 0, 0)) -> Image.Image:
    return Image.new("RGBA", (16, 16), rgba)


def save_mask(path: Path) -> None:
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = im.load()
    for x, y in HEAD:
        px[x, y] = (255, 255, 255, 255)
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)
    print("wrote", path.relative_to(ROOT))


def mold_tex(path: Path, clay: tuple[int, int, int], dark: tuple[int, int, int]) -> None:
    im = blank()
    px = im.load()
    for x, y in HEAD:
        edge = (x, y - 1) not in HEAD or (x, y + 1) not in HEAD or (x - 1, y) not in HEAD or (x + 1, y) not in HEAD
        c = dark if edge else clay
        px[x, y] = (*c, 255)
    im.save(path)
    print("wrote", path.relative_to(ROOT))


def extract_block(name: str, dest: Path) -> None:
    with zipfile.ZipFile(JAR) as z:
        data = z.read(f"assets/minecraft/textures/block/{name}.png")
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_bytes(data)
    # slight contrast so it is clearly a mod copy if needed later
    im = Image.open(dest).convert("RGBA")
    im = ImageEnhance.Contrast(im).enhance(1.05)
    im.save(dest)
    print("copied", name, "->", dest.name)


def obsidian_plate() -> None:
    """Dark purple-black mottled 16x16 plate, based on flint_plate noise if present."""
    src = ITEM / "flint_plate.png"
    out = ITEM / "obsidian_shard.png"
    if src.exists():
        im = Image.open(src).convert("RGBA")
        px = im.load()
        for y in range(16):
            for x in range(16):
                r, g, b, a = px[x, y]
                if a < 16:
                    continue
                # push toward deep purple-black
                nr = max(8, min(48, int(r * 0.25 + 8)))
                ng = max(4, min(28, int(g * 0.12 + 4)))
                nb = max(16, min(64, int(b * 0.35 + 20)))
                px[x, y] = (nr, ng, nb, 255)
        im.save(out)
    else:
        im = blank()
        px = im.load()
        for y in range(16):
            for x in range(16):
                v = ((x * 7 + y * 13) ^ (x * y)) & 31
                px[x, y] = (12 + v // 2, 6 + v // 3, 24 + v, 255)
        im.save(out)
    print("wrote", out.relative_to(ROOT))


def main() -> None:
    save_mask(PATTERNS / "flint_hammer_head.png")
    mold_tex(ITEM / "clay_mold_hammer_head.png", (158, 164, 176), (110, 116, 128))
    mold_tex(ITEM / "fired_clay_mold_hammer_head.png", (152, 94, 67), (110, 60, 40))
    BLOCK.mkdir(parents=True, exist_ok=True)
    extract_block("copper_block", BLOCK / "molten_copper.png")
    extract_block("copper_ore", BLOCK / "ore_copper.png")
    extract_block("iron_block", BLOCK / "molten_iron.png")
    extract_block("iron_ore", BLOCK / "ore_iron.png")
    obsidian_plate()
    print("done")


if __name__ == "__main__":
    main()
