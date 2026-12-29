"""Draw the icon and store avatar on the shared 32x32 canvas. From the mod folder: python3 tools/gen_icon.py"""
import importlib.util
import pathlib

HERE = pathlib.Path(__file__).resolve().parent
SPEC = importlib.util.spec_from_file_location("gen_icons", HERE.parent.parent / "tools/gen_icons.py")
icons = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(icons)
rgb = icons.hex_rgba


def draw():
    c = icons.Canvas(rgb("#D9D3C7"), rgb("#8C867B"))
    # A pale stone wall.
    for y in range(8, 31, 6):
        c.rect(1, y, 30, y, rgb("#C4BDAF"))
        for x in range(6 if (y // 6) % 2 else 1, 31, 10):
            c.rect(x, y, x, y + 5, rgb("#C4BDAF"))
    # Old copper along the left of the top edge, iron along the right.
    c.rect(1, 1, 16, 7, rgb("#5FA48D"))
    c.rect(1, 1, 16, 2, rgb("#7CC0A8"))
    c.rect(1, 7, 16, 7, rgb("#437A68"))
    c.rect(17, 1, 30, 7, rgb("#A9ABAE"))
    c.rect(17, 1, 30, 2, rgb("#CBCDD0"))
    c.rect(17, 7, 30, 7, rgb("#77797D"))
    # What the rain carried down from each.
    for x, width, length, colour in ((3, 2, 17, "#7DB7A3"), (7, 1, 9, "#96C5B5"), (10, 3, 21, "#6BAA94"),
                                     (19, 2, 13, "#C08A5A"), (23, 3, 19, "#B0703C"), (28, 1, 8, "#CFA37B")):
        c.rect(x, 8, x + width - 1, 8 + length, rgb(colour))
        c.set(x + width // 2, 9 + length, rgb(colour))
    return c


if __name__ == "__main__":
    canvas = draw()
    canvas.write(HERE.parent / "src/main/resources/assets/runoff/icon.png", 4)
    canvas.write(HERE.parent / "docs/store/avatar.png", 13)
