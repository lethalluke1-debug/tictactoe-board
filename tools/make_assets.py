"""Generates the textures, models and blockstate for the Tic Tac Toe Board."""
import json, os, random
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources")
A = os.path.join(ROOT, "assets", "tictactoe")
TEX = os.path.join(A, "textures", "block")
MOD = os.path.join(A, "models", "block")
for d in (TEX, MOD, os.path.join(A, "blockstates"), os.path.join(A, "items")):
    os.makedirs(d, exist_ok=True)

# palette picked from the reference picture
TAN = (247, 201, 112)
TAN_LIGHT = (252, 216, 140)
TAN_DARK = (232, 180, 92)
LINE = (139, 90, 43)
LINE_DARK = (115, 72, 32)
EDGE = (222, 150, 40)
EDGE_DARK = (196, 124, 28)
RED = (230, 36, 36)
RED_DARK = (190, 20, 20)
BLUE = (45, 168, 240)
BLUE_DARK = (25, 130, 205)

def cell_bg(img, ox, oy, seed):
    """16x16 plank-ish cell with the swirly light/dark pixel patches seen in the picture."""
    rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            img.putpixel((ox + x, oy + y), TAN)
    # a few chunky lighter/darker patches
    for _ in range(4):
        w, h = rnd.randint(2, 5), rnd.randint(1, 2)
        px, py = rnd.randint(1, 14 - w), rnd.randint(1, 14 - h)
        col = rnd.choice([TAN_LIGHT, TAN_DARK])
        for y in range(h):
            for x in range(w):
                img.putpixel((ox + px + x, oy + py + y), col)

def draw_x(img, ox, oy):
    for i in range(3, 13):
        for t in (0, 1):
            img.putpixel((ox + i, oy + i + t - (1 if i == 12 and t else 0)), BLUE)
            img.putpixel((ox + 15 - i, oy + i + t - (1 if i == 12 and t else 0)), BLUE)
    for i in (3, 12):
        img.putpixel((ox + i, oy + i), BLUE_DARK)
        img.putpixel((ox + 15 - i, oy + i), BLUE_DARK)

def draw_o(img, ox, oy):
    ring = [
        "................",
        "................",
        "................",
        "......####......",
        "....##....##....",
        "....#......#....",
        "...#........#...",
        "...#........#...",
        "...#........#...",
        "...#........#...",
        "....#......#....",
        "....##....##....",
        "......####......",
        "................",
        "................",
        "................",
    ]
    for y, row in enumerate(ring):
        for x, c in enumerate(row):
            if c == "#":
                img.putpixel((ox + x, oy + y), RED)
                # thicken inward to a 2px ring like the picture
                ix = x + (1 if x < 8 else -1)
                iy = y + (1 if y < 8 else -1)
                if ring[y][ix] != "#":
                    img.putpixel((ox + ix, oy + y), RED_DARK if y in (6, 7, 8, 9) else RED)
                if ring[iy][x] != "#":
                    img.putpixel((ox + x, oy + iy), RED)

def board(mark):
    img = Image.new("RGBA", (48, 48), TAN + (255,))
    for r in range(3):
        for c in range(3):
            cell_bg(img, c * 16, r * 16, seed=r * 3 + c)
            if mark == "x":
                draw_x(img, c * 16, r * 16)
            elif mark == "o":
                draw_o(img, c * 16, r * 16)
    # grid lines: 2px brown on each inner boundary (1px in each neighbouring cell)
    for b in (16, 32):
        for t in range(48):
            img.putpixel((b - 1, t), LINE); img.putpixel((b, t), LINE_DARK)
            img.putpixel((t, b - 1), LINE); img.putpixel((t, b), LINE_DARK)
    # orange rim around the board
    for t in range(48):
        for p in ((t, 0), (0, t)):
            img.putpixel(p, EDGE)
        for p in ((t, 47), (47, t)):
            img.putpixel(p, EDGE_DARK)
    return img

for m in ("empty", "x", "o"):
    board(m).save(os.path.join(TEX, f"board_{m}.png"))

# side of the 2px board plate
edge = Image.new("RGBA", (16, 16), EDGE + (255,))
for x in range(16):
    edge.putpixel((x, 0), (236, 170, 60))
    edge.putpixel((x, 1), EDGE_DARK if x % 5 == 0 else EDGE)
edge.save(os.path.join(TEX, "board_edge.png"))

def dump(path, obj):
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")

side = lambda tex, uv: {"texture": tex, "uv": uv}
base_elements = [
    {   # log body, y 0-14
        "from": [0, 0, 0], "to": [16, 14, 16],
        "faces": {
            "down": {"texture": "#end", "cullface": "down"},
            **{d: {"texture": "#side", "uv": [0, 2, 16, 16], "cullface": d}
               for d in ("north", "south", "east", "west")},
        },
    },
    {   # board plate rim, y 14-16
        "from": [0, 14, 0], "to": [16, 16, 16],
        "faces": {d: {"texture": "#edge", "uv": [0, 0, 16, 2], "cullface": d}
                  for d in ("north", "south", "east", "west")},
    },
]
base_textures = {
    "particle": "minecraft:block/oak_log",
    "side": "minecraft:block/oak_log",
    "end": "minecraft:block/oak_log_top",
    "edge": "tictactoe:block/board_edge",
}
dump(os.path.join(MOD, "tictactoe_board_base.json"),
     {"textures": base_textures, "elements": base_elements})

# inventory / item model: base + empty board on top
dump(os.path.join(MOD, "tictactoe_board.json"), {
    "parent": "minecraft:block/block",
    "textures": {**base_textures, "board": "tictactoe:block/board_empty"},
    "elements": base_elements + [{
        "from": [0, 16, 0], "to": [16, 16, 16],
        "faces": {"up": {"texture": "#board", "uv": [0, 0, 16, 16], "cullface": "up"}},
    }],
})

third = 16 / 3
multipart = [{"apply": {"model": "tictactoe:block/tictactoe_board_base"}}]
for i in range(9):
    row, col = divmod(i, 3)
    x0, x1 = round(col * third, 4), round((col + 1) * third, 4)
    z0, z1 = round(row * third, 4), round((row + 1) * third, 4)
    dump(os.path.join(MOD, f"cell_{i}.json"), {
        "ambientocclusion": False,
        "textures": {"particle": "#board"},
        "elements": [{
            "from": [x0, 16, z0], "to": [x1, 16, z1],
            "faces": {"up": {"texture": "#board", "uv": [x0, z0, x1, z1], "cullface": "up"}},
        }],
    })
    for m in ("empty", "x", "o"):
        dump(os.path.join(MOD, f"cell_{i}_{m}.json"), {
            "parent": f"tictactoe:block/cell_{i}",
            "textures": {"board": f"tictactoe:block/board_{m}"},
        })
        multipart.append({"when": {f"cell_{i}": m},
                          "apply": {"model": f"tictactoe:block/cell_{i}_{m}"}})

dump(os.path.join(A, "blockstates", "tictactoe_board.json"), {"multipart": multipart})
dump(os.path.join(A, "items", "tictactoe_board.json"),
     {"model": {"type": "minecraft:model", "model": "tictactoe:block/tictactoe_board"}})
print("assets generated")
