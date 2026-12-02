import json, os
from PIL import Image
A = "src/main/resources/assets/treasurethrones/"
S = 8  # screen pixels per model pixel
names = ["emerald_throne", "frost_throne", "royal_crown", "treasure_urn", "gold_bars", "gold_pile", "emerald_pile", "diamond_pile", "rickety_chair", "tin_can", "copper_coins"]
tiles = []
for n in names:
    m = json.load(open(A + f"models/block/{n}.json"))
    tex = {k: v for k, v in m["textures"].items()}
    canvas = Image.new("RGBA", (48 * S, 34 * S), (70, 60, 50, 255))
    els = sorted(m["elements"], key=lambda e: -e["from"][2])
    for e in els:
        f = e["faces"].get("north")
        if not f: continue
        (x1, y1, _), (x2, y2, _) = e["from"], e["to"]
        tname = tex[f["texture"][1:]].split("/")[-1]
        img = Image.open(A + f"textures/block/{tname}.png").convert("RGBA")
        sc = img.width / 16
        u1, v1, u2, v2 = [c * sc for c in f["uv"]]
        part = img.crop((int(u1), int(v1), max(int(u2), int(u1) + 1), max(int(v2), int(v1) + 1)))
        w, h = int((x2 - x1) * S), max(int((y2 - y1) * S), 1)
        part = part.resize((max(w, 1), h), Image.NEAREST)
        canvas.alpha_composite(part, (int((x1 + 16) * S), int((33 - y2) * S)))
    tiles.append(canvas.crop((8 * S, 0, 40 * S, 34 * S)))
out = Image.new("RGBA", (sum(t.width for t in tiles) // 2 + 10, 34 * S // 2), (70, 60, 50, 255))
x = 0
for t in tiles:
    t = t.resize((t.width // 2, t.height // 2), Image.NEAREST); out.paste(t, (x, 0)); x += t.width
out.save("preview_front.png")
