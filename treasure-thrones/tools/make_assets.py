"""Generates textures, block models, blockstates and item models for Treasure Thrones."""
import json, os, random
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "treasurethrones")
TEX = os.path.join(ROOT, "textures", "block")
ITEMTEX = os.path.join(ROOT, "textures", "item")
MOD = os.path.join(ROOT, "models", "block")

def rgba(h, a=255):
    h = h.lstrip("#"); return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)
CLEAR = (0, 0, 0, 0)
def save(img, name, folder=TEX): img.save(os.path.join(folder, name + ".png"))
def fill(c): return Image.new("RGBA", (16, 16), rgba(c))

def speckle(base, cols, p, seed):
    img = fill(base); r = random.Random(seed)
    for y in range(16):
        for x in range(16):
            if r.random() < p: img.putpixel((x, y), rgba(r.choice(cols)))
    return img

def tiles(base, light, dark, seed):
    """Stone tiles with bevelled edges every 8 pixels."""
    img = speckle(base, [light, dark], 0.15, seed)
    for i in range(16):
        for j in (0, 8):
            img.putpixel((i, j), rgba(light)); img.putpixel((j, i), rgba(light))
            img.putpixel((i, j + 7), rgba(dark)); img.putpixel((j + 7, i), rgba(dark))
    return img

def velvet(base, light, dark, button):
    """Tufted velvet: diamond quilting with buttons."""
    img = speckle(base, [light], 0.12, 5)
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 == 0 or (x - y) % 8 == 0: img.putpixel((x, y), rgba(dark))
    for (x, y) in [(4, 0), (12, 0), (0, 4), (8, 4), (4, 8), (12, 8), (0, 12), (8, 12)]:
        img.putpixel((x, y), rgba(button))
    return img

def metal(base, light, dark):
    img = fill(base)
    for i in range(16):
        img.putpixel((i, 0), rgba(light)); img.putpixel((0, i), rgba(light))
        img.putpixel((i, 15), rgba(dark)); img.putpixel((15, i), rgba(dark))
    for i in range(2, 7): img.putpixel((i, i - 1), rgba(light))
    return img

def gem(base, light, dark):
    img = fill(base)
    for y in range(16):
        for x in range(16):
            if x + y < 10: img.putpixel((x, y), rgba(light))
            elif x + y > 22: img.putpixel((x, y), rgba(dark))
    return img

# Emerald throne
save(tiles("2f3036", "4a4b54", "1d1e22", 1), "throne_deepslate")
save(velvet("1f8a4c", "2fb062", "125c32", "f3cf4a"), "velvet_emerald")
save(metal("f1c232", "fff1a0", "b8860b"), "trim_gold")
save(gem("17dd62", "a0ffc0", "0a8c3c"), "gem_emerald")
# Frost throne
save(tiles("dfeef8", "ffffff", "a9cbe0", 2), "throne_frost")
save(velvet("244f9e", "3a6cc8", "16326a", "e8f4ff"), "velvet_frost")
save(metal("c8d3dc", "ffffff", "8696a3"), "trim_silver")
save(gem("62e6f0", "e0ffff", "2aa0b0"), "gem_diamond")
# Crown cushion (royal purple)
save(velvet("6b2d8f", "8a45b0", "461b5e", "f3cf4a"), "velvet_purple")

def heap(base, cols, seed):
    """A heap of coins or gems, seen from above and the sides."""
    img = fill(base); r = random.Random(seed)
    for _ in range(70):
        x, y = r.randrange(15), r.randrange(15)
        c1, c2 = r.choice(cols)
        img.putpixel((x, y), rgba(c1)); img.putpixel((x + 1, y), rgba(c1))
        img.putpixel((x, y + 1), rgba(c2)); img.putpixel((x + 1, y + 1), rgba(c2))
    return img
save(heap("c99212", [("ffe066", "f1c232"), ("fff4b0", "e0a820"), ("f1c232", "b8860b")], 11), "heap_gold")
save(heap("13924a", [("17dd62", "0a8c3c"), ("a0ffc0", "17dd62"), ("ffe066", "c99212")], 12), "heap_emerald")
save(heap("2a8fa0", [("62e6f0", "2aa0b0"), ("e0ffff", "62e6f0"), ("ffffff", "a0f0ff")], 13), "heap_diamond")

bar = fill("f1c232")
for x in range(16):
    bar.putpixel((x, 0), rgba("fff1a0")); bar.putpixel((x, 1), rgba("ffe066"))
    bar.putpixel((x, 15), rgba("b8860b"))
