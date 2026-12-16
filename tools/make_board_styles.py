"""Erzeugt Blockstate, Modelle, Item-Modell und Loot-Table für die Stile des
Mini-Schachbretts. Aufruf im Projektordner: python tools/make_board_styles.py

Die Texturen (mini_chessboard_top_<stil>.png, mini_chessboard_side_<stil>.png)
sind von Hand gemacht und werden hier NICHT verändert.
Reihenfolge und Namen müssen zu BoardStyle.java passen."""
import json, os

STYLES = ["classic", "wood", "marble", "tournament", "ice", "nether", "end", "ocean"]
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
ASSETS = os.path.join(ROOT, "assets", "luckychess")


def write(path, data):
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, indent="\t", ensure_ascii=False)
        f.write("\n")


def model(style):
    return f"luckychess:block/mini_chessboard_{style}"


variants = {}
for style in STYLES:
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        v = {"model": model(style)}
        if y:
            v["y"] = y
        variants[f"facing={facing},style={style}"] = v
    # Form kommt aus mini_chessboard.json, hier nur die Texturen
    write(os.path.join(ASSETS, "models", "block", f"mini_chessboard_{style}.json"), {
        "parent": "luckychess:block/mini_chessboard",
        "textures": {
            "top": f"luckychess:block/mini_chessboard_top_{style}",
            "side": f"luckychess:block/mini_chessboard_side_{style}",
            "particle": f"luckychess:block/mini_chessboard_side_{style}",
        },
    })
write(os.path.join(ASSETS, "blockstates", "mini_chessboard.json"), {"variants": variants})

write(os.path.join(ASSETS, "items", "mini_chessboard.json"), {"model": {
    "type": "minecraft:select",
    "property": "minecraft:block_state",
    "block_state_property": "style",
    "cases": [{"when": s, "model": {"type": "minecraft:model", "model": model(s)}} for s in STYLES],
    "fallback": {"type": "minecraft:model", "model": model("classic")},
}})

write(os.path.join(ROOT, "data", "luckychess", "loot_table", "blocks", "mini_chessboard.json"), {
    "type": "minecraft:block",
    "pools": [{
        "rolls": 1,
        "condition": {"type": "minecraft:survives_explosion"},
        "entries": [{
            "type": "minecraft:item",
            "name": "luckychess:mini_chessboard",
            "modifier": [{
                "type": "minecraft:copy_state",
                "block": "luckychess:mini_chessboard",
                "properties": ["style"],
            }],
        }],
    }],
    "random_sequence": "luckychess:blocks/mini_chessboard",
})
