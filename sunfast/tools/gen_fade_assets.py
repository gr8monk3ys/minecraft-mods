"""Sunfast's faded palette, textures, models, blockstates, item models, loot tables, recipes and strings.

Run from anywhere: python3 tools/gen_fade_assets.py. The faded colours are worked out in OKLab so every colour fades
evenly; the table is also written to assets/sunfast/fade_palette.json, which the unit tests check. The wool texture is
an original pattern tinted per colour here, so no Mojang pixels ship or are recoloured. Waxed fresh blocks point at
vanilla's own models for their colour.
"""
import json
import math
import pathlib

from png import write_png

ROOT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources"
ASSETS = ROOT / "assets/sunfast"
DATA = ROOT / "data/sunfast"
NS = "sunfast"
SIZE = 16

# Vanilla's 16 dye colours, as the game defines them for dyed things (data, not art).
DYES = {
    "white": "F9FFFE", "orange": "F9801D", "magenta": "C74EBD", "light_blue": "3AB3DA",
    "yellow": "FED83D", "lime": "80C71F", "pink": "F38BAA", "gray": "474F52",
    "light_gray": "9D9D97", "cyan": "169C9C", "purple": "8932B8", "blue": "3C44AA",
    "brown": "835432", "green": "5E7C16", "red": "B02E26", "black": "1D1D21",
}
# (id prefix, English word) for stages 1 to 3.
STAGES = [("faded", "Faded"), ("bleached", "Sun-Bleached"), ("pale", "Pale")]
# How far each stage moves lightness toward PALE_L, and how much chroma it loses (*tune*).
LIGHTEN = [0.30, 0.55, 0.78]
DESATURATE = [0.22, 0.42, 0.60]
PALE_L = 0.93
# White can't get lighter, so it yellows a little instead, like sun-bleached cloth.
WHITE_YELLOWING = [(0.985, 0.012), (0.975, 0.022), (0.965, 0.032)]


def srgb_to_linear(c):
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def linear_to_srgb(c):
    c = min(1.0, max(0.0, c))
    return 12.92 * c if c <= 0.0031308 else 1.055 * c ** (1 / 2.4) - 0.055


def to_oklab(rgb):
    r, g, b = (srgb_to_linear(v / 255) for v in rgb)
    l_ = (0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b) ** (1 / 3)
    m_ = (0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b) ** (1 / 3)
    s_ = (0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b) ** (1 / 3)
    return (
        0.2104542553 * l_ + 0.7936177850 * m_ - 0.0040720468 * s_,
        1.9779984951 * l_ - 2.4285922050 * m_ + 0.4505937099 * s_,
        0.0259040371 * l_ + 0.7827717662 * m_ - 0.8086757660 * s_,
    )


def from_oklab(lab):
    lightness, a, b = lab
    l_ = (lightness + 0.3963377774 * a + 0.2158037573 * b) ** 3
    m_ = (lightness - 0.1055613458 * a - 0.0638541728 * b) ** 3
    s_ = (lightness - 0.0894841775 * a - 1.2914855480 * b) ** 3
    rgb = (
        4.0767416621 * l_ - 3.3077115913 * m_ + 0.2309699292 * s_,
        -1.2684380046 * l_ + 2.6097574011 * m_ - 0.3413193965 * s_,
        -0.0041960863 * l_ - 0.7034186147 * m_ + 1.7076147010 * s_,
    )
    return tuple(round(linear_to_srgb(c) * 255) for c in rgb)


def faded(colour, stage):
    """The colour at stage 1, 2 or 3, as an (r, g, b) tuple."""
    rgb = tuple(int(DYES[colour][i:i + 2], 16) for i in (0, 2, 4))
    if stage == 0:
        return rgb
    lightness, a, b = to_oklab(rgb)
    if colour == "white":
        new_l, warm = WHITE_YELLOWING[stage - 1]
        return from_oklab((new_l, -0.002, warm))
    chroma = math.hypot(a, b)
    hue = math.atan2(b, a)
    new_l = lightness + (PALE_L - lightness) * LIGHTEN[stage - 1]
    new_c = chroma * (1 - DESATURATE[stage - 1])
    return from_oklab((new_l, new_c * math.cos(hue), new_c * math.sin(hue)))