for x in range(3, 13, 3): bar.putpixel((x, 7), rgba("d9a520")); bar.putpixel((x, 8), rgba("d9a520"))
save(bar, "gold_bar")

# Treasure urn: deep teal ceramic with a gold band
urn = speckle("1b5e63", ["237a80", "144a4e"], 0.2, 21)
for x in range(16):
    for y in (5, 6):
        urn.putpixel((x, y), rgba("f1c232" if y == 5 else "b8860b"))
    if x % 4 == 1: urn.putpixel((x, 3), rgba("f1c232")); urn.putpixel((x, 8), rgba("f1c232"))
save(urn, "urn")

# Crown band: gold with red, blue and green jewels
crown = metal("f1c232", "fff1a0", "b8860b")
for i, c in enumerate(["e0242c", "3b7dd8", "17dd62", "e0242c"]):
    x = 1 + i * 4
    for dx in (0, 1):
        for dy in (1, 2): crown.putpixel((x + dx, dy), rgba(c))
save(crown, "crown_band")


# --- poor shack textures
def old_wood():
    img = speckle("7a6a55", ["6a5a46", "8a7a64", "5c4d3b"], 0.35, 31)
    for y in (4, 9, 14):
        for x in range(16): img.putpixel((x, y), rgba("4a3d2e"))   # plank gaps
    for (x, y) in [(3, 1), (4, 2), (5, 2), (10, 6), (11, 7), (6, 11), (7, 12)]:
        img.putpixel((x, y), rgba("3a2f23"))                        # cracks
    return img
save(old_wood(), "old_wood")
copper = fill("c46a3a")
for i in range(16):
    copper.putpixel((i, 0), rgba("e8915e")); copper.putpixel((i, 15), rgba("8a4423"))
for (x, y) in [(5, 6), (6, 6), (9, 9), (10, 9)]: copper.putpixel((x, y), rgba("4f9a7c"))  # tarnish
save(copper, "copper_coin")
tin = speckle("9aa0a6", ["b6bcc2", "7e848a"], 0.3, 33)
for x in range(16):
    tin.putpixel((x, 2), rgba("6b7076")); tin.putpixel((x, 12), rgba("6b7076"))
for (x, y) in [(4, 6), (5, 7), (11, 5)]: tin.putpixel((x, y), rgba("8a5a3a"))           # rust
save(tin, "tin_can")
tin_in = fill("4a4e52")
save(tin_in, "tin_can_inside")

# Scene kit item icons: a scroll with a throne drawn on it
def kit(accent, accent2, name):
    img = Image.new("RGBA", (16, 16), CLEAR)
    for y in range(2, 14):
        for x in range(3, 13): img.putpixel((x, y), rgba("f2e6c4"))
    for x in range(2, 14):
        img.putpixel((x, 1), rgba("b08a50")); img.putpixel((x, 2), rgba("d6b98a"))
        img.putpixel((x, 14), rgba("b08a50")); img.putpixel((x, 13), rgba("d6b98a"))
    # throne
    for y in range(4, 12):
        for x in range(6, 10): img.putpixel((x, y), rgba(accent))
    for x in range(5, 11): img.putpixel((x, 9), rgba(accent2)); img.putpixel((x, 10), rgba(accent2))
    img.putpixel((7, 4), rgba("f1c232")); img.putpixel((8, 4), rgba("f1c232"))
    save(img, name, ITEMTEX)
kit("1f8a4c", "2f3036", "emerald_vault_kit")
kit("7a6a55", "5c4d3b", "poor_shack_kit")

# ---------------------------------------------------------------- models
def dump(path, obj):
    with open(path, "w") as f: json.dump(obj, f, indent=2); f.write("\n")

ALL = ("north", "south", "east", "west", "up", "down")
def box(fr, to, tex, faces=ALL, glow=0):
    (x1, y1, z1), (x2, y2, z2) = fr, to
    size = {"north": (x1, 16 - y2 % 16 if y2 <= 16 else 0, x2, None), }
    out = {"from": list(fr), "to": list(to), "faces": {}}
    for f in faces:
        if f in ("north", "south"):   w, h = x2 - x1, y2 - y1
        elif f in ("east", "west"):   w, h = z2 - z1, y2 - y1
        else:                         w, h = x2 - x1, z2 - z1
        # tile the texture from its top-left corner; long faces just repeat it
        out["faces"][f] = {"texture": tex, "uv": [0, 0, min(w, 16), min(h, 16)]}
    if glow: out["light_emission"] = glow
    return out

