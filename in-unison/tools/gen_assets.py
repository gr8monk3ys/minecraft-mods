"""Draw the glow and the spark of a flash. The art is original: rings of one colour that fade from the middle out.

Run from the mod's folder: python3 tools/gen_assets.py
"""
import math
import pathlib

from png import write_png

OUT = pathlib.Path("src/main/resources/assets/inunison/textures/particle")
WARM = (190, 230, 40)
HOT = (240, 255, 130)


def disc(size, steps, middle, edge):
    """A round light in a few flat steps, so it looks drawn in pixels and not like a photograph."""
    rows = []
    centre = (size - 1) / 2
    for y in range(size):
        row = []
        for x in range(size):
            out = math.hypot(x - centre, y - centre) / (size / 2)
            level = max(0, math.ceil((1 - out) * steps)) / steps
            colour = tuple(round(e + (m - e) * level) for m, e in zip(middle, edge, strict=True))
            row.append((*colour, round(255 * level ** 2.2)))
        rows.append(row)
    return rows


def main():
    write_png(OUT / "glow.png", disc(32, 14, HOT, WARM))
    spark = [[(0, 0, 0, 0)] * 4 for _ in range(4)]
    for x, y in ((1, 1), (2, 1), (1, 2), (2, 2)):
        spark[y][x] = (*HOT, 255)
    for x, y in ((1, 0), (2, 0), (0, 1), (0, 2), (3, 1), (3, 2), (1, 3), (2, 3)):
        spark[y][x] = (*WARM, 170)
    write_png(OUT / "spark.png", spark)


if __name__ == "__main__":
    main()
