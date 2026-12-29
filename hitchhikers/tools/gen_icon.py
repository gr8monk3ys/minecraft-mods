"""Draw the icon and store avatar on the shared 32x32 canvas. From the mod folder: python3 tools/gen_icon.py"""
import importlib.util
import pathlib

HERE = pathlib.Path(__file__).resolve().parent
SPEC = importlib.util.spec_from_file_location("gen_icons", HERE.parent.parent / "tools/gen_icons.py")
icons = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(icons)
rgb = icons.hex_rgba


def draw():
    c = icons.Canvas(rgb("#A9D4E8"), rgb("#4F7F96"))
    c.rect(1, 23, 30, 30, rgb("#6FA544"))
    c.rect(1, 23, 30, 23, rgb("#8CC25A"))
    # A sheep, walking right.
    wool, shade = rgb("#F2EFE8"), rgb("#D2CDC1")
    for cx, cy, r in ((10, 13, 5), (15, 12, 5), (19, 14, 4), (13, 16, 4)):
        c.disc(cx, cy, r, wool)
    c.rect(8, 18, 20, 19, shade)
    c.rect(22, 9, 27, 15, rgb("#5B4A42"))
    c.rect(22, 8, 26, 9, wool)
    c.rect(25, 11, 26, 12, rgb("#F7F4EE"))
    c.set(26, 12, rgb("#1D1714"))
    for x in (9, 12, 17, 20):
        c.rect(x, 20, x + 1, 24, rgb("#5B4A42"))
    # Seeds and petals in the wool.
    for x, y, colour in ((9, 11, "#D8433B"), (14, 14, "#8A6A2E"), (17, 9, "#4F6FD0"), (12, 17, "#8A6A2E"),
                         (19, 15, "#D8433B")):
        c.set(x, y, rgb(colour))
        c.set(x + 1, y, rgb(colour))
    # Flowers where it has been.
    for x, colour in ((3, "#D8433B"), (6, "#F2C14E")):
        c.rect(x, 24, x, 28, rgb("#3F7A2C"))
        c.rect(x - 1, 23, x + 1, 24, rgb(colour))
        c.set(x, 22, rgb(colour))
    return c


if __name__ == "__main__":
    canvas = draw()
    canvas.write(HERE.parent / "src/main/resources/assets/hitchhikers/icon.png", 4)
    canvas.write(HERE.parent / "docs/store/avatar.png", 13)
