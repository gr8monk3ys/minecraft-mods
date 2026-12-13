"""Copper tube textures, models, blockstates, item models, loot tables and recipes for every age.

Run from anywhere: python3 tools/gen_tube_assets.py. Everything it writes is original art and data; the colours come
from palette.py. Waxed tubes reuse the models and textures of their age, as vanilla waxed copper does.
"""
import json
import pathlib

from palette import COPPER, hex_rgba
from png import write_png

ROOT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources"
ASSETS = ROOT / "assets/speakingtubes"
DATA = ROOT / "data/speakingtubes"
NS = "speakingtubes"
SIZE = 16
LO, HI = 5, 11  # the tube's cross-section, in pixels

# (id prefix, palette name, fleck chance, fleck tones)
AGES = [
    ("", "fresh", 0.06, [("fresh", 0), ("fresh", 3)]),
    ("exposed_", "exposed", 0.12, [("exposed", 0), ("weathered", 2)]),
    ("weathered_", "weathered", 0.16, [("exposed", 2), ("oxidized", 1)]),
    ("oxidized_", "oxidized", 0.12, [("oxidized", 0), ("weathered", 3)]),
]
DIRECTIONS = {
    "north": ([LO, LO, 0], [HI, HI, LO]),
    "south": ([LO, LO, HI], [HI, HI, SIZE]),
    "west": ([0, LO, LO], [LO, HI, HI]),
    "east": ([HI, LO, LO], [SIZE, HI, HI]),
    "down": ([LO, 0, LO], [HI, LO, HI]),
    "up": ([LO, HI, LO], [HI, SIZE, HI]),
}
OPPOSITE = {"north": "south", "south": "north", "west": "east", "east": "west", "down": "up", "up": "down"}
HOLE = hex_rgba("#1E1612")


def noise(x, y, seed):
    value = (x * 73856093) ^ (y * 19349663) ^ ((seed + 1) * 83492791)
    value = (value ^ (value >> 13)) * 1274126177 & 0xFFFFFFFF
    return ((value ^ (value >> 16)) & 0xFFFF) / 0xFFFF


def wall(age_index):
    _, name, chance, tones = AGES[age_index]
    ramp = COPPER[name]
    rows = [[ramp[2] for _ in range(SIZE)] for _ in range(SIZE)]
    for x in range(SIZE):
        for y in range(SIZE):
            # Light from the top: a bright band, the body, then a dark lower edge on every 6-pixel band.
            band = (y - LO) % 6
            rows[y][x] = ramp[1] if band == 0 else ramp[3] if band == 5 else ramp[2]
            # A riveted seam every 8 pixels along the tube.
            if x % 8 == 7:
                rows[y][x] = ramp[3] if band not in (0, 5) else ramp[4]
            if x % 8 == 7 and band == 2:
                rows[y][x] = ramp[0]
            if noise(x, y, age_index) < chance:
                tone_name, tone = tones[int(noise(y, x, age_index + 7) * len(tones)) % len(tones)]
                rows[y][x] = COPPER[tone_name][tone]
    return rows


def mouth(age_index):
    _, name, _, _ = AGES[age_index]
    ramp = COPPER[name]
    rows = wall(age_index)
    for y in range(LO, HI):
        for x in range(LO, HI):
            edge = x in (LO, HI - 1) or y in (LO, HI - 1)
            corner = x in (LO + 1, HI - 2) and y in (LO + 1, HI - 2)
            rows[y][x] = ramp[1] if edge and (x == LO or y == LO) else ramp[3] if edge else ramp[4] if corner else HOLE
    return rows


def write_json(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2) + "\n")


def element(start, end, faces, texture, cull=None):
    return {
        "from": start,
        "to": end,
        "faces": {f: {"texture": texture, **({"cullface": f} if cull and f == cull else {})} for f in faces},
    }