def model(name, textures, elements, display=None):
    m = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    if display: m["display"] = display
    dump(os.path.join(MOD, name + ".json"), m)

def scaled_display(scale, lift=0):
    return {
        "gui": {"rotation": [30, 225, 0], "translation": [0, lift, 0], "scale": [scale] * 3},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [scale * 1.2] * 3},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [scale * 0.5] * 3},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [scale * 0.7] * 3},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [scale * 0.9] * 3},
    }

T = lambda n: f"treasurethrones:block/{n}"

def throne(name, frame, cushion, trim, gemtex):
    model(name, {"particle": T(frame), "frame": T(frame), "cushion": T(cushion), "trim": T(trim), "gem": T(gemtex)}, [
        box((1, 0, 1), (15, 3, 15), "#frame"),                       # plinth
        box((1, 3, 0.5), (15, 3.5, 1), "#trim", faces=("north", "up", "east", "west")),  # gold lip on plinth
        box((2.5, 3, 1.5), (13.5, 7, 13), "#cushion"),               # seat cushion
        box((0, 0, 12.5), (2.5, 29, 16), "#frame"),                  # left post
        box((13.5, 0, 12.5), (16, 29, 16), "#frame"),                # right post
        box((0.25, 29, 12.75), (2.25, 32, 15.75), "#trim"),          # post finials
        box((13.75, 29, 12.75), (15.75, 32, 15.75), "#trim"),
        box((2.5, 3, 13.5), (13.5, 28, 15.5), "#frame"),             # back panel
        box((3.5, 7, 13), (12.5, 26, 13.5), "#cushion", faces=("north", "east", "west", "up", "down")),  # back cushion
        box((4, 28, 13.75), (12, 30.5, 15.25), "#trim"),             # crest
        box((6.5, 30.5, 14), (9.5, 32, 15), "#trim"),
        box((7, 28.5, 13.25), (9, 30.5, 13.75), "#gem", faces=("north", "east", "west", "up", "down"), glow=10),
        box((0, 7, 2), (2.5, 10, 12.5), "#frame"),                   # armrests
        box((13.5, 7, 2), (16, 10, 12.5), "#frame"),
        box((0, 10, 2), (2.5, 10.5, 4), "#trim"),                    # armrest end caps
        box((13.5, 10, 2), (16, 10.5, 4), "#trim"),
        box((0.5, 3, 2.5), (2, 7, 4), "#frame"),                     # arm supports
        box((14, 3, 2.5), (15.5, 7, 4), "#frame"),
    ], display=scaled_display(0.32))

throne("emerald_throne", "throne_deepslate", "velvet_emerald", "trim_gold", "gem_emerald")
throne("frost_throne", "throne_frost", "velvet_frost", "trim_silver", "gem_diamond")

def pile(name, tex):
    model(name, {"particle": T(tex), "heap": T(tex)}, [
        box((1, 0, 1), (15, 2, 15), "#heap"),
        box((2.5, 2, 2), (13, 4, 13.5), "#heap"),
        box((4.5, 4, 4), (11, 6, 11.5), "#heap"),
        box((6, 6, 6), (9.5, 7.5, 9.5), "#heap"),
        box((12.5, 0, 0), (15, 0.5, 2.5), "#heap"),                  # a couple of stray pieces
        box((0, 0, 12), (2.5, 0.5, 14.5), "#heap"),
    ], display=scaled_display(0.6, 2))
pile("gold_pile", "heap_gold")
pile("emerald_pile", "heap_emerald")
pile("diamond_pile", "heap_diamond")

bars = []
for z1 in (2, 6.25, 10.5):
    bars.append(box((3, 0, z1), (13, 2, z1 + 3.5), "#bar"))
for z1 in (4.1, 8.4):
    bars.append(box((3.75, 2, z1), (12.25, 4, z1 + 3.5), "#bar"))
bars.append(box((4.5, 4, 6.25), (11.5, 6, 9.75), "#bar"))
model("gold_bars", {"particle": T("gold_bar"), "bar": T("gold_bar")}, bars, display=scaled_display(0.6, 2))

