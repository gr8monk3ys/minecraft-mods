"""Draw the icon and store avatar on the shared 32x32 canvas. From the mod folder: python3 tools/gen_icon.py"""
import importlib.util
import pathlib

HERE = pathlib.Path(__file__).resolve().parent
SPEC = importlib.util.spec_from_file_location("gen_icons", HERE.parent.parent / "tools/gen_icons.py")
icons = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(icons)
rgb = icons.hex_rgba


def draw():
    c = icons.Canvas(rgb("#C9C6BF"), rgb("#77736C"))
    for x, y in ((5, 6), (14, 4), (26, 9), (4, 20), (28, 22), (17, 27), (10, 13), (22, 17)):
        c.set(x, y, rgb("#B4B0A8"))
        c.set(x + 1, y + 1, rgb("#DAD7D1"))
    hollow, deep, lip = rgb("#8B877F"), rgb("#6B675F"), rgb("#ECEAE5")

    def paw(px, py):
        for tx in (0, 3, 6):
            c.rect(px + tx, py + (0 if tx == 3 else 1), px + tx + 1, py + (1 if tx == 3 else 2), deep)
        c.rect(px + 1, py + 4, px + 6, py + 7, hollow)
        c.rect(px + 2, py + 4, px + 5, py + 6, deep)
        c.rect(px + 1, py + 8, px + 6, py + 8, lip)

    # A cat went up the middle while the concrete was wet.
    paw(5, 20)
    paw(17, 14)
    paw(7, 6)
    # The float that was smoothing it is still at the edge.
    c.rect(23, 25, 30, 28, rgb("#8C5A33"))
    c.rect(23, 25, 30, 25, rgb("#A87043"))
    c.rect(20, 29, 30, 30, rgb("#9AA3AB"))
    return c


if __name__ == "__main__":
    canvas = draw()
    canvas.write(HERE.parent / "src/main/resources/assets/freshpour/icon.png", 4)
    canvas.write(HERE.parent / "docs/store/avatar.png", 13)
