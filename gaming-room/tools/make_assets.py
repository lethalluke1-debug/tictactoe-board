"""Generates textures, block models, blockstates and item models for the Gaming Room mod."""
import json, os, random
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "gamingroom")
TEX = os.path.join(ROOT, "textures", "block")
ITEMTEX = os.path.join(ROOT, "textures", "item")
MOD = os.path.join(ROOT, "models", "block")

def rgba(h, a=255):
    h = h.lstrip("#"); return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)
CLEAR = (0, 0, 0, 0)
BLACK, BLACK2, BLACK3 = rgba("17171a"), rgba("222227"), rgba("2e2e35")
GREY, LGREY, SILVER, SILVER2 = rgba("55555e"), rgba("8a8a94"), rgba("c9c9d0"), rgba("aeb0b8")
RED, RED2, RED3 = rgba("e0242c"), rgba("a8141b"), rgba("ff5a5a")
WHITE, WHITE2 = rgba("fbfbf6"), rgba("e4e4dc")

def noise(w, h, base, alt, p, seed):
    img = Image.new("RGBA", (w, h), base); r = random.Random(seed)
    for y in range(h):
        for x in range(w):
            if r.random() < p: img.putpixel((x, y), alt)
    return img
def save(img, name, folder=TEX): img.save(os.path.join(folder, name + ".png"))

# plain materials
save(noise(16, 16, BLACK, BLACK2, 0.25, 1), "plastic_black")
save(noise(16, 16, SILVER, SILVER2, 0.3, 2), "metal")
back = noise(16, 16, BLACK3, BLACK2, 0.2, 3)
for y in (4, 6, 8):
    for x in range(4, 12): back.putpixel((x, y), BLACK)
save(back, "monitor_back")

# ultrawide screen: drawn at 4x detail, 128 x 64 used of a 128 x 128 texture
FONT = {  # 3 x 5 pixel letters
    "A": ["010", "101", "111", "101", "101"], "B": ["110", "101", "110", "101", "110"],
    "C": ["011", "100", "100", "100", "011"], "E": ["111", "100", "110", "100", "111"],
    "H": ["101", "101", "111", "101", "101"], "I": ["111", "010", "010", "010", "111"],
    "K": ["101", "101", "110", "101", "101"], "L": ["100", "100", "100", "100", "111"],
    "O": ["010", "101", "101", "101", "010"], "R": ["110", "101", "110", "101", "101"],
    "S": ["011", "100", "010", "001", "110"], "T": ["111", "010", "010", "010", "010"],
    "U": ["101", "101", "101", "101", "111"], "Y": ["101", "101", "010", "010", "010"],
    " ": ["000", "000", "000", "000", "000"],
}
def text_width(t, k): return len(t) * 4 * k - k
def draw_text(img, t, x, y, k, col):
    for ch in t:
        for r, row in enumerate(FONT[ch]):
            for c, bit in enumerate(row):
                if bit == "1":
                    for dy in range(k):
                        for dx in range(k): img.putpixel((x + c * k + dx, y + r * k + dy), col)
        x += 4 * k

scr = Image.new("RGBA", (128, 128), CLEAR)
for y in range(64):
    for x in range(128):
        edge = x < 2 or x > 125 or y < 2 or y > 61
        scr.putpixel((x, y), BLACK if edge else rgba("0c0d12"))
# red subscribe button with rounded corners
bx1, by1, bx2, by2 = 22, 8, 106, 30
for y in range(by1, by2):
    for x in range(bx1, bx2):
        corner = (x in (bx1, bx2 - 1)) and (y in (by1, by2 - 1))
        if not corner: scr.putpixel((x, y), rgba("e0242c"))
