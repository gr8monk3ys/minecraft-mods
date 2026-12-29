"""Draw the prints and write the block's models, states, tags and language file.

Every print is a see-through dark hollow with a pale lower lip, so one drawing reads on all 16 concretes. They are drawn
from the rows below, so the art is original. Run from the mod's folder: python3 tools/gen_assets.py
"""
import json
import pathlib

from png import write_png

MOD = "freshpour"
RES = pathlib.Path("src/main/resources")
ASSETS = RES / "assets" / MOD
HOLLOW = (16, 16, 20, 125)
DEEP = (10, 10, 14, 165)
LIP = (255, 255, 255, 80)

# Each stamp points up (north). # is the hollow and @ its deepest part.
STAMPS = {
    "boots": ["##.", "###", "@##", "@##", "...", "@##", "@@#"],
    "paws": ["#.#.", "#.##", ".@@.", ".@@."],
    "hooves": ["#.#", "#.#", "@.@", "@.@"],
    "claws": ["..#..", "#.#.#", ".#@#.", "..@..", "..#.."],
    "hand": ["...#...", ".#.#.#.", ".#.#.#.", ".#.#.##", "##@@@##", "#@@@@#.", ".@@@@#.", ".#@@#..", "..##..."],
}
# Where the left and right feet land in a block, going north. The hand is pressed once, in the middle.
FEET = {
    "boots": [((3, 9), False), ((10, 1), True)],
    "paws": [((3, 10), False), ((9, 6), True), ((3, 2), False)],
    "hooves": [((3, 11), False), ((10, 7), True), ((3, 3), False)],
    "claws": [((2, 9), False), ((9, 2), True)],
    "hand": [((4, 3), False)],
}


def draw(kind):
    px = [[(0, 0, 0, 0)] * 16 for _ in range(16)]
    for (left, top), mirrored in FEET[kind]:
        rows = [row[::-1] if mirrored else row for row in STAMPS[kind]]
        for y, row in enumerate(rows):
            for x, mark in enumerate(row):
                if mark != ".":
                    px[top + y][left + x] = DEEP if mark == "@" else HOLLOW
        for y, row in enumerate(rows):
            for x, mark in enumerate(row):
                under = top + y + 1
                if mark != "." and under < 16 and px[under][left + x][3] == 0:
                    px[under][left + x] = LIP
    return px


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent="\t") + "\n")


WALKERS = {
    "boots": ["player", "mannequin", "villager", "wandering_trader", "zombie", "husk", "drowned", "zombie_villager",
              "zombified_piglin", "piglin", "piglin_brute", "pillager", "vindicator", "evoker", "illusioner", "witch",
              "skeleton", "stray", "bogged", "wither_skeleton", "iron_golem"],
    "paws": ["cat", "ocelot", "wolf", "fox", "panda", "polar_bear", "rabbit", "armadillo"],
    "hooves": ["cow", "mooshroom", "pig", "sheep", "goat", "horse", "donkey", "mule", "zombie_horse", "skeleton_horse",
               "camel", "llama", "trader_llama", "hoglin", "zoglin"],
    "claws": ["chicken", "parrot", "frog", "turtle"],
}


def main():
    parts = []
    for kind in STAMPS:
        write_png(ASSETS / f"textures/block/print_{kind}.png", draw(kind))
        texture = f"{MOD}:block/print_{kind}"
        write(ASSETS / f"models/block/print_{kind}.json", {
            "ambientocclusion": False,
            "textures": {"print": texture, "particle": texture},
            "elements": [{
                "from": [0, 0.2, 0], "to": [16, 0.2, 16], "shade": False,
                "faces": {"up": {"texture": "#print", "uv": [0, 0, 16, 16]}},
            }],
        })
        for turn, way in enumerate(("north", "east", "south", "west")):
            apply = {"model": f"{MOD}:block/print_{kind}"}
            if turn:
                apply["y"] = 90 * turn
            parts.append({"when": {kind: way}, "apply": apply})
    write(ASSETS / "blockstates/prints.json", {"multipart": parts})
    write(ASSETS / "lang/en_us.json", {
        "block.freshpour.prints": "Prints",
        "gamerule.freshpour.wet_seconds": "How long new concrete stays wet and takes prints, in seconds",
    })
    write(RES / f"data/{MOD}/tags/block/takes_prints.json", {"values": ["#c:concretes"]})
    for kind, names in WALKERS.items():
        values = [{"id": f"minecraft:{name}", "required": False} for name in names]
        write(RES / f"data/{MOD}/tags/entity_type/leaves_{kind}.json", {"values": values})


if __name__ == "__main__":
    main()
