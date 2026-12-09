"""
Konvertiert die Blockbench-Modelle (.bbmodel, Format "free") der Schachfiguren
in Minecraft-Entity-Modelle (Java-LayerDefinition) und schreibt bereinigte
.bbmodel-Dateien zurück.

Schritte:
 1. Alle Würfel (inkl. 90°-Drehungen) werden in ein 1-Pixel-Voxelgitter gerastert.
    -> doppelte / überlappende Würfel verschwinden automatisch.
 2. Lücken schließen: eingeschlossene Löcher pro Ebene werden gefüllt; bei
    spiegelsymmetrischen Figuren wird links/rechts angeglichen (nur auffüllen).
 3. Figur mittig auf das Feld setzen (Mitte X/Z = 0, Unterkante Y = 0).
 4. Voxel werden gierig zu möglichst wenigen Boxen zusammengefasst, verdeckte
    Flächen werden weggelassen (saubere UVs, weniger Polygone).
 5. Zusätzlich wird ein König im selben Stil gebaut (aus der Dame abgeleitet,
    etwas höher, mit Kreuz).

Aufruf: python tools/convert_models.py <ordner mit .bbmodel> <projektordner>
"""
import json, math, os, sys, uuid, base64, struct, zlib

PIECES = [  # (Datei, interner Name, symmetrisch angleichen?)
    ("bauer.bbmodel", "pawn", True),
    ("chess.bbmodel", "rook", True),
    ("leufer.bbmodel", "bishop", False),   # Läufer hat absichtlich einen schrägen Schlitz
    ("springer.bbmodel", "knight", True),
    ("dame.bbmodel", "queen", True),
]


def rot(p, o, r):
    """Dreht Punkt p um Ursprung o mit Blockbench-Euler-Winkeln (nur 90°-Schritte)."""
    x, y, z = p[0] - o[0], p[1] - o[1], p[2] - o[2]
    rx, ry, rz = [math.radians(a) for a in r]
    c, s = round(math.cos(rx)), round(math.sin(rx)); y, z = y * c - z * s, y * s + z * c
    c, s = round(math.cos(ry)), round(math.sin(ry)); x, z = x * c + z * s, -x * s + z * c
    c, s = round(math.cos(rz)), round(math.sin(rz)); x, y = x * c - y * s, x * s + y * c
    return (x + o[0], y + o[1], z + o[2])


def voxelize(path):
    m = json.load(open(path, encoding="utf-8"))
    vox, overlap = set(), 0
    for e in m["elements"]:
        if e.get("type", "cube") != "cube" or not e.get("export", True):
            continue
        fr, to, o = e["from"], e["to"], e.get("origin", [0, 0, 0])
        r = e.get("rotation", [0, 0, 0])
        pts = [rot((a, b, c), o, r) for a in (fr[0], to[0]) for b in (fr[1], to[1]) for c in (fr[2], to[2])]
        lo = [round(min(p[i] for p in pts)) for i in range(3)]
        hi = [round(max(p[i] for p in pts)) for i in range(3)]
        for x in range(lo[0], hi[0]):
            for y in range(lo[1], hi[1]):
                for z in range(lo[2], hi[2]):
                    if (x, y, z) in vox:
                        overlap += 1
                    vox.add((x, y, z))
    return vox, overlap, len(m["elements"])


def fill_enclosed(vox):
    """Füllt pro Y-Ebene alle leeren Zellen, die von außen nicht erreichbar sind."""
    added = 0
    ys = {v[1] for v in vox}
    for y in ys:
        layer = {(v[0], v[2]) for v in vox if v[1] == y}
        x0, x1 = min(p[0] for p in layer) - 1, max(p[0] for p in layer) + 1
        z0, z1 = min(p[1] for p in layer) - 1, max(p[1] for p in layer) + 1
        outside, stack = set(), [(x0, z0)]
        while stack:
            p = stack.pop()
            if p in outside or p in layer or not (x0 <= p[0] <= x1 and z0 <= p[1] <= z1):
                continue
            outside.add(p)
            stack += [(p[0] + 1, p[1]), (p[0] - 1, p[1]), (p[0], p[1] + 1), (p[0], p[1] - 1)]
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if (x, z) not in layer and (x, z) not in outside:
                    vox.add((x, y, z)); added += 1
    return added


def symmetrize_x(vox):
    """Gleicht links/rechts an (x <-> -1-x). Es wird nur aufgefüllt, nie entfernt."""
    before = len(vox)
    vox |= {(-1 - x, y, z) for (x, y, z) in vox}
    return len(vox) - before