model("treasure_urn", {"particle": T("urn"), "urn": T("urn"), "gold": T("heap_gold"), "trim": T("trim_gold")}, [
    box((5, 0, 5), (11, 1, 11), "#trim"),
    box((3, 1, 3), (13, 10, 13), "#urn"),
    box((4, 10, 4), (12, 12, 12), "#urn", faces=("north", "south", "east", "west")),
    box((4, 11.5, 4), (12, 11.5, 12), "#gold", faces=("up",)),
    box((5.5, 11.5, 5.5), (10.5, 13.5, 10.5), "#gold"),
    box((2, 5, 7), (3, 9, 9), "#trim"),
    box((13, 5, 7), (14, 9, 9), "#trim"),
], display=scaled_display(0.6))

crown = [
    box((2.5, 0, 2.5), (13.5, 3, 13.5), "#velvet"),
    box((4.5, 3, 4.5), (11.5, 6, 11.5), "#band", faces=("north", "south", "east", "west")),
    box((5, 3, 5), (11, 5, 11), "#velvet", faces=("up",)),
]
for (x, z) in [(4.5, 4.5), (10, 4.5), (4.5, 10), (10, 10), (7.25, 4.5), (7.25, 10), (4.5, 7.25), (10, 7.25)]:
    crown.append(box((x, 6, z), (x + 1.5, 8, z + 1.5), "#band"))
crown.append(box((7.5, 5, 7.5), (8.5, 7.5, 8.5), "#gem", glow=8))
model("royal_crown", {"particle": T("crown_band"), "band": T("crown_band"), "velvet": T("velvet_purple"),
                      "gem": T("gem_emerald")}, crown, display=scaled_display(0.7, 1))


# rickety chair: one leg is short, the back is missing a slat
model("rickety_chair", {"particle": T("old_wood"), "wood": T("old_wood")}, [
    box((3, 0, 3), (4.5, 6, 4.5), "#wood"),
    box((11.5, 0, 3), (13, 6, 4.5), "#wood"),
    box((3, 0, 11.5), (4.5, 6, 13), "#wood"),
    box((11.5, 0.75, 11.5), (13, 6, 13), "#wood"),                  # the wobbly short leg
    box((2.5, 6, 2.5), (13.5, 7.5, 13.5), "#wood"),
    box((3, 7.5, 11.5), (4.5, 18, 13), "#wood"),
    box((11.5, 7.5, 11.5), (13, 16.5, 13), "#wood"),                # one back post broke off lower
    box((4.5, 15, 11.75), (11.5, 16.5, 12.75), "#wood"),
    box((4.5, 10, 11.75), (9, 11.25, 12.75), "#wood"),              # half a slat
], display=scaled_display(0.55))

coins = []
for (x, z) in [(4, 5), (9, 8), (6, 11), (11, 4)]:
    coins.append(box((x, 0, z), (x + 2, 0.5, z + 2), "#coin"))
coins.append(box((9.5, 0.5, 8.5), (11.5, 1, 10.5), "#coin"))
model("copper_coins", {"particle": T("copper_coin"), "coin": T("copper_coin")}, coins, display=scaled_display(0.9, 3))

model("tin_can", {"particle": T("tin_can"), "tin": T("tin_can"), "inside": T("tin_can_inside")}, [
    box((6, 0, 6), (10, 5, 10), "#tin", faces=("north", "south", "east", "west", "down")),
    box((6.25, 4.5, 6.25), (9.75, 4.5, 9.75), "#inside", faces=("up",)),  # dark, empty inside
    box((9, 5, 6.5), (12, 5.25, 9.5), "#tin", faces=("up", "down", "east")),   # the torn-open lid
], display=scaled_display(0.9, 2))

FACING = ("emerald_throne", "frost_throne", "gold_pile", "emerald_pile", "diamond_pile", "gold_bars",
          "treasure_urn", "royal_crown", "rickety_chair", "copper_coins", "tin_can")
for name in FACING:
    dump(os.path.join(ROOT, "blockstates", name + ".json"), {"variants": {
        f"facing={f}": ({"model": f"treasurethrones:block/{name}", "y": r} if r else {"model": f"treasurethrones:block/{name}"})
        for f, r in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    dump(os.path.join(ROOT, "items", name + ".json"),
         {"model": {"type": "minecraft:model", "model": f"treasurethrones:block/{name}"}})
for kitname in ("emerald_vault_kit", "poor_shack_kit"):
    dump(os.path.join(ROOT, "models", "item", kitname + ".json"),
         {"parent": "minecraft:item/generated", "textures": {"layer0": f"treasurethrones:item/{kitname}"}})
    dump(os.path.join(ROOT, "items", kitname + ".json"),
         {"model": {"type": "minecraft:model", "model": f"treasurethrones:item/{kitname}"}})
print("assets generated")
