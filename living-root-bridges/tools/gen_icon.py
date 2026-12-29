"""Draw the icon and store avatar on the shared 32x32 canvas. From the mod folder: python3 tools/gen_icon.py"""
import importlib.util
import math
import pathlib

HERE = pathlib.Path(__file__).resolve().parent
SPEC = importlib.util.spec_from_file_location("gen_icons", HERE.parent.parent / "tools/gen_icons.py")
icons = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(icons)
rgb = icons.hex_rgba


def draw():
    c = icons.Canvas(rgb("#8FC1C9"), rgb("#3C6470"))
    # Two banks with a stream between them.
    c.rect(1, 18, 7, 30, rgb("#4B3B33"))
    c.rect(24, 18, 30, 30, rgb("#4B3B33"))
    c.rect(1, 18, 7, 18, rgb("#6B8A3A"))
    c.rect(24, 18, 30, 18, rgb("#6B8A3A"))
    c.rect(8, 27, 23, 30, rgb("#3F7FA6"))
    c.rect(8, 27, 23, 27, rgb("#7DB8D3"))
    # The mangrove, its trunk on arching roots.
    c.disc(7, 6, 5, rgb("#3E6B2C"))
    c.disc(5, 5, 3, rgb("#58883A"))
    c.rect(6, 9, 7, 14, rgb("#6A4234"))
    c.line(6, 14, 3, 18, rgb("#6A4234"))
    c.line(7, 14, 10, 18, rgb("#6A4234"))
    # The bridge: three roots sagging across, with rootlets under it.
    for k, colour in enumerate(("#8F7054", "#775A43", "#5F4736")):
        for x in range(7, 26):
            y = 18 + k + round(2.2 * math.sin((x - 7) / 18 * math.pi))
            c.set(x, y, rgb(colour))
    for x, length in ((10, 2), (13, 3), (17, 2), (20, 3)):
        c.rect(x, 22, x, 22 + length, rgb("#775A43"))
    c.set(12, 19, rgb("#6A813A"))
    c.set(19, 19, rgb("#6A813A"))
    return c


if __name__ == "__main__":
    canvas = draw()
    canvas.write(HERE.parent / "src/main/resources/assets/rootbridges/icon.png", 4)
    canvas.write(HERE.parent / "docs/store/avatar.png", 13)