def center(vox):
    xs = [v[0] for v in vox]; zs = [v[2] for v in vox]; ys = [v[1] for v in vox]
    # Mitte der Grundplatte (unterste Ebene) bestimmt die Ausrichtung auf dem Feld
    base = [v for v in vox if v[1] == min(ys)]
    bx = (min(v[0] for v in base) + max(v[0] for v in base) + 1) / 2
    bz = (min(v[2] for v in base) + max(v[2] for v in base) + 1) / 2
    dx, dz, dy = -int(math.floor(bx)), -int(math.floor(bz)), -min(ys)
    return {(x + dx, y + dy, z + dz) for (x, y, z) in vox}


def make_king(queen):
    """König: Fuß + Körper der Dame, Hals zwei Pixel länger, flache Krone mit Kreuz."""
    layer = lambda y: {(v[0], v[2]) for v in queen if v[1] == y}
    src = list(range(0, 12)) + [10, 11] + list(range(12, 27)) + [27, 28, 29]
    king = set()
    for ny, sy in enumerate(src):
        for (x, z) in layer(sy):
            king.add((x, ny, z))
    top = len(src)
    # kleiner Sockel für das Kreuz (4x4)
    for x in range(-2, 2):
        for z in range(-2, 2):
            king.add((x, top, z))
    top += 1
    # Kreuz: senkrechter Balken 2x2, 8 hoch; Querbalken 6 breit, 2 hoch
    for y in range(top, top + 8):
        for x in (-1, 0):
            for z in (-1, 0):
                king.add((x, y, z))
    for y in (top + 4, top + 5):
        for x in range(-3, 3):
            for z in (-1, 0):
                king.add((x, y, z))
    return king


def greedy_boxes(vox):
    """Fasst Voxel zu achsenparallelen Boxen zusammen (x, dann z, dann y)."""
    left = set(vox)
    boxes = []
    for v in sorted(vox, key=lambda p: (p[1], p[2], p[0])):
        if v not in left:
            continue
        x0, y0, z0 = v
        x1 = x0 + 1
        while (x1, y0, z0) in left:
            x1 += 1
        z1 = z0 + 1
        while all((x, y0, z1) in left for x in range(x0, x1)):
            z1 += 1
        y1 = y0 + 1
        while all((x, y1, z) in left for x in range(x0, x1) for z in range(z0, z1)):
            y1 += 1
        for x in range(x0, x1):
            for y in range(y0, y1):
                for z in range(z0, z1):
                    left.discard((x, y, z))
        boxes.append((x0, y0, z0, x1, y1, z1))
    return boxes


def visible_faces(box, vox):
    """Liefert die Seiten einer Box, die nicht komplett von anderen Voxeln verdeckt sind."""
    x0, y0, z0, x1, y1, z1 = box
    faces = []
    def covered(cells):
        return all(c in vox for c in cells)
    if not covered([(x, y0 - 1, z) for x in range(x0, x1) for z in range(z0, z1)]): faces.append("DOWN")
    if not covered([(x, y1, z) for x in range(x0, x1) for z in range(z0, z1)]): faces.append("UP")
    if not covered([(x, y, z0 - 1) for x in range(x0, x1) for y in range(y0, y1)]): faces.append("NORTH")
    if not covered([(x, y, z1) for x in range(x0, x1) for y in range(y0, y1)]): faces.append("SOUTH")
    if not covered([(x0 - 1, y, z) for y in range(y0, y1) for z in range(z0, z1)]): faces.append("WEST")
    if not covered([(x1, y, z) for y in range(y0, y1) for z in range(z0, z1)]): faces.append("EAST")
    return faces


def white_png(size=16):
    """Weiße PNG-Textur als Data-URL (für die bereinigten .bbmodel-Dateien)."""
    raw = b"".join(b"\x00" + b"\xff\xff\xff\xff" * size for _ in range(size))
    def chunk(t, d):
        return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0)) \
        + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b"")
    return "data:image/png;base64," + base64.b64encode(png).decode()


def write_bbmodel(path, name, boxes):
    elements = []
    for (x0, y0, z0, x1, y1, z1) in boxes:
        uv = lambda a, b: [0, 0, a, b]
        w, h, d = x1 - x0, y1 - y0, z1 - z0
        elements.append({
            "name": "cube", "box_uv": False, "rescale": False, "locked": False,
            "from": [x0, y0, z0], "to": [x1, y1, z1], "autouv": 0, "color": 0,
            "origin": [0, 0, 0], "type": "cube", "uuid": str(uuid.uuid4()),
            "faces": {
                "north": {"uv": uv(w, h), "texture": 0}, "south": {"uv": uv(w, h), "texture": 0},
                "east": {"uv": uv(d, h), "texture": 0}, "west": {"uv": uv(d, h), "texture": 0},
                "up": {"uv": uv(w, d), "texture": 0}, "down": {"uv": uv(w, d), "texture": 0},
            },
        })
    model = {
        "meta": {"format_version": "5.0", "model_format": "free", "box_uv": False},
        "name": name, "resolution": {"width": 64, "height": 64},
        "elements": elements, "outliner": [e["uuid"] for e in elements],
        "textures": [{"name": name + ".png", "id": "0", "width": 16, "height": 16,
                      "uv_width": 64, "uv_height": 64, "uuid": str(uuid.uuid4()), "source": white_png()}],
    }
    with open(path, "w", encoding="utf-8") as f:
        json.dump(model, f, indent=1)


