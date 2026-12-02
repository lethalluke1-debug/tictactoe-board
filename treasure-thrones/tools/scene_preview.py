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

fig = plt.figure(figsize=(14, 6.5), dpi=100)
for i, (name, pal) in enumerate((("Emerald Vault", EMERALD), ("Frost Palace", FROST))):
    g = scene(pal)
    W, L, H = 11, 10, 6
    filled = np.zeros((W, L, H), bool); cols = np.empty((W, L, H), object)
    for (a, b, y), c in g.items():
        if a == -HW and y >= 1: continue  # cut away the left wall too
        filled[a + HW, b, y] = True; cols[a + HW, b, y] = c
    ax = fig.add_subplot(1, 2, i + 1, projection="3d")
    ax.voxels(filled, facecolors=cols, edgecolor="#00000022")
    ax.set_box_aspect((W, L, H)); ax.view_init(elev=32, azim=-128); ax.set_axis_off()
    ax.set_title(name, fontsize=16, color="#333")
plt.tight_layout(); plt.savefig("preview_scenes.png", facecolor="#f4f1ea")
