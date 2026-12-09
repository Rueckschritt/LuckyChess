"""Rendert das Mod-Icon (128x128) aus den bereinigten Modellen in models/."""
import json, math, sys
from PIL import Image, ImageDraw, ImageFilter

S = 1024  # intern groß rendern, dann verkleinern (Kantenglättung)

def load(name):
    m = json.load(open(f"models/{name}.bbmodel", encoding="utf-8"))
    vox = set()
    for e in m["elements"]:
        (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]
        for x in range(x0, x1):
            for y in range(y0, y1):
                for z in range(z0, z1):
                    vox.add((x, y, z))
    return vox

YAW, PITCH = math.radians(55), math.radians(20)
def proj(p):
    x, y, z = p
    rx = x * math.cos(YAW) + z * math.sin(YAW)
    rz = -x * math.sin(YAW) + z * math.cos(YAW)
    ry = y * math.cos(PITCH) - rz * math.sin(PITCH)
    depth = rz * math.cos(PITCH) + y * math.sin(PITCH)
    return rx, ry, depth

FACES = {  # Richtung: (Nachbar, Eckpunkte relativ, Helligkeit)
    "up": ((0, 1, 0), [(0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)], 1.0),
    "south": ((0, 0, 1), [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)], 0.80),
    "north": ((0, 0, -1), [(0, 0, 0), (1, 0, 0), (1, 1, 0), (0, 1, 0)], 0.80),
    "west": ((-1, 0, 0), [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)], 0.62),
    "east": ((1, 0, 0), [(1, 0, 0), (1, 0, 1), (1, 1, 1), (1, 1, 0)], 0.62),
}

def faces(vox, base, offset, scale, ox, oy):
    out = []
    for (x, y, z) in vox:
        for name, (n, corners, light) in FACES.items():
            if (x + n[0], y + n[1], z + n[2]) in vox:
                continue
            pts = [proj((x + cx + offset[0], y + cy + offset[1], z + cz + offset[2])) for cx, cy, cz in corners]
            depth = sum(p[2] for p in pts) / 4
            poly = [(ox + p[0] * scale, oy - p[1] * scale) for p in pts]
            col = tuple(int(c * light) for c in base)
            out.append((depth, poly, col))
    return out

img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
d = ImageDraw.Draw(img)
# abgerundetes Quadrat mit Schachbrettmuster
mask = Image.new("L", (S, S), 0)
ImageDraw.Draw(mask).rounded_rectangle((0, 0, S - 1, S - 1), radius=180, fill=255)
bg = Image.new("RGBA", (S, S))
bd = ImageDraw.Draw(bg)
n = 6
for i in range(n):
    for j in range(n):
        c = (118, 150, 86) if (i + j) % 2 else (238, 238, 210)
        bd.rectangle((i * S / n, j * S / n, (i + 1) * S / n, (j + 1) * S / n), fill=c)
bg = Image.blend(bg, Image.new("RGBA", (S, S), (30, 34, 42, 255)), 0.55)
img.paste(bg, (0, 0), mask)

scale = 17
# Schatten
sh = Image.new("RGBA", (S, S), (0, 0, 0, 0))
ImageDraw.Draw(sh).ellipse((S * 0.14, S * 0.78, S * 0.90, S * 0.94), fill=(0, 0, 0, 120))
img.alpha_composite(sh.filter(ImageFilter.GaussianBlur(24)))
# erst der schwarze König (hinten links), dann der weiße Springer (vorne rechts)
for name, col, ox, oy in (("king", (70, 68, 78), S * 0.36, S * 0.82), ("knight", (245, 238, 222), S * 0.62, S * 0.88)):
    layer = faces(load(name), col, (0, 0, 0), scale, ox, oy)
    layer.sort(key=lambda t: t[0])
    d = ImageDraw.Draw(img)
    for _, poly, c in layer:
        d.polygon(poly, fill=c + (255,), outline=c + (255,))
out = img.resize((128, 128), Image.LANCZOS)
out.save(sys.argv[1])
img.resize((512, 512), Image.LANCZOS).save(sys.argv[2])
