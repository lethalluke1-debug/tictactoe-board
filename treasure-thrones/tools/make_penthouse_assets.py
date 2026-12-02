"""Textures and models for the Golden Penthouse blocks (run after make_assets.py)."""
import json, os, random, sys
sys.path.insert(0, os.path.dirname(__file__))
import make_assets as m  # reuses helpers; re-running it regenerates the base assets too
from PIL import Image

TEX, MOD, ROOT = m.TEX, m.MOD, m.ROOT
rgba, fill, save, speckle, velvet, metal, gem = m.rgba, m.fill, m.save, m.speckle, m.velvet, m.metal, m.gem
CLEAR = m.CLEAR
box, model, dump, T, display = m.box, m.model, m.dump, m.T, m.scaled_display

# ---------------------------------------------------------------- textures
gf = fill("e9b824")
for y in range(16):
    for x in range(16):
        if (x + y) % 6 == 0: gf.putpixel((x, y), rgba("f7d55a"))
        if x in (0, 15) or y in (0, 15): gf.putpixel((x, y), rgba("b8860b"))
for (x, y) in [(7, 7), (8, 7), (7, 8), (8, 8)]: gf.putpixel((x, y), rgba("fff1a0"))
save(gf, "gold_frame")
save(velvet("a3141e", "c42530", "6e0b12", "f3cf4a"), "velvet_red")
save(gem("e0242c", "ffb0b0", "8a0c12"), "gem_ruby")
save(speckle("15151a", ["202027", "0e0e12"], 0.3, 41), "black_marble")
save(speckle("17171a", ["222227"], 0.25, 1), "plastic_black")

cash = fill("3f8f45")
for y in range(16):
    for x in range(16):
        if x in (0, 15) or y in (0, 15): cash.putpixel((x, y), rgba("2a6a30"))
        elif (x + y) % 5 == 0: cash.putpixel((x, y), rgba("57a85c"))
for y in range(16):
    for x in (6, 7, 8, 9): cash.putpixel((x, y), rgba("efe8d0"))       # paper band
for y in (5, 6, 9, 10): cash.putpixel((7, y), rgba("2a6a30")); cash.putpixel((8, y), rgba("2a6a30"))
save(cash, "cash")

champ = Image.new("RGBA", (16, 16), CLEAR)
for band in range(0, 16, 3):
    for x in range(16):
        col = x % 3
        if band + 2 > 15: break
        if col in (0, 1):
            champ.putpixel((x, band), rgba("f4f8ff"))             # glass rim
            champ.putpixel((x, band + 1), rgba("f7d55a"))         # champagne
        if col == 0: champ.putpixel((x, band + 2), rgba("dfe8f0"))  # stem
save(champ, "champagne")

save(fill("f4efe0"), "candle_wax")
flame = fill("ffd24a"); flame.putpixel((0, 0), rgba("fff6c0"))
save(flame, "flame")

# disco floor: 4 animation frames of coloured tiles
colors = ["ff3fb4", "3fd4ff", "b44dff", "ffd84a", "3fff8a", "ff6b3f"]
frames = Image.new("RGBA", (16, 64))
for f in range(4):
    for ty in range(2):
        for tx in range(2):
            c = rgba(colors[(f + tx * 2 + ty * 3) % len(colors)])
            for y in range(8):
                for x in range(8):
                    edge = x in (0, 7) or y in (0, 7)
                    shine = (x, y) in ((1, 1), (2, 1), (1, 2))
                    frames.putpixel((tx * 8 + x, f * 16 + ty * 8 + y),
                                    rgba("15151a") if edge else (rgba("ffffff") if shine else c))
save(frames, "disco_floor")
with open(os.path.join(TEX, "disco_floor.png.mcmeta"), "w") as fh:
    json.dump({"animation": {"frametime": 6, "interpolate": False}}, fh)

dj = fill("16161b")
for x in range(16):
    for y in (11, 12): dj.putpixel((x, y), rgba("b44dff" if x % 4 < 2 else "3fd4ff"))   # neon strip
