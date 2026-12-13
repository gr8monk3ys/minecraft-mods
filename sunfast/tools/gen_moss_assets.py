"""Writes trunk moss's texture, models, block state, item, loot table and strings.

The texture is drawn here from scratch (an original pattern: soft clumps of three greens), so no Mojang pixels are used.
Run from anywhere: python3 tools/gen_moss_assets.py
"""

import json

from gen_fade_assets import ASSETS, DATA, NS, write_json
from png import write_png

SIZE = 16
# Dark, mid and light moss greens.
GREENS = [(52, 84, 38), (78, 116, 52), (112, 148, 70)]
FACES = {"north": 0, "east": 90, "south": 180, "west": 270}


def noise(x, y, seed):
    """A small deterministic hash in 0..1, so the texture is the same every run."""
    n = (x * 374761393 + y * 668265263 + seed * 2147483647) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return (n ^ (n >> 16)) / 0xFFFFFFFF


def texture():
    rows = []
    for y in range(SIZE):
        row = []
        for x in range(SIZE):
            # Clumps: a coarse 4x4 cell decides whether moss is there, fine noise roughens the edges.
            cell = noise(x // 4, y // 4, 1)
            fine = noise(x, y, 2)
            if cell * 0.6 + fine * 0.4 > 0.42:
                shade = GREENS[min(2, int(noise(x, y, 3) * 3))]
                row.append(shade + (255,))
            else:
                row.append((0, 0, 0, 0))
        rows.append(row)
    return rows


def main():
    write_png(ASSETS / "textures/block/trunk_moss.png", texture())
    write_json(ASSETS / "models/block/trunk_moss.json", {
        "ambientocclusion": False,
        "textures": {"particle": f"{NS}:block/trunk_moss", "moss": f"{NS}:block/trunk_moss"},
        "elements": [{
            "from": [0, 0, 0.1],
            "to": [16, 16, 0.1],
            "shade": False,
            "faces": {
                "north": {"uv": [16, 0, 0, 16], "texture": "#moss"},
                "south": {"uv": [0, 0, 16, 16], "texture": "#moss"},
            },
        }],
    })
    write_json(ASSETS / "models/item/trunk_moss.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": f"{NS}:block/trunk_moss"},
    })
    model = f"{NS}:block/trunk_moss"
    parts = [
        {"when": {face: "true"}, "apply": {"model": model, "y": y} if y else {"model": model}}
        for face, y in FACES.items()
    ]
    write_json(ASSETS / "blockstates/trunk_moss.json", {"multipart": parts})
    item_model = {"type": "minecraft:model", "model": f"{NS}:item/trunk_moss"}
    write_json(ASSETS / "items/trunk_moss.json", {"model": item_model})
    # Like glow lichen: only shears take it, one item per face, fewer from explosions.
    face_counts = [{
        "function": "minecraft:set_count",
        "add": True,
        "count": 1.0,
        "conditions": [{
            "condition": "minecraft:block_state_property", "block": f"{NS}:trunk_moss", "properties": {face: "true"},
        }],
    } for face in FACES]
    write_json(DATA / "loot_table/blocks/trunk_moss.json", {
        "type": "minecraft:block",
        "pools": [{
            "bonus_rolls": 0.0,
            "conditions": [{"condition": "minecraft:match_tool", "predicate": {"items": "minecraft:shears"}}],
            "entries": [{
                "type": "minecraft:item",
                "name": f"{NS}:trunk_moss",
                "functions": face_counts + [
                    {"function": "minecraft:set_count", "add": True, "count": -1.0},
                    {"function": "minecraft:explosion_decay"},
                ],
            }],
            "rolls": 1.0,
        }],
        "random_sequence": f"{NS}:blocks/trunk_moss",
    })
    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text())
    lang.update({
        f"block.{NS}.trunk_moss": "Trunk Moss",
        f"gamerule.{NS}.fading": "Dyed wool and carpet fade in the sun",
        f"gamerule.{NS}.fade_speed": "How fast wool and carpet fade, in percent",
        f"gamerule.{NS}.north_moss": "Moss, lichen, vines and snow favour north faces",
    })
    write_json(lang_path, dict(sorted(lang.items())))


if __name__ == "__main__":
    main()
