"""Draw the icon and store avatar on the shared 32x32 canvas. From the mod folder: python3 tools/gen_icon.py"""
import importlib.util
import pathlib

HERE = pathlib.Path(__file__).resolve().parent
SPEC = importlib.util.spec_from_file_location("gen_icons", HERE.parent.parent / "tools/gen_icons.py")
icons = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(icons)
rgb = icons.hex_rgba


def draw():
    c = icons.Canvas(rgb("#14202B"), rgb("#0A1118"))
    c.rect(1, 24, 30, 30, rgb("#16301F"))
    c.rect(1, 24, 30, 24, rgb("#214A2C"))
    glow, halo, dim = rgb("#E9FF7A"), rgb("#8FB23C"), rgb("#3F5A2A")
    # Three bushes in a row, every one lit at the same moment.
    for cx in (6, 16, 26):
        c.disc(cx, 21, 4, rgb("#2C5A34"))
        c.disc(cx - 1, 20, 2, rgb("#3B7543"))
        for dx, dy in ((-3, -6), (2, -9), (0, -3), (3, -4)):
            x, y = cx + dx, 21 + dy
            for ox, oy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                c.set(x + ox, y + oy, halo)
            for ox, oy in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
                c.set(x + ox, y + oy, dim)
            c.set(x, y, glow)
    for x, y in ((4, 4), (12, 6), (21, 3), (28, 7)):
        c.set(x, y, rgb("#C7D3E0"))
    return c


if __name__ == "__main__":
    canvas = draw()
    canvas.write(HERE.parent / "src/main/resources/assets/inunison/icon.png", 4)
    canvas.write(HERE.parent / "docs/store/avatar.png", 13)
