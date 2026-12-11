"""Erzeugt die 2D-Figurensymbole (48x48) für die 2D-Ansicht des Mini-Brettes.

Die Symbole werden direkt aus den bereinigten Voxel-Modellen in models/ berechnet:
Silhouette von vorn (Springer im Profil), Kanten zwischen Stufen als Linien,
dunkle Umrandung bei Weiß, helle bei Schwarz. Keine fremden Grafiken.
"""
import json, os, sys
from PIL import Image

OUT = sys.argv[1] if len(sys.argv) > 1 else "src/main/resources/assets/luckychess/textures/gui/pieces"
SIZE = 48

COLORS = {
    "white": dict(fill=(242, 234, 216), light=(255, 252, 244), line=(150, 138, 120), outline=(28, 26, 30)),
    "black": dict(fill=(52, 50, 58), light=(84, 82, 92), line=(128, 126, 138), outline=(225, 222, 214)),
}

def voxels(name):
    m = json.load(open(f"models/{name}.bbmodel", encoding="utf-8"))
    v = set()
    for e in m["elements"]:
        (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]
        for x in range(int(x0), int(x1)):
            for y in range(int(y0), int(y1)):
                for z in range(int(z0), int(z1)):
                    v.add((x, y, z))
    return v

def icon(name, color):
    v = voxels(name)
    if name == "knight":
        # Profil: Blick entlang X, Kopf nach links
        pts = {(z, y, x) for x, y, z in v}
    else:
        pts = {(x, y, z) for x, y, z in v}
    depth = {}
    for a, y, d in pts:
        depth[(a, y)] = max(depth.get((a, y), -99), d)
    xs = [k[0] for k in depth]; ys = [k[1] for k in depth]
    w = (max(xs) - min(xs) + 1) * 2  # Spalten doppelt breit -> kräftigere Symbole
    h = max(ys) - min(ys) + 1
    scale = 1
    while (w * (scale + 1) <= SIZE - 4 and h * (scale + 1) <= SIZE - 4):
        scale += 1
    c = COLORS[color]
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    ox = (SIZE - w * scale) // 2
    oy = SIZE - 2 - h * scale
    filled = set()
    for (a, y), d in depth.items():
        col = (a - min(xs)) * 2
        row = max(ys) - y
        # Linie, wo die Tiefe zum Nachbarn oben/links springt (Stufen des Modells)
        up = depth.get((a, y + 1)); left = depth.get((a - 1, y))
        edge = (up is not None and abs(up - d) >= 2) or (left is not None and abs(left - d) >= 2)
        rgb = c["line"] if edge else (c["light"] if d >= 6 else c["fill"])
        for cx in range(2):
            for sx in range(scale):
                for sy in range(scale):
                    px, py = ox + (col + cx) * scale + sx, oy + row * scale + sy
                    img.putpixel((px, py), rgb + (255,))
                    filled.add((px, py))
    # Umrandung (1 Pixel, auch diagonal)
    for (px, py) in list(filled):
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                q = (px + dx, py + dy)
                if q not in filled and 0 <= q[0] < SIZE and 0 <= q[1] < SIZE:
                    img.putpixel(q, c["outline"] + (255,))
    return img

os.makedirs(OUT, exist_ok=True)
sheet = Image.new("RGBA", (SIZE * 6, SIZE * 2), (128, 128, 128, 255))
for i, n in enumerate(["pawn", "knight", "bishop", "rook", "queen", "king"]):
    for j, col in enumerate(["white", "black"]):
        im = icon(n, col)
        im.save(f"{OUT}/{col}_{n}.png")
        sheet.alpha_composite(im, (i * SIZE, j * SIZE))
if len(sys.argv) > 2:
    sheet.resize((SIZE * 12, SIZE * 4), Image.NEAREST).save(sys.argv[2])