def noise(x, y, seed):
    value = (x * 73856093) ^ (y * 19349663) ^ ((seed + 1) * 83492791)
    value = (value ^ (value >> 13)) * 1274126177 & 0xFFFFFFFF
    return ((value ^ (value >> 16)) & 0xFFFF) / 0xFFFF


def wool_shade(x, y):
    """An original woven pattern: soft diagonal tufts in 4-pixel cells, plus fine noise. 1.0 is the full colour."""
    cell = ((x // 4) + (y // 4)) % 2
    diagonal = (x + y) % 4 if cell == 0 else (x - y) % 4
    shade = 0.92 + (0.05 if diagonal == 0 else -0.03 if diagonal == 2 else 0.0)
    return shade + (noise(x, y, 3) - 0.5) * 0.08


def texture(rgb):
    rows = []
    for y in range(SIZE):
        row = []
        for x in range(SIZE):
            shade = wool_shade(x, y)
            row.append(tuple(max(0, min(255, round(channel * shade))) for channel in rgb) + (255,))
        rows.append(row)
    return rows


def write_json(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2) + "\n")


def loot(block_id):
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


def title(colour):
    return " ".join(word.capitalize() for word in colour.split("_"))


def main():
    palette = {}
    lang = {"itemGroup.sunfast": "Sunfast"}
    wool_tag, carpet_tag = [], []
    for colour in DYES:
        palette[colour] = ["".join(f"{channel:02X}" for channel in faded(colour, stage)) for stage in range(4)]
        for stage, (prefix, word) in enumerate(STAGES, start=1):
            wool, carpet = f"{prefix}_{colour}_wool", f"{prefix}_{colour}_carpet"
            write_png(ASSETS / f"textures/block/{wool}.png", texture(faded(colour, stage)))
            write_json(ASSETS / f"models/block/{wool}.json", {
                "parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{wool}"},
            })
            write_json(ASSETS / f"models/block/{carpet}.json", {
                "parent": "minecraft:block/carpet", "textures": {"wool": f"{NS}:block/{wool}"},
            })
            for block_id in (wool, carpet):
                variants = {f"waxed={w}": {"model": f"{NS}:block/{block_id}"} for w in ("false", "true")}
                write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": variants})
                write_json(ASSETS / f"items/{block_id}.json", {
                    "model": {"type": "minecraft:model", "model": f"{NS}:block/{block_id}"},
                })
                write_json(DATA / f"loot_table/blocks/{block_id}.json", loot(block_id))
            write_json(DATA / f"recipe/{carpet}.json", {
                "type": "minecraft:crafting_shaped",
                "category": "building",
                "group": "carpet",
                "key": {"#": f"{NS}:{wool}"},
                "pattern": ["##"],
                "result": {"id": f"{NS}:{carpet}", "count": 3},
            })
            lang[f"block.{NS}.{wool}"] = f"{word} {title(colour)} Wool"
            lang[f"block.{NS}.{carpet}"] = f"{word} {title(colour)} Carpet"
            wool_tag.append(f"{NS}:{wool}")
            carpet_tag.append(f"{NS}:{carpet}")
        for kind in ("wool", "carpet"):
            block_id = f"waxed_{colour}_{kind}"
            vanilla_model = f"minecraft:block/{colour}_{kind}"
            write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": {"": {"model": vanilla_model}}})
            write_json(ASSETS / f"items/{block_id}.json", {
                "model": {"type": "minecraft:model", "model": f"minecraft:block/{colour}_{kind}"},
            })
            write_json(DATA / f"loot_table/blocks/{block_id}.json", loot(block_id))
            lang[f"block.{NS}.{block_id}"] = f"Waxed {title(colour)} {kind.capitalize()}"
            (wool_tag if kind == "wool" else carpet_tag).append(f"{NS}:{block_id}")
    write_json(ASSETS / "fade_palette.json", palette)
    write_json(ROOT / "data/minecraft/tags/block/wool.json", {"values": wool_tag})
    write_json(ROOT / "data/minecraft/tags/block/wool_carpets.json", {"values": carpet_tag})
    write_json(ROOT / "data/minecraft/tags/item/wool.json", {"values": wool_tag})
    write_json(ROOT / "data/minecraft/tags/item/wool_carpets.json", {"values": carpet_tag})
    lang_path = ASSETS / "lang/en_us.json"
    existing = json.loads(lang_path.read_text()) if lang_path.exists() else {}
    existing.update(lang)
    write_json(lang_path, dict(sorted(existing.items())))


if __name__ == "__main__":
    main()
