"""Cutaway render of both scenes (mirrors SceneKitItem.Builder; front wall and ceiling left off)."""
import numpy as np, matplotlib; matplotlib.use("Agg")
import matplotlib.pyplot as plt

HW, D = 5, 10
def scene(p):
    g = {}
    def s(a, b, y, c): g[(a, b, y)] = c
    for a in range(-HW, HW + 1):
        for b in range(D):
            edge = abs(a) == HW or b == 0 or b == D - 1
            s(a, b, 0, p["edge"] if edge else p["floor"])
            if edge and b != 0:
                for y in range(1, 6):
                    pil = (abs(a) == HW and b in (3, 6, 9)) or (b == 9 and (a == 0 or abs(a) == 3))
                    s(a, b, y, p["pillar"] if pil else p["base"] if y == 1 else p["trim"] if y == 5 else p["wall"])
    for b in (1, 2, 4, 5, 7, 8):
        for y in (2, 3): s(-HW, b, y, p["window"]); s(HW, b, y, p["window"])
    for b in range(1, 5):
        for a in (-1, 0, 1): s(a, b, 1, p["carpet"])
    for a in range(-3, 4):
        for b in (6, 7, 8): s(a, b, 1, p["dais"])
    for a in range(-2, 3):
        for b in (7, 8): s(a, b, 2, p["dais"])
    for a in (-1, 0, 1): s(a, 5, 1, p["dais"]); s(a, 6, 2, p["dais"])
    s(0, 8, 3, p["throne"]); s(0, 8, 4, p["throne"])
    for a in (-2, 2): s(a, 8, 5, p["banner"]); s(a, 8, 4, p["banner"])
    for a in (-4, 4): s(a, 8, 5, p["banner2"]); s(a, 8, 4, p["banner2"])
    for (a, b, y, k) in [(-1, 7, 3, "A"), (1, 7, 3, "B"), (-2, 8, 3, "urn"), (2, 8, 3, "bars"), (-2, 7, 3, "bars"),
                         (2, 7, 3, "A"), (-3, 8, 2, "ped"), (-3, 8, 3, "crown"), (3, 8, 2, "ped"), (3, 8, 3, "crown"),
                         (-3, 6, 2, "B"), (3, 6, 2, "A"), (-4, 1, 1, "A"), (-4, 2, 1, "B"), (4, 1, 1, "B"),
                         (4, 2, 1, "A"), (-4, 8, 1, "bars"), (4, 8, 1, "urn"), (-4, 7, 1, "B"), (4, 7, 1, "bars")]:
        s(a, b, y, p[k])
    return g

EMERALD = dict(edge="#3b3c44", floor="#4a4b54", base="#3b3c44", wall="#2f3036", trim="#f1c232", pillar="#17c45a",
               window="#3f8f3f", carpet="#2a7a2a", dais="#55565f", throne="#1f8a4c", banner="#2f7d32", banner2="#e8c32e",
               A="#17dd62", B="#f1c232", urn="#1b5e63", bars="#ffd84a", ped="#6a6b74", crown="#b48be0")
FROST = dict(edge="#e9e4dc", floor="#9ec3ea", base="#e9e4dc", wall="#f4f6f4", trim="#6fb1f5", pillar="#f2efe8",
             window="#9fd3f5", carpet="#4fb3e8", dais="#ece8e0", throne="#244f9e", banner="#4fb3e8", banner2="#ffffff",
             A="#62e6f0", B="#f1c232", urn="#1b5e63", bars="#ffd84a", ped="#dcd6cc", crown="#b48be0")

class JavaRandom:
    """java.util.Random, so the preview matches the shack the game builds."""
    def __init__(self, seed): self.seed = (seed ^ 0x5DEECE66D) & ((1 << 48) - 1)
    def next(self, bits):
        self.seed = (self.seed * 0x5DEECE66D + 0xB) & ((1 << 48) - 1)
        r = self.seed >> (48 - bits)
        return r - (1 << 32) if r >= 1 << 31 else r
    def nextInt(self, bound):
        if bound & (bound - 1) == 0: return (bound * self.next(31)) >> 31
        while True:
            bits = self.next(31); val = bits % bound
            if bits - val + (bound - 1) < (1 << 31): return val

def shack():
    g = {}; r = JavaRandom(1234); HW2, D2 = 4, 8
    def s(a, b, y, c): g[(a, b, y)] = c
    def pick(*c): return c[r.nextInt(len(c))]
    for a in range(-HW2, HW2 + 1):
        for b in range(D2):
            edge = abs(a) == HW2 or b == 0 or b == D2 - 1
            corner = abs(a) == HW2 and b in (0, D2 - 1)
            s(a, b, 0, "#7a7a7a" if edge else pick("#6b4f36", "#6b4f36", "#8a6141", "#8d8a85", "#7a5a3e"))
            for y in range(1, 5):
                if corner: s(a, b, y, "#8f7656")
                elif edge:
                    hole = y >= 2 and r.nextInt(9) == 0
                    if not hole:
                        s(a, b, y, pick("#7a7a7a", "#6f7d5c", "#7a7a7a") if y == 1 else
                          pick("#6b5038", "#6b5038", "#4a3524", "#6f7d5c", "#7a7a7a"))
            if not (not edge and r.nextInt(8) == 0): s(a, b, 5, "#6b5038")
    for y in (1, 2): g.pop((0, 0, y), None)
    for side in (-HW2, HW2): s(side, 3, 2, "#55595e"); g.pop((side, 4, 2), None)
    s(0, 6, 1, "#8a7a64"); s(1, 6, 1, "#c46a3a"); s(-1, 6, 1, "#9aa0a6"); s(3, 6, 1, "#3a3a3e")
    for b in (5, 6): s(-3, b, 1, "#d6b33a"); s(-3, b, 2, "#6b4a2b")
    s(3, 4, 1, "#8f7656"); s(3, 4, 2, "#f5e6b0"); s(-2, 1, 1, "#f5e6b0")
    for c in ((-3, 1), (3, 1), (-3, 6), (3, 6)): s(c[0], c[1], 4, "#e8e8e8")
    s(2, 3, 1, "#e8e8e8")
    return g

fig = plt.figure(figsize=(14, 6.5), dpi=100)
for i, (name, g, hw, W, L, H) in enumerate((("Poor Shack", shack(), 4, 9, 8, 6),
                                            ("Emerald Vault", scene(EMERALD), 5, 11, 10, 6))):
    filled = np.zeros((W, L, H), bool); cols = np.empty((W, L, H), object)
    for (a, b, y), c in g.items():
        if y >= H: continue
        if (a == -hw and y >= 1) or (name == 'Poor Shack' and (y >= 5 or (b == 0 and y >= 1))): continue  # cut away the left wall too
        filled[a + hw, b, y] = True; cols[a + hw, b, y] = c
    ax = fig.add_subplot(1, 2, i + 1, projection="3d")
    ax.voxels(filled, facecolors=cols, edgecolor="#00000022")
    ax.set_box_aspect((W, L, H)); ax.view_init(elev=32, azim=-128); ax.set_axis_off()
    ax.set_title(name, fontsize=16, color="#333")
plt.tight_layout(); plt.savefig("preview_scenes.png", facecolor="#f4f1ea")
