"""Draw the living root textures and write the block's models, states, item, loot and language files.

The roots are drawn as wandering strands with a fixed seed, so the art is original and the script always writes the
same files. Run from the mod's folder: python3 tools/gen_assets.py
"""
import json
import math
import pathlib
import random

from png import write_png

SIZE = 16
MOD = "rootbridges"
RES = pathlib.Path("src/main/resources")
ASSETS = RES / "assets" / MOD
CLEAR = (0, 0, 0, 0)
BARK = [(74, 54, 42), (96, 71, 54), (119, 90, 67), (143, 112, 84)]
MOSS = [(84, 104, 48), (106, 129, 58)]


def blank():
    return [[CLEAR] * SIZE for _ in range(SIZE)]


def strand(px, rng, x, width, wander, shade):
    """One root running down the tile. It leaves where it came in, so neighbouring blocks join up."""
    phase = rng.random() * math.tau
    turns = rng.choice((1, 1, 2))
    for y in range(SIZE):
        bend = math.sin(phase + y / SIZE * math.tau * turns) - math.sin(phase)
        left = x + wander * bend
        for i in range(width):
            col = round(left + i) % SIZE
            tone = shade + (1 if i == 0 else -1 if i == width - 1 and width > 1 else 0)
            if rng.random() < 0.12:
                tone -= 1
            px[y][col] = (*BARK[max(0, min(3, tone))], 255)


def crossing(px, rng, y, shade, chance):
    """A thin rootlet going across, tying the strands together."""
    phase = rng.random() * math.tau
    for x in range(SIZE):
        if rng.random() < chance:
            row = round(y + 1.6 * math.sin(phase + x / SIZE * math.tau)) % SIZE
            px[row][x] = (*BARK[max(0, min(3, shade))], 255)


def moss(px, rng, amount):
    for _ in range(amount):
        x, y = rng.randrange(SIZE), rng.randrange(SIZE)
        for dx, dy in ((0, 0), (1, 0), (0, 1)):
            if px[(y + dy) % SIZE][(x + dx) % SIZE] != CLEAR:
                px[(y + dy) % SIZE][(x + dx) % SIZE] = (*rng.choice(MOSS), 255)


def mat(age):
    rng = random.Random(40 + age)
    px = blank()
    if age == 0:
        for x in (1, 6, 11):
            strand(px, rng, x, 1, 1.6, 2)
        crossing(px, rng, 5, 1, 0.55)
        crossing(px, rng, 12, 1, 0.55)
    elif age == 1:
        for y in (2, 7, 13):
            crossing(px, rng, y, 0, 0.9)
        for x in (0, 3, 6, 9, 12):
            strand(px, rng, x, 2, 1.4, 1 + x % 2)
        moss(px, rng, 3)
    else:
        for y in range(SIZE):
            for x in range(SIZE):
                px[y][x] = (*BARK[0], 255)
        for y in (3, 8, 14):
            crossing(px, rng, y, 1, 0.9)
        for x in (0, 4, 8, 12):
            strand(px, rng, x, 3, 1.2, 1 + (x // 4) % 2)
        moss(px, rng, 9)
    return px


def turned(px):
    return [[px[x][y] for x in range(SIZE)] for y in range(SIZE)]


def end(age):
    """The cut end: a cluster of round root ends."""
    rng = random.Random(70 + age)
    px = blank()
    spots = {0: 5, 1: 12, 2: 26}[age]
    if age == 2:
        px = [[(*BARK[0], 255)] * SIZE for _ in range(SIZE)]
    for _ in range(spots):
        x, y = rng.randrange(SIZE), rng.randrange(SIZE)
        for dx in range(2):
            for dy in range(2):
                px[(y + dy) % SIZE][(x + dx) % SIZE] = (*BARK[3 if dx == dy == 0 else 2], 255)
    return px


def hanging():
    """Rootlets hanging under a knitted mat, drawn from the top down."""
    rng = random.Random(9)
    px = blank()
    for x in (2, 5, 7, 11, 14):
        col, length = x, rng.randrange(4, 10)
        for y in range(length):
            if rng.random() < 0.25:
                col = max(0, min(SIZE - 1, col + rng.choice((-1, 1))))
            px[y][col] = (*BARK[2 if y < length - 2 else 1], 255)
    return px


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent="\t") + "\n")