def shared_models():
    """Parents with #wall and #mouth texture slots, so each age only binds textures."""
    models = ASSETS / "models/block"
    for d, (start, end) in DIRECTIONS.items():
        sides = [f for f in DIRECTIONS if f not in (d, OPPOSITE[d])]
        write_json(models / f"tube_arm_{d}.json", {
            "parent": "minecraft:block/block",
            "textures": {"particle": "#wall"},
            "elements": [element(start, end, sides + [d], "#wall", cull=d)],
        })
        for kind in ("wall", "mouth"):
            write_json(models / f"tube_cap_{d}_{kind}.json", {
                "parent": "minecraft:block/block",
                "textures": {"particle": "#wall"},
                "elements": [element([LO, LO, LO], [HI, HI, HI], [d], f"#{kind}")],
            })
    write_json(models / "tube_inventory.json", {
        "parent": "minecraft:block/block",
        "textures": {"particle": "#wall"},
        "elements": [{
            "from": [LO, LO, 0],
            "to": [HI, HI, SIZE],
            "faces": {
                **{f: {"texture": "#wall"} for f in ("east", "west", "up", "down")},
                "north": {"texture": "#mouth"},
                "south": {"texture": "#mouth"},
            },
        }],
        "display": {
            "gui": {"rotation": [30, 45, 0], "scale": [0.9, 0.9, 0.9]},
            "fixed": {"rotation": [0, 90, 0]},
        },
    })


def age_models(prefix):
    models = ASSETS / "models/block"
    textures = {"wall": f"{NS}:block/{prefix}copper_tube", "mouth": f"{NS}:block/{prefix}copper_tube_mouth"}
    names = [f"tube_arm_{d}" for d in DIRECTIONS]
    names += [f"tube_cap_{d}_{k}" for d in DIRECTIONS for k in ("wall", "mouth")]
    names.append("tube_inventory")
    for name in names:
        write_json(models / f"{prefix}copper_{name}.json", {"parent": f"{NS}:block/{name}", "textures": textures})


def blockstate(prefix):
    """Arms where a tube connects. An open side shows a wall, or a hole when the only connection is opposite."""
    parts = []
    for d in DIRECTIONS:
        parts.append({"when": {d: "true"}, "apply": {"model": f"{NS}:block/{prefix}copper_tube_arm_{d}"}})
        only_opposite = {f: ("true" if f == OPPOSITE[d] else "false") for f in DIRECTIONS}
        parts.append({"when": only_opposite, "apply": {"model": f"{NS}:block/{prefix}copper_tube_cap_{d}_mouth"}})
        not_only_opposite = [{d: "false", OPPOSITE[d]: "false"}]
        not_only_opposite += [{d: "false", f: "true"} for f in DIRECTIONS if f not in (d, OPPOSITE[d])]
        wall_model = f"{NS}:block/{prefix}copper_tube_cap_{d}_wall"
        parts.append({"when": {"OR": not_only_opposite}, "apply": {"model": wall_model}})
    return {"multipart": parts}


def loot_table(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{
            "bonus_rolls": 0.0,
            "conditions": [{"condition": "minecraft:survives_explosion"}],
            "entries": [{"type": "minecraft:item", "name": f"{NS}:{block_id}"}],
            "rolls": 1.0,
        }],
        "random_sequence": f"{NS}:blocks/{block_id}",
    }


def main():
    shared_models()
    for index, (prefix, *_rest) in enumerate(AGES):
        write_png(ASSETS / f"textures/block/{prefix}copper_tube.png", wall(index))
        write_png(ASSETS / f"textures/block/{prefix}copper_tube_mouth.png", mouth(index))
        age_models(prefix)
        for waxed in ("", "waxed_"):
            block_id = f"{waxed}{prefix}copper_tube"
            write_json(ASSETS / f"blockstates/{block_id}.json", blockstate(prefix))
            write_json(ASSETS / f"items/{block_id}.json", {
                "model": {"type": "minecraft:model", "model": f"{NS}:block/{prefix}copper_tube_inventory"},
            })
            write_json(DATA / f"loot_table/blocks/{block_id}.json", loot_table(block_id))
        write_json(DATA / f"recipe/waxed_{prefix}copper_tube_from_honeycomb.json", {
            "type": "minecraft:crafting_shapeless",
            "category": "redstone",
            "group": "waxed_copper_tube",
            "ingredients": [f"{NS}:{prefix}copper_tube", "minecraft:honeycomb"],
            "result": {"id": f"{NS}:waxed_{prefix}copper_tube"},
        })
    write_json(DATA / "recipe/copper_tube.json", {
        "type": "minecraft:crafting_shaped",
        "category": "redstone",
        "key": {"I": "minecraft:copper_ingot"},
        "pattern": ["III"],
        "result": {"id": f"{NS}:copper_tube", "count": 6},
    })
    all_ids = [f"{NS}:{w}{p}copper_tube" for p, *_ in AGES for w in ("", "waxed_")]
    write_json(ROOT / "data/minecraft/tags/block/mineable/pickaxe.json", {"values": all_ids})
    write_json(DATA / "tags/block/tubes.json", {"values": all_ids})


if __name__ == "__main__":
    main()