DJ = {"D": ["110", "101", "101", "101", "110"], "J": ["011", "001", "001", "101", "010"]}
for ox, ch in ((5, "D"), (9, "J")):                                                     # gold "DJ" logo
    for r, row in enumerate(DJ[ch]):
        for c, bit in enumerate(row):
            if bit == "1": dj.putpixel((ox + c, 3 + r), rgba("f1c232"))
save(dj, "dj_front")
vinyl = fill("101012")
for y in range(16):
    for x in range(16):
        d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if d > 7.6: vinyl.putpixel((x, y), rgba("2a2a30"))
        elif d < 2.2: vinyl.putpixel((x, y), rgba("e0242c"))
        elif int(d) % 2 == 0: vinyl.putpixel((x, y), rgba("1c1c20"))
save(vinyl, "vinyl")
mixer = fill("2a2a30")
for y in range(1, 16, 3):
    for x in range(1, 16, 4): mixer.putpixel((x, y), rgba("3fd4ff")); mixer.putpixel((x + 2, y), rgba("ff3fb4"))
save(mixer, "mixer")
spk = fill("16161b")
for cy, r in ((4.5, 3.2), (11, 4.6)):
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - cy) ** 2) ** 0.5
            if d < r: spk.putpixel((x, y), rgba("2e2e36") if d > r - 1.2 else rgba("0b0b0e"))
            if d < 1.2: spk.putpixel((x, y), rgba("55555e"))
save(spk, "speaker_front")
save(speckle("b0121c", ["d02030", "8a0c12"], 0.3, 51), "rope_red")
chest = speckle("5a3a22", ["6b4a2b", "4a2d18"], 0.25, 61)
for i in range(16):
    for j in (0, 15): chest.putpixel((i, j), rgba("f1c232")); chest.putpixel((j, i), rgba("f1c232"))
for y in range(6, 10):
    for x in range(7, 9): chest.putpixel((x, y), rgba("f1c232"))
save(chest, "chest_wood")

# kit icon
kit = Image.new("RGBA", (16, 16), CLEAR)
for y in range(2, 14):
    for x in range(3, 13): kit.putpixel((x, y), rgba("f2e6c4"))
for x in range(2, 14):
    for y, c in ((1, "b08a50"), (2, "d6b98a"), (14, "b08a50"), (13, "d6b98a")): kit.putpixel((x, y), rgba(c))
for y in range(4, 12):
    for x in range(6, 10): kit.putpixel((x, y), rgba("e9b824"))
for x in range(5, 11): kit.putpixel((x, 9), rgba("a3141e")); kit.putpixel((x, 10), rgba("a3141e"))
for (x, y, c) in [(4, 11, "ff3fb4"), (11, 11, "3fd4ff"), (4, 5, "b44dff"), (11, 5, "ffd84a")]: kit.putpixel((x, y), rgba(c))
save(kit, "golden_penthouse_kit", m.ITEMTEX)

# ---------------------------------------------------------------- models
m.throne("golden_throne", "gold_frame", "velvet_red", "trim_gold", "gem_ruby")

cash_els = []
for x1 in (1, 8.5):
    for z1 in (2, 6, 10):
        cash_els.append(box((x1, 0, z1), (x1 + 6.5, 2.5, z1 + 3.5), "#cash"))
for z1 in (3.75, 7.75):
    cash_els.append(box((4.75, 2.5, z1), (11.25, 5, z1 + 3.5), "#cash"))
cash_els.append(box((6.25, 5, 4.5), (9.75, 7.5, 11), "#cash"))
model("cash_stack", {"particle": T("cash"), "cash": T("cash")}, cash_els, display=display(0.6, 2))

champ_els = []
for i, (lo, hi) in enumerate(((2, 14), (3.5, 12.5), (5, 11), (6.5, 9.5))):
    champ_els.append(box((lo, i * 3, lo), (hi, i * 3 + 3, hi), "#glass", faces=("north", "south", "east", "west", "up")))