def java_class(models):
    out = []
    out.append("package de.luckychess.client.model;\n")
    out.append("import java.util.EnumSet;\n")
    out.append("import net.minecraft.client.model.geom.PartPose;")
    out.append("import net.minecraft.client.model.geom.builders.CubeListBuilder;")
    out.append("import net.minecraft.client.model.geom.builders.LayerDefinition;")
    out.append("import net.minecraft.client.model.geom.builders.MeshDefinition;")
    out.append("import net.minecraft.core.Direction;\n")
    out.append("/**")
    out.append(" * AUTOMATISCH ERZEUGT von tools/convert_models.py – nicht von Hand ändern!")
    out.append(" * <p>")
    out.append(" * Entity-Modelle der Schachfiguren, umgewandelt aus den Blockbench-Dateien.")
    out.append(" * Einheiten sind Pixel (1/16 Block), Y zeigt nach oben, die Figur steht mittig")
    out.append(" * auf (0, 0, 0) und \"schaut\" nach +Z (Süden). Verdeckte Flächen sind weggelassen.")
    out.append(" */")
    out.append("public final class PieceModels {")
    out.append("\tprivate PieceModels() {}\n")
    out.append("\t/** Texturgröße: alle Boxen benutzen dieselbe einfarbige Textur. */")
    out.append("\tpublic static final int TEX_SIZE = 64;\n")
    for name, boxes, vox in models:
        ys = [v[1] for v in vox]
        out.append(f"\t/** Höhe der Figur \"{name}\" in Pixeln. */")
        out.append(f"\tpublic static final int HEIGHT_{name.upper()} = {max(ys) + 1};\n")
    for name, boxes, vox in models:
        out.append(f"\t/** {name}: {len(boxes)} Boxen. */")
        out.append(f"\tpublic static LayerDefinition {name}() {{")
        out.append("\t\tCubeListBuilder b = CubeListBuilder.create().texOffs(0, 0);")
        for box in boxes:
            x0, y0, z0, x1, y1, z1 = box
            faces = visible_faces(box, vox)
            if not faces:
                continue
            fs = ", ".join("Direction." + f for f in faces)
            out.append(f"\t\tb.addBox({x0}f, {y0}f, {z0}f, {x1 - x0}f, {y1 - y0}f, {z1 - z0}f, EnumSet.of({fs}));")
        out.append("\t\tMeshDefinition mesh = new MeshDefinition();")
        out.append("\t\tmesh.getRoot().addOrReplaceChild(\"piece\", b, PartPose.ZERO);")
        out.append("\t\treturn LayerDefinition.create(mesh, TEX_SIZE, TEX_SIZE);")
        out.append("\t}\n")
    out.append("}")
    return "\n".join(out) + "\n"


def main():
    src, proj = sys.argv[1], sys.argv[2]
    models = []
    queen = None
    for fname, name, sym in PIECES:
        vox, overlap, n = voxelize(os.path.join(src, fname))
        filled = fill_enclosed(vox)
        mirrored = symmetrize_x(vox) if sym else 0
        vox = center(vox)
        boxes = greedy_boxes(vox)
        print(f"{fname:16s} -> {name:6s}: {n} Würfel, {overlap} doppelte Voxel entfernt, "
              f"{filled} Löcher + {mirrored} Symmetrie-Lücken gefüllt -> {len(boxes)} Boxen, "
              f"Höhe {max(v[1] for v in vox) + 1}px")
        models.append((name, boxes, vox))
        if name == "queen":
            queen = vox
    king = center(make_king(queen))
    kb = greedy_boxes(king)
    print(f"{'(neu)':16s} -> king  : {len(kb)} Boxen, Höhe {max(v[1] for v in king) + 1}px")
    models.append(("king", kb, king))

    jdir = os.path.join(proj, "src/client/java/de/luckychess/client/model")
    os.makedirs(jdir, exist_ok=True)
    with open(os.path.join(jdir, "PieceModels.java"), "w", encoding="utf-8") as f:
        f.write(java_class(models))
    bdir = os.path.join(proj, "models")
    os.makedirs(bdir, exist_ok=True)
    for name, boxes, vox in models:
        write_bbmodel(os.path.join(bdir, name + ".bbmodel"), name, boxes)


if __name__ == "__main__":
    main()
