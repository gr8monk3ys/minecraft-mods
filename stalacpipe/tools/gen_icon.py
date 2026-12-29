"""Draw the icon and store avatar on the shared 32x32 canvas. From the mod folder: python3 tools/gen_icon.py"""
import importlib.util
import pathlib

HERE = pathlib.Path(__file__).resolve().parent
SPEC = importlib.util.spec_from_file_location("gen_icons", HERE.parent.parent / "tools/gen_icons.py")
icons = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(icons)
rgb = icons.hex_rgba


def draw():
    c = icons.Canvas(rgb("#2B2430"), rgb("#141018"))
    stone, light, dark = rgb("#8A6B5C"), rgb("#B08E7A"), rgb("#5E463C")
    c.rect(1, 1, 30, 4, dark)
    c.rect(1, 4, 30, 4, stone)
    # Four hanging stones, longer for lower, like organ pipes.
    for x, length in ((4, 17), (11, 13), (18, 9), (25, 6)):
        for y in range(length):
            half = 2 if y < length * 0.4 else 1 if y < length * 0.8 else 0
            c.rect(x - half, 5 + y, x + half, 5 + y, stone)
            c.set(x - half, 5 + y, light)
            if half:
                c.set(x + half, 5 + y, dark)
    # A stalagmite, and a drop about to land on it.
    for y in range(6):
        half = min(2, (y + 1) // 2)
        c.rect(18 - half, 25 + y, 18 + half, 25 + y, stone)
        c.set(18 - half, 25 + y, light)
    c.rect(18, 17, 18, 18, rgb("#6FB7E8"))
    c.set(18, 16, rgb("#B9E0F7"))
    # The note it rings.
    c.disc(24, 24, 2, rgb("#F2C14E"))
    c.rect(26, 16, 26, 24, rgb("#F2C14E"))
    c.line(26, 16, 29, 18, rgb("#F2C14E"))
    c.line(26, 17, 29, 19, rgb("#C9962F"))
    return c


if __name__ == "__main__":
    canvas = draw()
    canvas.write(HERE.parent / "src/main/resources/assets/stalacpipe/icon.png", 4)
    canvas.write(HERE.parent / "docs/store/avatar.png", 13)
