"""Draws the price pad's inventory icon: a white "$" with a black outline. The placed pad is invisible."""
from PIL import Image
import os, sys
out = sys.argv[1]
DOLLAR = [
    "..#..",
    ".####",
    "#.#..",
    ".###.",
    "..#.#",
    "####.",
    "..#..",
]
S = 2  # pixel size
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
p = img.load()
ox, oy = (16 - 5 * S) // 2, (16 - 7 * S) // 2
cells = [(ox + c * S + i, oy + r * S + j) for r, row in enumerate(DOLLAR) for c, ch in enumerate(row) if ch == "#" for i in range(S) for j in range(S)]
for x, y in cells:
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            if 0 <= x + dx < 16 and 0 <= y + dy < 16:
                p[x + dx, y + dy] = (0, 0, 0, 255)
for x, y in cells:
    p[x, y] = (255, 255, 255, 255)
img.save(os.path.join(out, "price_pad.png"))
