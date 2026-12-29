"""Draw the streaks and write the blocks' models, states, tags and language file.

A streak is a set of see-through runs of colour, some long and some short, drawn from a fixed seed. Runs that go
through a whole tile sit in the same columns at its top and bottom, so any number of tiles join up. The art is original.
Run from the mod's folder: python3 tools/gen_assets.py
"""
import json
import pathlib
import random

from png import write_png

SIZE = 16
MOD = "runoff"
RES = pathlib.Path("src/main/resources")
ASSETS = RES / "assets" / MOD
COLOURS = {
    "copper": [(84, 160, 138), (104, 182, 156), (66, 132, 116)],
    "rust": [(156, 82, 38), (180, 104, 50), (122, 60, 30)],
}
# Columns that run right through, each with a width and how strong it is.
RUNS = [(1, 2, 150), (5, 1, 110), (7, 3, 170), (12, 1, 100), (14, 1, 130)]


def paint(px, x, y, colour, alpha):
    if 0 <= x < SIZE and 0 <= y < SIZE and alpha > px[y][x][3]:
        px[y][x] = (*colour, max(0, min(255, int(alpha))))


def streak(metal, tip):
    rng = random.Random(5 if tip else 3)
    tones = COLOURS[metal]
    px = [[(0, 0, 0, 0)] * SIZE for _ in range(SIZE)]
    for x, width, strength in RUNS:
        end = rng.randrange(7, 16) if tip else SIZE
        for y in range(end):
            fade = 1.0 if not tip else 1.0 - 0.75 * (y / end) ** 1.5
            narrow = 1 if tip and width > 1 and y > end * 0.6 else 0
            for i in range(width - narrow):
                edge = 0.75 if width > 1 and i in (0, width - 1) else 1.0
                tone = tones[0] if edge == 1.0 else tones[2 if i else 1]
                paint(px, x + i, y, tone, strength * fade * edge * rng.uniform(0.88, 1.08))
    # A faint wash between the runs, strongest at the top of the last tile.
    for y in range(SIZE):
        for x in range(SIZE):
            wash = 34 if not tip else 34 * max(0.0, 1 - y / 9)
            if wash > 4 and rng.random() < 0.8:
                paint(px, x, y, tones[1], wash)
    return px


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent="\t") + "\n")


def optional(names):
    return {"values": [{"id": name, "required": False} for name in names]}


def copper_names():
    shapes = ["copper", "chiseled_copper", "cut_copper", "cut_copper_stairs", "cut_copper_slab", "copper_grate",
              "copper_door", "copper_trapdoor", "copper_bulb", "copper_bars", "copper_chain", "copper_lantern",
              "copper_chest", "copper_golem_statue", "lightning_rod"]
    names = [f"minecraft:{age}_{shape}" for age in ("exposed", "weathered", "oxidized") for shape in shapes]
    return names + [f"speakingtubes:{age}_copper_tube" for age in ("exposed", "weathered", "oxidized")]


IRON = ["iron_block", "raw_iron_block", "iron_bars", "iron_chain", "iron_door", "iron_trapdoor", "hopper", "anvil",
        "chipped_anvil", "damaged_anvil", "heavy_weighted_pressure_plate"]


def main():
    for metal in COLOURS:
        parts = []
        for flow in ("run", "tip"):
            name = f"{metal}_streak_{flow}"
            write_png(ASSETS / f"textures/block/{name}.png", streak(metal, flow == "tip"))
            texture = f"{MOD}:block/{name}"
            write(ASSETS / f"models/block/{name}.json", {
                "ambientocclusion": False,
                "textures": {"streak": texture, "particle": texture},
                "elements": [{
                    "from": [0, 0, 0.1], "to": [16, 16, 0.1],
                    "faces": {"south": {"texture": "#streak", "uv": [0, 0, 16, 16]}},
                }],
            })
            for turn, side in enumerate(("north", "east", "south", "west")):
                apply = {"model": texture}
                if turn:
                    apply["y"] = 90 * turn
                parts.append({"when": {side: flow}, "apply": apply})
        write(ASSETS / f"blockstates/{metal}_streaks.json", {"multipart": parts})
    write(ASSETS / "lang/en_us.json", {
        "block.runoff.copper_streaks": "Copper Streaks",
        "block.runoff.rust_streaks": "Rust Streaks",
        "gamerule.runoff.copper_streaks": "Rain streaks walls green below old copper",
        "gamerule.runoff.rust_streaks": "Rain streaks walls orange below iron",
    })
    write(RES / f"data/{MOD}/tags/block/bleeds_green.json", optional(copper_names()))
    write(RES / f"data/{MOD}/tags/block/bleeds_rust.json", optional(f"minecraft:{name}" for name in IRON))


if __name__ == "__main__":
    main()
