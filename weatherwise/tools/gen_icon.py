"""Draw the icon and store avatar on the shared 32x32 canvas. From the mod folder: python3 tools/gen_icon.py"""
import importlib.util
import pathlib

HERE = pathlib.Path(__file__).resolve().parent
SPEC = importlib.util.spec_from_file_location("gen_icons", HERE.parent.parent / "tools/gen_icons.py")
icons = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(icons)
rgb = icons.hex_rgba


def draw():
    c = icons.Canvas(rgb("#1F2A4A"), rgb("#0F1526"))
    # A red evening low down, under the night.
    for i, colour in enumerate(("#3B2F55", "#5A3557", "#8A3A4C", "#B8433C", "#DB5A34", "#F07F3C", "#F59A50")):
        c.rect(1, 19 + i, 30, 19 + i, rgb(colour))
    # The moon and the ring round it.
    c.disc(17, 10, 3, rgb("#F4F1E2"))
    c.set(16, 9, rgb("#D8D3BE"))
    c.set(18, 11, rgb("#D8D3BE"))
    c.ring(17, 10, 7, rgb("#9FB4DA"), 0, 360)
    c.ring(17, 10, 8, rgb("#52658F"), 0, 360)
    for x, y in ((4, 5), (27, 3), (7, 13), (29, 14), (3, 16)):
        c.set(x, y, rgb("#DCE4F5"))
    # A hill, a hive in its tree and a bee on its way home.
    c.rect(1, 26, 30, 30, rgb("#1D2B1E"))
    c.rect(1, 25, 14, 25, rgb("#1D2B1E"))
    c.rect(4, 17, 5, 25, rgb("#2B1E17"))
    c.disc(5, 16, 3, rgb("#22351F"))
    c.rect(7, 18, 9, 21, rgb("#D9A441"))
    c.set(8, 20, rgb("#2B1E17"))
    c.rect(13, 20, 14, 21, rgb("#F2C14E"))
    c.set(14, 20, rgb("#2B1E17"))
    c.set(13, 19, rgb("#E6EEF9"))
    return c


if __name__ == "__main__":
    canvas = draw()
    canvas.write(HERE.parent / "src/main/resources/assets/weatherwise/icon.png", 4)
    canvas.write(HERE.parent / "docs/store/avatar.png", 13)
