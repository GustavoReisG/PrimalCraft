# PrimalCraft

A stone-age to netherite progression overhaul for **Minecraft 1.20.1 (Forge)**.

No crafting table tools. You start with flint and pebbles off the ground, knap your first parts by hand, fire clay pots in a stone oven, cast copper, and work your way up to gem-cut and netherite gear — every tool built from parts on a workbench.

| | |
|---|---|
| Minecraft | 1.20.1 |
| Loader | Forge 47.4+ |
| Optional | [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) (all custom processes have recipe pages) |
| Side | Client + Server |

---

## The Book

Craft the **Primal Survival Guide** (`Book + Flint`). It walks through the whole progression with build patterns and screenshots. This page is a reference; the book is the tutorial.

| Topic | Book page |
|---|---|
| Ground scavenging | 2 |
| Improvised Work Station | 3 |
| Chisel, knapping, knife | 4 – 6 |
| Fiber & flint tools | 7 – 9 |
| Potter's Bench | 10 |
| Casting pots & molds | 11 – 12 |
| Primitive Oven | 13 |
| Copper age & casting | 14 – 15 |
| Hammers & fine dust | 16 |
| Work Station | 17 |
| Iron tools | 18 |
| Smelting Furnace | 19 |
| Gem Cutter | 20 |
| Obsidian / Netherite | 21 – 22 |
| Area Mining Rune | 23 |
| Armor / Shields | 24 – 25 |
| Bows, Crossbows, Tridents | 26 – 27 |

---

## Progression

```
Flint & pebbles ─► Improvised Work Station ─► Flint tools
        │
        ├─► Potter's Bench ─► clay pots & molds ─► Primitive Oven (firing)
        │
        └─► Copper casting ─► Copper hammer ─► Work Station ─► Iron
                                                     │
                     Gem Cutter (amethyst, diamond) ◄┤
                     Obsidian knapping              ◄┤
                     Netherite (smithing upgrade)   ◄┘
```

### Materials

| Tier | How parts are made | Station | Finisher |
|---|---|---|---|
| Flint | Knapping a flint plate with a chisel | Improvised WS | Natural fiber / string |
| Copper | Casting | Improvised WS | Natural fiber / string |
| Gold | Casting (hammer, knife, chisel, shears, plates, limbs) | Work Station | Copper hammer+ |
| Iron | Casting | Work Station | Copper hammer+ |
| Amethyst | Gem Cutter | Work Station | Iron hammer+ |
| Obsidian | Knapping (amethyst chisel or better) | Work Station | Amethyst hammer+ |
| Diamond | Gem Cutter | Work Station | Obsidian hammer+ |
| Netherite | Diamond part + Smithing Table upgrade | Work Station | Diamond hammer+ |

Vanilla tool and armor recipes are disabled. Vanilla iron/gold/diamond/netherite items are still the result — they are just assembled differently.

### Tool parts

`Pickaxe Head` · `Axe Head` · `Shovel Head` · `Hoe Head` · `Hammer Head` · `Chisel Head` · `Knife Blade` · `Longblade` · `Sword Support` · `Armor Plate` · `Bow Limb`

| Tool | Parts |
|---|---|
| Pickaxe / Axe / Shovel / Hoe / Hammer | Stick + head |
| Knife | Small stick + blade |
| Chisel | Small stick + chisel head (flint: small stick + flint) |
| Sword | Small stick + longblade + sword support |
| Shears | 2 blades |

---

## Stations

| Station | How to get it | Used for |
|---|---|---|
| **Improvised Work Station** | 4×4×1 layer of small stones on the ground | Flint & copper assembly, knapping, molds, casting |
| **Potter's Bench** | Small-stone build (book p.10) | Carving clay pots, cutting mold plates |
| **Primitive Oven** | Small-stone build (book p.13) | Firing clay, melting ore in pots |
| **Work Station** | 3 smooth stone slabs + 4 matching logs (any wood, keeps the wood type) | Everything the IWS does + hammer assembly, armor, shields, ranged |
| **Smelting Furnace** | Stones + copper block + iron ingot | Faster melting, holds more fuel |
| **Gem Cutter** | Stones + diamond + iron ingot | Cutting amethyst & diamond into parts |

---

## Processes

### Knapping
1. Right-click flint on an Improvised Work Station with a small stone → flint plate.
2. Hold a chisel, sneak + scroll to pick the part template.
3. Right-click to chip pixels until the shape matches.

Obsidian plates (hammer an obsidian block) work the same way but need an **amethyst chisel or better**.

### Pottery
1. Place a clay block on the Potter's Bench (or Work Station).
2. **Chisel** — carve the outside; sneak + right-click carves the inside. Matches: tiny / small / medium / large jar, bucket.
3. **Natural fiber / string** — cut a blank mold plate.
4. Blank mold on a work station + right-click with any tool part → mold for that part.

### Firing
Place unfired clay on top of a **Primitive Oven**, load charcoal, light it with flint and steel (or small stone + flint in each hand). Burns for ~5 minutes.

### Casting
1. Put a fired jar on a lit oven, add raw copper / iron / gold. 250 mB per ore.
2. Pick up the jar with **tongs** (wooden: up to small jar, iron: any jar).
3. Right-click a fired mold on a work station. **500 mB per part** (2 ores).

### Hammer crushing
Mining with a hammer crushes blocks one step down and gives a 50% chance of an extra ore drop.

```
Deepslate ─► Cobblestone ─► Gravel ─► Sand ─► Fine Dust
Obsidian  ─► Obsidian Plate
```

Fine dust + water (crafting, or drop it in water) → clay ball.

### Assembly
Place the parts on the station, then right-click with the finisher (fiber, string or a hammer of the required tier).

---

## Gear

### Armor
Leather piece + armor plates of one material on the Work Station, attached one by one with a hammer.

| Piece | Plates |
|---|---|
| Helmet | 5 |
| Chestplate | 8 |
| Leggings | 7 |
| Boots | 4 |

### Shields
Wooden base + **6 armor plates**. The base decides the size.

| Base | Result | Raise speed | Integrity |
|---|---|---|---|
| Vanilla Shield | Large shield | Slow | High |
| Small Shield (`4 planks + iron ingot`) | Small shield | Fast | Low |

Integrity is a fraction of max health; once depleted the shield locks.

### Bows & Crossbows
Vanilla bow or crossbow + 1 bow limb of a material. Higher tiers add flat damage. The same limb upgrades either weapon.

### Tridents
Vanilla trident + 3 knife blades of a material. Higher tiers deal more melee and thrown damage.
**Surge** enchantment: launches you forward while airborne, like Riptide without rain.

### Area Mining Rune
Netherite-tier upgrade applied on a Smithing Table (rune + tool + matching netherite part). Gives 3×3 mining, or improved sweep on swords. Sneak to mine a single block.

---

## Other changes

- Flint, small stones and sticks generate on the ground.
- Breaking grass with a knife drops **natural fiber**.
- Logs next to fire char away and drop **charcoal**.
- Vanilla shears are replaced by the mod's iron shears.
- Fired clay buckets carry water and can catch fish, axolotls and tadpoles.

---

## JEI

Every custom process has its own category: Improvised Work Station, Work Station, Knapping, Pottery, Firing, Mold Casting, Hammer Crushing and Gem Cutter. The Work Station crafting recipe cycles through every log type.

---

## License

All Rights Reserved.
