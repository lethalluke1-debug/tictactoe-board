"""Rough cutaway of the Golden Penthouse (mirrors GoldenPenthouse.java; front and left walls and ceiling removed)."""
import numpy as np, matplotlib; matplotlib.use("Agg")
import matplotlib.pyplot as plt
HW, D = 6, 13
g = {}
def s(a, b, y, c): g[(a, b, y)] = c
GOLD, QZ, BLK = "#f1c232", "#efeae0", "#26262c"
for a in range(-HW, HW + 1):
    for b in range(D):
        edge = abs(a) == HW or b == 0 or b == D - 1
        disco = abs(a) <= 4 and 8 <= b <= 11
        s(a, b, 0, GOLD if edge else ["#ff3fb4", "#3fd4ff", "#b44dff", "#ffd84a"][(a + b) % 4] if disco else (QZ if (a + b) % 2 == 0 else BLK))
        if edge and b != 0 and a != -HW:
            pil = (abs(a) == HW and b in (0, 4, 8, 12)) or (b in (0, 12) and abs(a) == 3)
            for y in range(1, 7):
                s(a, b, y, GOLD if pil or y == 6 else BLK if y == 1 else QZ)
for b in (1, 2, 3, 5, 6, 7, 9, 10, 11):
    for y in range(2, 6): s(HW, b, y, "#bfe3f5")
for a in range(-2, 3):
    for y in range(3, 6): s(a, 12, y, "#bfe3f5")
for b in range(1, 5):
    for a in (-1, 0, 1): s(a, b, 1, "#c0202a")
    s(-2, b, 1, "#d4a017"); s(2, b, 1, "#d4a017")
for a in range(-2, 3):
    for b in (6, 7): s(a, b, 1, GOLD)
for a in (-1, 0, 1): s(a, 5, 1, QZ)
s(0, 7, 2, "#a3141e"); s(0, 7, 3, "#a3141e")
for (a, b, c) in [(-2, 6, "#3f8f45"), (2, 6, "#3f8f45"), (-1, 6, GOLD), (1, 6, "#62e6f0"), (-2, 7, "#b48be0"), (2, 7, "#ffd84a")]:
    s(a, b, 2, c)
for side in (-1, 1):
    w = side * 5
    for (b, y, c) in [(2, 1, QZ), (2, 2, "#f7f0c0"), (1, 1, "#3f8f45"), (3, 1, "#5a3a22"), (4, 1, "#ffd84a"), (5, 1, QZ),
                      (5, 2, GOLD), (6, 1, "#5a3a22"), (7, 1, "#1b5e63"), (9, 1, QZ), (9, 2, "#f7f0c0"), (10, 1, "#62e6f0"),
                      (11, 1, "#16161b"), (11, 2, "#16161b")]:
        s(w, b, y, c)
    s(side * 4, 1, 1, GOLD); s(side * 4, 7, 1, "#17dd62"); s(side * 3, 7, 1, "#3f8f45")
s(0, 11, 1, "#7a3fd0")
for a in (-2, 2, -4, 4): s(a, 11, 1, "#16161b"); s(a, 11, 2, "#16161b")
for (a, b) in [(0, 3), (0, 9), (-4, 5), (4, 5)]: s(a, b, 6, "#ffe066")
for (a, b), c in zip([(-3, 8), (-2, 10), (0, 9), (2, 10), (3, 8)], ["#f1c232", "#62e6f0", "#ff6fb4", "#555560", "#f1c232"]):
    s(a, b, 1, c); s(a, b, 2, "#d9a987")  # dancers: outfit + head
W, L, H = 13, 13, 7
filled = np.zeros((W, L, H), bool); cols = np.empty((W, L, H), object)
for (a, b, y), c in g.items():
    if y < H: filled[a + HW, b, y] = True; cols[a + HW, b, y] = c
fig = plt.figure(figsize=(9, 7), dpi=100); ax = fig.add_subplot(projection="3d")
ax.voxels(filled, facecolors=cols, edgecolor="#00000022")
ax.set_box_aspect((W, L, H)); ax.view_init(elev=34, azim=-128); ax.set_axis_off()
ax.set_title("Golden Penthouse (rough sketch)", fontsize=16, color="#333")
plt.tight_layout(); plt.savefig("preview_penthouse.png", facecolor="#f4f1ea")
