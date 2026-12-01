"""Builds a market stall (striped awning, counters, lanterns) as a Sponge v3 .schem for Minecraft 26.2."""
import gzip, struct, sys

DATA_VERSION = 4903  # Minecraft Java 26.2
W, H, L = 11, 9, 7   # x (width), y (height), z (length); the front faces north (z = 0)
blocks = {}

def put(x, y, z, state):
    blocks[(x, y, z)] = state

def stairs(facing, half="bottom"):
    return f"minecraft:spruce_stairs[facing={facing},half={half},shape=straight,waterlogged=false]"

# --- base platform (y 0): stripped oak border, spruce planks inside
for x in range(1, 10):
    for z in range(1, 6):
        if z in (1, 5):
            put(x, 0, z, "minecraft:stripped_oak_log[axis=x]")
        elif x in (1, 9):
            put(x, 0, z, "minecraft:stripped_oak_log[axis=z]")
        else:
            put(x, 0, z, "minecraft:spruce_planks")
# little step in front of the counter
for x in range(2, 9):
    put(x, 0, 0, "minecraft:spruce_slab[type=bottom,waterlogged=false]")

# --- corner posts (y 1-4) and a frame beam on top (y 4)
for x, z in ((1, 1), (9, 1), (1, 5), (9, 5)):
    for y in range(1, 5):
        put(x, y, z, "minecraft:spruce_log[axis=y]")
for x in range(2, 9):
    put(x, 4, 1, "minecraft:stripped_spruce_log[axis=x]")
    put(x, 4, 5, "minecraft:stripped_spruce_log[axis=x]")
for z in range(2, 5):
    put(1, 4, z, "minecraft:stripped_spruce_log[axis=z]")
    put(9, 4, z, "minecraft:stripped_spruce_log[axis=z]")

# --- front counter (y 1) with goods on top (y 2)
front = ["minecraft:barrel[facing=up,open=false]", "minecraft:spruce_planks"] * 4
for i, x in enumerate(range(2, 9)):
    put(x, 1, 1, front[i])
    put(x, 1, 0, "minecraft:spruce_trapdoor[facing=north,half=bottom,open=true,powered=false,waterlogged=false]")
goods = {
    2: "minecraft:potted_red_tulip",
    3: "minecraft:red_candle[candles=3,lit=false,waterlogged=false]",
    4: "minecraft:cake[bites=0]",
    5: "minecraft:lantern[hanging=false,waterlogged=false]",
    6: "minecraft:decorated_pot[cracked=false,facing=north,waterlogged=false]",
    7: "minecraft:potted_poppy",
    8: "minecraft:sea_pickle[pickles=3,waterlogged=false]",
}
for x, state in goods.items():
    put(x, 2, 1, state)

# --- back shelf (y 1-2) and side crates
back = ["minecraft:barrel[facing=north,open=false]", "minecraft:chest[facing=north,type=single,waterlogged=false]",
        "minecraft:barrel[facing=north,open=false]", "minecraft:crafting_table",
        "minecraft:barrel[facing=north,open=false]", "minecraft:hay_block[axis=y]",
        "minecraft:barrel[facing=north,open=false]"]
for i, x in enumerate(range(2, 9)):
    put(x, 1, 5, back[i])
put(2, 2, 5, "minecraft:potted_fern")
put(4, 2, 5, "minecraft:red_candle[candles=2,lit=false,waterlogged=false]")
put(6, 2, 5, "minecraft:potted_red_tulip")
put(8, 2, 5, "minecraft:barrel[facing=up,open=false]")
for z in (2, 4):
    put(1, 1, z, "minecraft:barrel[facing=east,open=false]")
    put(9, 1, z, "minecraft:barrel[facing=west,open=false]")
put(1, 2, 2, "minecraft:potted_poppy")
put(9, 2, 4, "minecraft:potted_fern")

# --- striped awning: a gable roof along x, red and white stripes running front to back
profile = {0: 4, 1: 5, 2: 6, 3: 7, 4: 6, 5: 5, 6: 4}  # z -> y
for z, y in profile.items():
    facing = "south" if z < 3 else "north"
    for x in range(0, 11):
        if x in (0, 10):
            # wooden trim at both gable ends
            put(x, y, z, "minecraft:spruce_planks" if z == 3 else stairs(facing))
        else:
            put(x, y, z, "minecraft:red_wool" if x % 2 else "minecraft:white_wool")
# fill the gable ends under the trim
for x in (0, 10):
    put(x, 5, 2, "minecraft:spruce_planks"); put(x, 5, 3, "minecraft:spruce_planks"); put(x, 5, 4, "minecraft:spruce_planks")
    put(x, 6, 3, "minecraft:spruce_planks")
    put(x, 8, 3, "minecraft:spruce_slab[type=bottom,waterlogged=false]")  # ridge caps
for x in range(1, 10):
    put(x, 8, 3, "minecraft:spruce_slab[type=bottom,waterlogged=false]")

# --- lanterns hanging from the awning corners, and one inside
for x in (0, 10):
    for z in (0, 6):
        put(x, 3, z, "minecraft:lantern[hanging=true,waterlogged=false]")
put(5, 6, 3, "minecraft:iron_chain[axis=y,waterlogged=false]")
put(5, 5, 3, "minecraft:iron_chain[axis=y,waterlogged=false]")
put(5, 4, 3, "minecraft:lantern[hanging=true,waterlogged=false]")

# ---------------------------------------------------------------- NBT writer
def s(name):
    b = name.encode(); return struct.pack(">H", len(b)) + b
def tag(t, name, payload):
    return bytes([t]) + s(name) + payload
def varint(v):
    out = bytearray()
    while True:
        b = v & 0x7F; v >>= 7
        out.append(b | (0x80 if v else 0))
        if not v: return bytes(out)

palette = {"minecraft:air": 0}
data = bytearray()
for y in range(H):
    for z in range(L):
        for x in range(W):
            st = blocks.get((x, y, z), "minecraft:air")
            if st not in palette:
                palette[st] = len(palette)
            data += varint(palette[st])

pal = b"".join(tag(3, k, struct.pack(">i", v)) for k, v in palette.items()) + b"\x00"
blocks_c = (tag(10, "Palette", pal)
            + tag(7, "Data", struct.pack(">i", len(data)) + bytes(data))
            + tag(9, "BlockEntities", bytes([10]) + struct.pack(">i", 0))
            + b"\x00")
meta = tag(8, "Name", s("Market Stall")) + tag(8, "Author", s("lethalluke1-debug")) + b"\x00"
schem = (tag(3, "Version", struct.pack(">i", 3))
         + tag(3, "DataVersion", struct.pack(">i", DATA_VERSION))
         + tag(10, "Metadata", meta)
         + tag(2, "Width", struct.pack(">h", W))
         + tag(2, "Height", struct.pack(">h", H))
         + tag(2, "Length", struct.pack(">h", L))
         + tag(11, "Offset", struct.pack(">i", 3) + struct.pack(">iii", 0, 0, 0))
         + tag(10, "Blocks", blocks_c)
         + b"\x00")
root = tag(10, "", tag(10, "Schematic", schem) + b"\x00")
out = sys.argv[1] if len(sys.argv) > 1 else "market_stall.schem"
with gzip.open(out, "wb") as f:
    f.write(root)
print(f"wrote {out}: {W}x{H}x{L}, {len(blocks)} blocks, {len(palette)} palette entries")