champ_els.append(box((7.25, 12, 7.25), (8.75, 16, 8.75), "#bottle"))
model("champagne_tower", {"particle": T("champagne"), "glass": T("champagne"), "bottle": T("gem_emerald")},
      champ_els, display=display(0.55))

ch = [box((7.5, 9, 7.5), (8.5, 16, 8.5), "#gold"),
      box((6, 4, 6), (10, 9, 10), "#gold"),
      box((2, 4, 2), (14, 5.5, 3.5), "#gold"), box((2, 4, 12.5), (14, 5.5, 14), "#gold"),
      box((2, 4, 3.5), (3.5, 5.5, 12.5), "#gold"), box((12.5, 4, 3.5), (14, 5.5, 12.5), "#gold"),
      box((3.5, 4.5, 7.5), (6, 5.5, 8.5), "#gold"), box((10, 4.5, 7.5), (12.5, 5.5, 8.5), "#gold")]
for (x, z) in [(2.25, 2.25), (12.75, 2.25), (2.25, 12.75), (12.75, 12.75), (7.5, 2.25), (7.5, 12.75), (2.25, 7.5), (12.75, 7.5)]:
    ch.append(box((x, 5.5, z), (x + 1, 7.5, z + 1), "#wax"))
    ch.append(box((x + 0.25, 7.5, z + 0.25), (x + 0.75, 8.5, z + 0.75), "#flame", glow=15))
for (x, z) in [(4.5, 4.5), (11, 4.5), (4.5, 11), (11, 11), (7.5, 7.5)]:
    ch.append(box((x, 1.5, z), (x + 1, 4, z + 1), "#crystal", glow=6))
model("gold_chandelier", {"particle": T("trim_gold"), "gold": T("trim_gold"), "wax": T("candle_wax"),
                          "flame": T("flame"), "crystal": T("gem_diamond")}, ch, display=display(0.55, -2))

dump(os.path.join(MOD, "disco_floor.json"), {"parent": "minecraft:block/cube_all",
     "textures": {"all": "treasurethrones:block/disco_floor"}})

model("dj_booth", {"particle": T("dj_front"), "front": T("dj_front"), "black": T("plastic_black"), "vinyl": T("vinyl"),
                   "mixer": T("mixer"), "gold": T("trim_gold")}, [
    box((0, 0, 3), (16, 12, 13), "#black", faces=("south", "east", "west", "up", "down")),
    box((0, 0, 3), (16, 12, 13), "#front", faces=("north",), glow=10),
    box((0, 12, 3), (16, 12.5, 3.5), "#gold", faces=("north", "up", "east", "west")),
    box((1, 12, 4.5), (6.5, 12.75, 10), "#black", faces=("north", "south", "east", "west")),
    box((1, 12.75, 4.5), (6.5, 12.75, 10), "#vinyl", faces=("up",)),
    box((9.5, 12, 4.5), (15, 12.75, 10), "#black", faces=("north", "south", "east", "west")),
    box((9.5, 12.75, 4.5), (15, 12.75, 10), "#vinyl", faces=("up",)),
    box((6.75, 12, 5), (9.25, 13, 9.5), "#mixer", glow=8),
], display=display(0.5))

model("speaker", {"particle": T("speaker_front"), "front": T("speaker_front"), "black": T("plastic_black")}, [
    box((2, 0, 3), (14, 16, 13), "#black", faces=("south", "east", "west", "up", "down")),
    box((2, 0, 3), (14, 16, 13), "#front", faces=("north",)),
], display=display(0.55))

rope = [box((0.5, 0, 6.5), (3.5, 1, 9.5), "#gold"), box((12.5, 0, 6.5), (15.5, 1, 9.5), "#gold"),
        box((1.25, 1, 7.25), (2.75, 12, 8.75), "#gold"), box((13.25, 1, 7.25), (14.75, 12, 8.75), "#gold"),
        box((1, 12, 7), (3, 13, 9), "#gold"), box((13, 12, 7), (15, 13, 9), "#gold"),
        box((2.75, 9.5, 7.5), (6, 10.5, 8.5), "#rope"), box((6, 8.75, 7.5), (10, 9.75, 8.5), "#rope"),
        box((10, 9.5, 7.5), (13.25, 10.5, 8.5), "#rope")]
