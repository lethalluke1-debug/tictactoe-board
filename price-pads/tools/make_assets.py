"""Draws the lime price pad textures."""
from PIL import Image
import os, sys
out = sys.argv[1]
N = 32
LIME = (106, 214, 38)
DARK = (78, 170, 24)
LIGHT = (150, 240, 80)
PALE = (186, 250, 120)

top = Image.new("RGBA", (N, N), LIME)
p = top.load()
for x in range(N):
    for y in range(N):
        edge = min(x, y, N - 1 - x, N - 1 - y)
        if edge == 0:
            p[x, y] = DARK
        elif edge in (3, 4):
            # blocky lighter-green inner border, with notched corners like the reference
            p[x, y] = LIGHT
        # small pale squares along the inner border
        if edge == 3 and (x + y) % 6 == 0:
            p[x, y] = PALE
# subtle speckle so it does not look flat
import random
random.seed(7)
for _ in range(40):
    x, y = random.randrange(6, N - 6), random.randrange(6, N - 6)
    if min(x, y, N - 1 - x, N - 1 - y) > 5:
        r, g, b, a = p[x, y]
        p[x, y] = (r - 8, g - 10, b - 4, a)
# see-through: the middle is faint, the borders a bit stronger
for x in range(N):
    for y in range(N):
        r, g, b, a = p[x, y]
        edge = min(x, y, N - 1 - x, N - 1 - y)
        p[x, y] = (r, g, b, 170 if edge == 0 else 150 if edge in (3, 4) else 90)
top.save(os.path.join(out, "price_pad_top.png"))

side = Image.new("RGBA", (N, N), DARK)
s = side.load()
for x in range(N):
    for y in range(N):
        if y <= 1:
            s[x, y] = LIGHT
for x in range(N):
    for y in range(N):
        r, g, b, a = s[x, y]
        s[x, y] = (r, g, b, 150)
side.save(os.path.join(out, "price_pad_side.png"))
