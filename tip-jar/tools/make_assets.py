"""Generates the Tip Jar textures, models and blockstate."""
import json, os, random
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "tipjar")
TEX = os.path.join(ROOT, "textures", "block")
MOD = os.path.join(ROOT, "models", "block")

CLEAR = (0, 0, 0, 0)
GLASS = (220, 240, 250, 255)
GLASS_SHADE = (170, 205, 225, 255)
SHINE = (255, 255, 255, 255)
PAPER = (240, 222, 170, 255)
PAPER_DARK = (205, 180, 120, 255)
EMERALD = (23, 221, 98, 255)
EMERALD_DARK = (10, 140, 60, 255)
EMERALD_LIGHT = (160, 255, 190, 255)
GOLD = (252, 219, 76, 255)
GOLD_DARK = (214, 160, 32, 255)
GOLD_LIGHT = (255, 245, 170, 255)
CORK = (163, 116, 70, 255)
CORK_DARK = (120, 82, 46, 255)
CORK_LIGHT = (190, 145, 95, 255)

def px(img, pts, col):
    for p in pts:
        img.putpixel(p, col)

# --- jar side: drawn in the region x 4..11, y 6..15 (the face is 8 wide, 10 tall)
side = Image.new("RGBA", (16, 16), CLEAR)
for y in range(6, 16):
    px(side, [(4, y), (11, y)], GLASS_SHADE)          # side edges
px(side, [(x, 6) for x in range(4, 12)], GLASS)        # rim at the top
px(side, [(x, 15) for x in range(4, 12)], GLASS_SHADE) # base
px(side, [(5, 11), (5, 12), (6, 11)], SHINE)           # highlight
px(side, [(5, 14)], GLASS)
# paper label with an emerald on it, rows 7..10
for y in range(7, 11):
    for x in range(4, 12):
        side.putpixel((x, y), PAPER)
px(side, [(x, 10) for x in range(4, 12)], PAPER_DARK)
px(side, [(7, 7), (8, 7)], EMERALD_LIGHT)
px(side, [(6, 8), (7, 8), (8, 8), (9, 8)], EMERALD)
px(side, [(7, 9), (8, 9)], EMERALD_DARK)
side.save(os.path.join(TEX, "jar_side.png"))

# --- jar top shoulder and bottom: region x 4..11, y 4..11, an outlined ring
ring = Image.new("RGBA", (16, 16), CLEAR)
for i in range(4, 12):
    px(ring, [(i, 4), (i, 11), (4, i), (11, i)], GLASS_SHADE)
px(ring, [(5, 5), (6, 5), (5, 6)], SHINE)
ring.save(os.path.join(TEX, "jar_ring.png"))

# --- lid (cork)
lid = Image.new("RGBA", (16, 16), CORK)
rnd = random.Random(7)
for y in range(16):
    for x in range(16):
        r = rnd.random()
        if r < 0.18:
            lid.putpixel((x, y), CORK_DARK)
        elif r < 0.30:
            lid.putpixel((x, y), CORK_LIGHT)
for x in range(16):
    lid.putpixel((x, 1), CORK_DARK)
lid.save(os.path.join(TEX, "jar_lid.png"))

# --- tips inside: gold coins and emeralds
coins = Image.new("RGBA", (16, 16), GOLD_DARK)
rnd = random.Random(3)
for _ in range(40):
    x, y = rnd.randrange(15), rnd.randrange(15)
    if rnd.random() < 0.3:
        px(coins, [(x, y), (x + 1, y)], EMERALD)
        px(coins, [(x, y + 1)], EMERALD_DARK)
        px(coins, [(x + 1, y + 1)], EMERALD_LIGHT)
    else:
        px(coins, [(x, y), (x + 1, y)], GOLD)
        px(coins, [(x, y + 1), (x + 1, y + 1)], GOLD if rnd.random() < .5 else GOLD_LIGHT)
coins.save(os.path.join(TEX, "jar_tips.png"))

def dump(path, obj):
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")

SIDES = ("north", "south", "east", "west")
jar = [
    {   # glass body
        "from": [4, 0, 4], "to": [12, 10, 12],
        "faces": {
            **{d: {"texture": "#side", "uv": [4, 6, 12, 16]} for d in SIDES},
            "up": {"texture": "#ring", "uv": [4, 4, 12, 12]},
            "down": {"texture": "#ring", "uv": [4, 4, 12, 12], "cullface": "down"},
        },
    },
    {   # cork lid
        "from": [5, 10, 5], "to": [11, 12, 11],
        "faces": {
            **{d: {"texture": "#lid", "uv": [5, 0, 11, 2]} for d in SIDES},
            "up": {"texture": "#lid", "uv": [5, 5, 11, 11]},
            "down": {"texture": "#lid", "uv": [5, 5, 11, 11]},
        },
    },
]
textures = {
    "particle": "tipjar:block/jar_side",
    "side": "tipjar:block/jar_side",
    "ring": "tipjar:block/jar_ring",
    "lid": "tipjar:block/jar_lid",
    "tips": "tipjar:block/jar_tips",
}
HEIGHTS = {0: None, 1: 2, 2: 4.5, 3: 9}
for fill, h in HEIGHTS.items():
    elements = list(jar)
    if h:
        elements.insert(0, {
            "from": [4.5, 0.5, 4.5], "to": [11.5, h, 11.5],
            "faces": {
                **{d: {"texture": "#tips", "uv": [0, 16 - h + 0.5, 7, 16]} for d in SIDES},
                "up": {"texture": "#tips", "uv": [0, 0, 7, 7]},
            },
        })
    dump(os.path.join(MOD, f"tip_jar_{fill}.json"), {
        "parent": "minecraft:block/block",
        "textures": textures,
        "elements": elements,
    })

dump(os.path.join(ROOT, "blockstates", "tip_jar.json"),
     {"variants": {f"fill={f}": {"model": f"tipjar:block/tip_jar_{f}"} for f in HEIGHTS}})
dump(os.path.join(ROOT, "items", "tip_jar.json"),
     {"model": {"type": "minecraft:model", "model": "tipjar:block/tip_jar_2"}})
print("assets generated")