model("vip_rope", {"particle": T("trim_gold"), "gold": T("trim_gold"), "rope": T("rope_red")}, rope, display=display(0.55))

oc = [box((1, 0, 2), (15, 9, 14), "#wood", faces=("north", "south", "east", "west", "down")),
      box((1.5, 8.5, 2.5), (14.5, 10, 13.5), "#gold"),
      box((4, 10, 4.5), (12, 11.5, 11.5), "#gold"),
      box((6, 11.5, 6), (10, 12.5, 10), "#gold"),
      box((4.5, 10.5, 5), (6, 12, 6.5), "#emerald"), box((10, 10.5, 9), (11.5, 12, 10.5), "#ruby"),
      box((8, 11.5, 4.5), (9.5, 13, 6), "#diamond"),
      {**box((1, 9, 13), (15, 19, 15), "#wood"), "rotation": {"origin": [8, 9, 14], "axis": "x", "angle": -22.5}}]
model("overflowing_chest", {"particle": T("chest_wood"), "wood": T("chest_wood"), "gold": T("heap_gold"),
                            "emerald": T("gem_emerald"), "ruby": T("gem_ruby"), "diamond": T("gem_diamond")},
      oc, display=display(0.55))

model("golden_trophy", {"particle": T("trim_gold"), "gold": T("trim_gold"), "base": T("black_marble")}, [
    box((4, 0, 4), (12, 2.5, 12), "#base"),
    box((6.5, 2.5, 6.5), (9.5, 3.5, 9.5), "#gold"),
    box((7.25, 3.5, 7.25), (8.75, 7, 8.75), "#gold"),
    box((5, 7, 5), (11, 8, 11), "#gold"),
    box((4.5, 8, 4.5), (11.5, 13, 11.5), "#gold"),
    box((3, 9, 7.25), (4.5, 12, 8.75), "#gold"), box((11.5, 9, 7.25), (13, 12, 8.75), "#gold"),
], display=display(0.6))

NEW = ("golden_throne", "cash_stack", "champagne_tower", "gold_chandelier", "dj_booth", "speaker", "vip_rope",
       "overflowing_chest", "golden_trophy")
for name in NEW:
    variants = {}
    for f, r in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        v = {"model": f"treasurethrones:block/{name}"}
        if r: v["y"] = r
        if name == "dj_booth":
            for playing in ("true", "false"): variants[f"facing={f},playing={playing}"] = v
        else:
            variants[f"facing={f}"] = v
    dump(os.path.join(ROOT, "blockstates", name + ".json"), {"variants": variants})
    dump(os.path.join(ROOT, "items", name + ".json"), {"model": {"type": "minecraft:model", "model": f"treasurethrones:block/{name}"}})
dump(os.path.join(ROOT, "blockstates", "disco_floor.json"), {"variants": {"": {"model": "treasurethrones:block/disco_floor"}}})
dump(os.path.join(ROOT, "items", "disco_floor.json"), {"model": {"type": "minecraft:model", "model": "treasurethrones:block/disco_floor"}})
dump(os.path.join(ROOT, "models", "item", "golden_penthouse_kit.json"),
     {"parent": "minecraft:item/generated", "textures": {"layer0": "treasurethrones:item/golden_penthouse_kit"}})
dump(os.path.join(ROOT, "items", "golden_penthouse_kit.json"),
     {"model": {"type": "minecraft:model", "model": "treasurethrones:item/golden_penthouse_kit"}})
print("penthouse assets generated")

# show the whole record on each turntable
p = os.path.join(MOD, "dj_booth.json"); mdl = json.load(open(p))
for el in mdl["elements"]:
    for face in el["faces"].values():
        if face["texture"] == "#vinyl": face["uv"] = [0, 0, 16, 16]
dump(p, mdl)
print("vinyl uv fixed")