for x in range(bx1 + 1, bx2 - 1): scr.putpixel((x, by2 - 1), rgba("a8141b"))   # button shadow
draw_text(scr, "SUBSCRIBE", 64 - text_width("SUBSCRIBE", 2) // 2, 14, 2, WHITE)
# "TO LETHALLUKEYT" underneath
line = "TO LETHALLUKEYT"
x0 = 64 - text_width(line, 2) // 2
draw_text(scr, "TO ", x0, 37, 2, WHITE)
draw_text(scr, "LETHALLUKEYT", x0 + 3 * 8, 37, 2, rgba("ff5a5a"))
# little bell icon next to the button
for (x, y) in [(112, 14), (111, 15), (112, 15), (113, 15), (110, 16), (111, 16), (112, 16), (113, 16), (114, 16),
               (110, 17), (111, 17), (112, 17), (113, 17), (114, 17), (109, 18), (110, 18), (111, 18), (112, 18),
               (113, 18), (114, 18), (115, 18), (112, 19)]:
    scr.putpixel((x, y), WHITE2)
# taskbar
for y in range(54, 59):
    for x in range(36, 92): scr.putpixel((x, y), rgba("1e2130"))
for i, c in enumerate(["3b7dd8", "d0d0d0", "f0c040", "e0242c", "a070e0", "40c0c0"]):
    for y in range(55, 58):
        for x in range(40 + i * 8, 43 + i * 8): scr.putpixel((x, y), rgba(c))
save(scr, "monitor_screen")

# keyboard keys (tileable)
kb = Image.new("RGBA", (16, 16), BLACK)
for y in range(16):
    for x in range(16):
        if x % 2 == 1 and y % 2 == 1: kb.putpixel((x, y), GREY)
save(kb, "keyboard_keys")

# microphone body: red mesh on top, black lower half
mic = Image.new("RGBA", (16, 16), BLACK)
for y in range(0, 5):
    for x in range(16): mic.putpixel((x, y), RED if (x + y) % 2 else RED2)
for x in range(16): mic.putpixel((x, 5), BLACK3)
save(mic, "mic_body")

# laptop
lk = Image.new("RGBA", (16, 16), BLACK)
for y in range(16):
    for x in range(16):
        if x % 2 == 1 and y % 2 == 1 and 2 <= y <= 9: lk.putpixel((x, y), RED)
for x in range(5, 11):
    for y in (12, 13): lk.putpixel((x, y), BLACK3)              # trackpad
save(lk, "laptop_keys")
ls = Image.new("RGBA", (16, 16), BLACK)
for y in range(1, 8):
    for x in range(1, 11): ls.putpixel((x, y), rgba("140c10"))
for x in range(2, 10): ls.putpixel((x, 2), RED)
for x in range(2, 7): ls.putpixel((x, 4), RED2)
for x in range(2, 8): ls.putpixel((x, 6), RED2)
ls.putpixel((9, 5), RED3)
save(ls, "laptop_screen")

# PC tower front: red honeycomb mesh in a black frame (10 x 15 used)
pc = Image.new("RGBA", (16, 16), BLACK)
for y in range(2, 13):
    for x in range(1, 9):
        hole = (x + (y // 2) % 2) % 2 == 0 and y % 2 == 0
        pc.putpixel((x, y), BLACK if hole else RED)
pc.putpixel((7, 14), RED3)                                         # power button
save(pc, "pc_front")
side = noise(16, 16, BLACK, BLACK2, 0.2, 9)
for y in range(1, 14):
    side.putpixel((1, y), BLACK3)
save(side, "pc_side")

# ring light: white octagon ring with a black rim on 14 x 14
ring = Image.new("RGBA", (16, 16), CLEAR)
def octagon(x, y, r, cut):
    # inside an octagon of half-size r centred at (6.5, 6.5) with corners cut by `cut`
    dx, dy = abs(x - 6.5), abs(y - 6.5)
    return dx <= r and dy <= r and dx + dy <= 2 * r - cut
for y in range(14):
    for x in range(14):
        if octagon(x, y, 7, 4):
            if not octagon(x, y, 3.6, 2):
                inner_rim = not octagon(x, y, 4.6, 2.6)
                outer_rim = octagon(x, y, 6.1, 3.4)
                ring.putpixel((x, y), WHITE if (outer_rim and inner_rim) else BLACK)
save(ring, "ring_light")

# gaming chair fabric: black with two red racing stripes
ch = noise(16, 16, BLACK, BLACK2, 0.15, 11)
for y in range(16):
    for x in (2, 7): ch.putpixel((x, y), RED)
save(ch, "chair_fabric")
seat = noise(16, 16, BLACK, BLACK2, 0.15, 12)
for y in range(11):
    for x in (0, 10): seat.putpixel((x, y), RED)
save(seat, "chair_seat")

# room kit item: a cardboard box with a little monitor on it
kit = Image.new("RGBA", (16, 16), CLEAR)
for y in range(4, 15):
    for x in range(1, 15):
        kit.putpixel((x, y), rgba("c08a4a") if (x + y) % 5 else rgba("a8743a"))
for x in range(1, 15): kit.putpixel((x, 4), rgba("8a5a2a")); kit.putpixel((x, 14), rgba("8a5a2a"))
for x in range(4, 12):
    for y in range(6, 11): kit.putpixel((x, y), BLACK if x in (4, 11) or y in (6, 10) else rgba("3b7dd8"))
kit.putpixel((7, 11), BLACK); kit.putpixel((8, 11), BLACK)
for x in range(6, 10): kit.putpixel((x, 12), BLACK)
for x in range(6, 10): kit.putpixel((x, 2), RED); kit.putpixel((x, 3), RED2)
save(kit, "gaming_room_kit", ITEMTEX)

# ---------------------------------------------------------------- models
def dump(path, obj):
    with open(path, "w") as f: json.dump(obj, f, indent=2); f.write("\n")

def box(fr, to, tex, faces=("north", "south", "east", "west", "up", "down"), uv=None, glow=0, rotation=None, per=None):
    """A cuboid; every face uses `tex` with a uv matching the face size unless `per` overrides a face."""
    (x1, y1, z1), (x2, y2, z2) = fr, to
    size = {"north": (x2 - x1, y2 - y1), "south": (x2 - x1, y2 - y1), "east": (z2 - z1, y2 - y1),
            "west": (z2 - z1, y2 - y1), "up": (x2 - x1, z2 - z1), "down": (x2 - x1, z2 - z1)}
    out = {"from": list(fr), "to": list(to), "faces": {}}
    for f in faces:
        w, h = size[f]
        face = {"texture": tex, "uv": [0, 0, min(w, 16), min(h, 16)]}
        if per and f in per: face = per[f]
        out["faces"][f] = face
    if glow: out["light_emission"] = glow
    if rotation: out["rotation"] = rotation
    return out

def model(name, textures, elements, display=None):
    m = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    if display: m["display"] = display
    dump(os.path.join(MOD, name + ".json"), m)

def small_display(scale):
    return {
        "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [scale] * 3},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [scale * 1.2] * 3},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [scale * 0.6] * 3},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [scale * 0.8] * 3},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [scale] * 3},
    }

T = lambda n: f"gamingroom:block/{n}"

model("monitor", {"particle": T("plastic_black"), "screen": T("monitor_screen"), "back": T("monitor_back"),
                  "metal": T("metal"), "black": T("plastic_black")}, [
    box((4, 0, 6), (12, 0.5, 11), "#metal"),
    box((7, 0.5, 9), (9, 8, 10), "#metal"),
    box((-8, 3, 8), (24, 19, 9), "#black", faces=("east", "west", "up", "down")),
    box((-8, 3, 8), (24, 19, 9), "#screen", faces=("north",), glow=12,
        per={"north": {"texture": "#screen", "uv": [0, 0, 16, 8]}}),
    box((-8, 3, 8), (24, 19, 9), "#back", faces=("south",), per={"south": {"texture": "#back", "uv": [0, 0, 16, 16]}}),
], display=small_display(0.32))

model("keyboard", {"particle": T("plastic_black"), "keys": T("keyboard_keys"), "black": T("plastic_black")}, [
    box((1, 0, 5), (15, 0.75, 10), "#black", faces=("north", "south", "east", "west", "down")),
    box((1, 0, 5), (15, 0.75, 10), "#keys", faces=("up",)),
], display=small_display(0.6))

model("microphone", {"particle": T("mic_body"), "mic": T("mic_body"), "black": T("plastic_black")}, [
    box((5.5, 0, 5.5), (10.5, 0.5, 10.5), "#black"),
    box((7.5, 0.5, 7.5), (8.5, 3, 8.5), "#black"),
    box((6.5, 3, 6.5), (9.5, 10, 9.5), "#mic", faces=("north", "south", "east", "west"),
        per={f: {"texture": "#mic", "uv": [0, 0, 3, 7]} for f in ("north", "south", "east", "west")}),
    box((6.5, 3, 6.5), (9.5, 10, 9.5), "#black", faces=("up", "down")),
], display=small_display(0.7))

model("laptop", {"particle": T("plastic_black"), "keys": T("laptop_keys"), "screen": T("laptop_screen"),
                 "black": T("plastic_black")}, [
    box((2, 0, 4), (14, 0.75, 12), "#black", faces=("north", "south", "east", "west", "down")),
    box((2, 0, 4), (14, 0.75, 12), "#keys", faces=("up",), per={"up": {"texture": "#keys", "uv": [2, 2, 14, 10]}}),
    box((2, 0.75, 11.25), (14, 9.75, 12), "#black", faces=("south", "east", "west", "up"),
        rotation={"origin": [8, 0.75, 12], "axis": "x", "angle": 22.5}),
    box((2, 0.75, 11.25), (14, 9.75, 12), "#screen", faces=("north",), glow=8,
        per={"north": {"texture": "#screen", "uv": [0, 0, 12, 9]}},
        rotation={"origin": [8, 0.75, 12], "axis": "x", "angle": 22.5}),
], display=small_display(0.6))

model("pc_tower", {"particle": T("pc_side"), "front": T("pc_front"), "side": T("pc_side")}, [
    box((3, 0, 1), (13, 15, 15), "#side", faces=("south", "east", "west", "up", "down"),
        per={"east": {"texture": "#side", "uv": [0, 0, 14, 15]}, "west": {"texture": "#side", "uv": [0, 0, 14, 15]}}),
    box((3, 0, 1), (13, 15, 15), "#front", faces=("north",), glow=10,
        per={"north": {"texture": "#front", "uv": [0, 0, 10, 15]}}),
])

model("ring_light", {"particle": T("plastic_black"), "ring": T("ring_light"), "black": T("plastic_black")}, [
    box((5, 0, 5), (11, 1, 11), "#black"),
    box((7.5, 1, 7.5), (8.5, 19, 8.5), "#black"),
    box((1, 18, 7.5), (15, 32, 8.5), "#ring", faces=("north", "south"), glow=15,
        per={f: {"texture": "#ring", "uv": [0, 0, 14, 14]} for f in ("north", "south")}),
], display=small_display(0.32))

model("gaming_chair", {"particle": T("chair_fabric"), "fabric": T("chair_fabric"), "seat": T("chair_seat"),
                       "black": T("plastic_black"), "metal": T("metal")}, [
    box((2, 0, 7), (14, 1, 9), "#black"),
    box((7, 0, 2), (9, 1, 14), "#black"),
    box((7, 1, 7), (9, 6, 9), "#metal"),
    box((2.5, 6, 2.5), (13.5, 8.5, 13.5), "#black", faces=("north", "south", "east", "west", "down")),
    box((2.5, 6, 2.5), (13.5, 8.5, 13.5), "#seat", faces=("up",)),
    box((3, 8.5, 12), (13, 24, 14), "#fabric", faces=("north",), per={"north": {"texture": "#fabric", "uv": [0, 0, 10, 15.5]}}),
    box((3, 8.5, 12), (13, 24, 14), "#black", faces=("south", "east", "west", "up")),
    box((2, 8.5, 4), (3.5, 11, 11), "#black"),
    box((12.5, 8.5, 4), (14, 11, 11), "#black"),
], display=small_display(0.45))

for name in ("monitor", "keyboard", "microphone", "laptop", "pc_tower", "ring_light", "gaming_chair"):
    dump(os.path.join(ROOT, "blockstates", name + ".json"), {"variants": {
        f"facing={f}": ({"model": f"gamingroom:block/{name}", "y": r} if r else {"model": f"gamingroom:block/{name}"})
        for f, r in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    dump(os.path.join(ROOT, "items", name + ".json"),
         {"model": {"type": "minecraft:model", "model": f"gamingroom:block/{name}"}})

dump(os.path.join(ROOT, "models", "item", "gaming_room_kit.json"),
     {"parent": "minecraft:item/generated", "textures": {"layer0": "gamingroom:item/gaming_room_kit"}})
dump(os.path.join(ROOT, "items", "gaming_room_kit.json"),
     {"model": {"type": "minecraft:model", "model": "gamingroom:item/gaming_room_kit"}})
print("assets generated")