def box(frm, to, faces):
    return {"from": frm, "to": to, "faces": faces}


def flat_model(name, depth):
    """A mat running north to south, its top level with the block's."""
    low = 16 - depth
    mat_face = {"texture": "#mat", "uv": [0, 0, 16, 16]}
    side = {"texture": "#side", "uv": [0, 0, 16, depth]}
    tip = {"texture": "#end", "uv": [0, 0, 16, depth]}
    faces = {
        "up": {**mat_face, "cullface": "up"}, "down": mat_face,
        "east": {**side, "cullface": "east"}, "west": {**side, "cullface": "west"},
        "north": {**tip, "cullface": "north"}, "south": {**tip, "cullface": "south"},
    }
    elements = [box([0, low, 0], [16, 16, 16], faces)]
    if depth > 2:
        down = {"texture": "#hang", "uv": [0, 0, 16, 16]}
        elements.append(box([0, low - 16, 5], [16, low, 5], {"north": down, "south": down}))
        elements.append(box([11, low - 16, 0], [11, low, 16], {"east": down, "west": down}))
    return elements


def post_model(reach):
    low, high = 8 - reach, 8 + reach
    side = {"texture": "#mat", "uv": [low, 0, high, 16]}
    tip = {"texture": "#end", "uv": [low, low, high, high]}
    faces = {d: side for d in ("north", "south", "east", "west")}
    faces.update({"up": {**tip, "cullface": "up"}, "down": {**tip, "cullface": "down"}})
    return [box([low, 0, low], [high, 16, high], faces)]


def main():
    names = ("thin", "knitted", "thick")
    for age, name in enumerate(names):
        px = mat(age)
        write_png(ASSETS / f"textures/block/living_root_{name}.png", px)
        write_png(ASSETS / f"textures/block/living_root_{name}_side.png", turned(px))
        write_png(ASSETS / f"textures/block/living_root_{name}_end.png", end(age))
    write_png(ASSETS / "textures/block/living_root_hanging.png", hanging())

    variants = {}
    for age, (name, depth, reach) in enumerate(zip(names, (2, 5, 8), (2, 4, 6), strict=True)):
        textures = {
            "particle": f"{MOD}:block/living_root_thick",
            "mat": f"{MOD}:block/living_root_{name}",
            "side": f"{MOD}:block/living_root_{name}_side",
            "end": f"{MOD}:block/living_root_{name}_end",
            "hang": f"{MOD}:block/living_root_hanging",
        }
        parent = {"parent": "minecraft:block/block", "ambientocclusion": age == 2, "textures": textures}
        write(ASSETS / f"models/block/living_root_{name}.json", {**parent, "elements": flat_model(name, depth)})
        write(ASSETS / f"models/block/living_root_{name}_post.json", {**parent, "elements": post_model(reach)})
        variants[f"age={age},axis=z"] = {"model": f"{MOD}:block/living_root_{name}"}
        variants[f"age={age},axis=x"] = {"model": f"{MOD}:block/living_root_{name}", "y": 90}
        variants[f"age={age},axis=y"] = {"model": f"{MOD}:block/living_root_{name}_post"}
    write(ASSETS / "blockstates/living_root.json", {"variants": variants})
    item = {"type": "minecraft:model", "model": f"{MOD}:block/living_root_thick"}
    write(ASSETS / "items/living_root.json", {"model": item})
    write(ASSETS / "lang/en_us.json", {
        "block.rootbridges.living_root": "Living Root",
        "gamerule.rootbridges.growth_speed": "How fast living roots creep, thicken and mend, in percent",
    })

    thick = {"type": "minecraft:match_block", "blocks": f"{MOD}:living_root", "state": {"age": "2"}}
    write(RES / f"data/{MOD}/loot_table/blocks/living_root.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1, "condition": thick,
            "entries": [{"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": f"{MOD}:living_root", "condition": "minecraft:tool/can_silk_touch"},
                {"type": "minecraft:item", "name": "minecraft:mangrove_roots",
                 "condition": {"type": "minecraft:survives_explosion"}},
            ]}],
        }],
        "random_sequence": f"{MOD}:blocks/living_root",
    })
    write(RES / "data/minecraft/tags/block/mineable/axe.json", {"values": [f"{MOD}:living_root"]})


if __name__ == "__main__":
    main()
