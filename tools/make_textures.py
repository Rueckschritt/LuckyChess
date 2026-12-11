"""Erzeugt die Texturen der Mod (Figuren, Mini-Schachbrett, Icon)."""
import os, random, sys
from PIL import Image, ImageDraw

out = sys.argv[1]
rnd = random.Random(42)

# Figuren: fast weiß mit leichter Marmor-Körnung; die Farbe kommt per Tönung im Renderer
img = Image.new("RGBA", (64, 64))
for x in range(64):
    for y in range(64):
        v = 236 + rnd.randint(-10, 12)
        v = max(0, min(255, v))
        img.putpixel((x, y), (v, v, v, 255))
img.save(os.path.join(out, "textures/entity/chess_piece.png"))

# Mini-Schachbrett oben: 4px Holzrand + 8x8 Felder à 7px (64x64)
wood_dark, wood_light = (92, 58, 33), (120, 78, 45)
top = Image.new("RGBA", (64, 64), wood_dark + (255,))
d = ImageDraw.Draw(top)
for x in range(64):
    for y in range(64):
        if x < 4 or y < 4 or x >= 60 or y >= 60:
            n = rnd.randint(-8, 8)
            c = wood_light if (x in (0, 63) or y in (0, 63)) else wood_dark
            top.putpixel((x, y), tuple(max(0, min(255, v + n)) for v in c) + (255,))
for c in range(8):
    for r in range(8):
        # a1 liegt bei Ausrichtung "Norden" oben rechts und ist dunkel
        dark = (c + r) % 2 == 1
        # mittlere Holztöne: schwarze UND weiße Figuren heben sich gut ab
        base = (150, 110, 72) if dark else (232, 220, 190)
        for x in range(4 + c * 7, 4 + c * 7 + 7):
            for y in range(4 + r * 7, 4 + r * 7 + 7):
                n = rnd.randint(-5, 5)
                top.putpixel((x, y), tuple(max(0, min(255, v + n)) for v in base) + (255,))
top.save(os.path.join(out, "textures/block/mini_chessboard_top.png"))

# Seiten/Unterseite: dunkles Holz mit Maserung
side = Image.new("RGBA", (16, 16))
for x in range(16):
    for y in range(16):
        n = rnd.randint(-10, 10) + (8 if y % 5 == 0 else 0)
        side.putpixel((x, y), tuple(max(0, min(255, v + n)) for v in wood_dark) + (255,))
side.save(os.path.join(out, "textures/block/mini_chessboard_side.png"))
