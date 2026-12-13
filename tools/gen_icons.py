"""Draw the mod icons and store avatars for the five mods added in December 2026.

Each icon is drawn on a 32x32 grid from simple shapes, so it is original art and not a copy of Minecraft's.
The script writes the in-game icon (128x128) into each mod's assets and the store avatar (416x416) into
each mod's docs/store folder. Standard library only, like the texture scripts. Run from the repo root:

    python3 tools/gen_icons.py
"""
import math
import pathlib
import struct
import zlib

SIZE = 32
ROOT = pathlib.Path(__file__).resolve().parent.parent


def hex_rgba(value, alpha=255):
    value = value.lstrip("#")
    return (int(value[0:2], 16), int(value[2:4], 16), int(value[4:6], 16), alpha)


CLEAR = (0, 0, 0, 0)


class Canvas:
    def __init__(self, background, border):
        self.px = [[CLEAR] * SIZE for _ in range(SIZE)]
        # A rounded tile so the icons sit together in a mod list.
        for y in range(SIZE):
            for x in range(SIZE):
                if self._in_round_rect(x, y, 0, 0, SIZE - 1, SIZE - 1, 4):
                    edge = not self._in_round_rect(x, y, 1, 1, SIZE - 2, SIZE - 2, 3)
                    self.px[y][x] = border if edge else background

    @staticmethod
    def _in_round_rect(x, y, x0, y0, x1, y1, r):
        if x < x0 or x > x1 or y < y0 or y > y1:
            return False
        cx = min(max(x, x0 + r), x1 - r)
        cy = min(max(y, y0 + r), y1 - r)
        return (x - cx) ** 2 + (y - cy) ** 2 <= r * r + 0.5

    def set(self, x, y, colour):
        if 0 <= x < SIZE and 0 <= y < SIZE and self.px[y][x] != CLEAR:
            self.px[y][x] = colour

    def rect(self, x0, y0, x1, y1, colour):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.set(x, y, colour)

    def disc(self, cx, cy, r, colour):
        for y in range(SIZE):
            for x in range(SIZE):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                    self.set(x, y, colour)

    def ring(self, cx, cy, r, colour, start, end):
        """An arc one pixel wide between two angles in degrees (0 = east, counting clockwise on screen)."""
        for step in range(0, 360):
            a = math.radians(start + (end - start) * step / 359)
            self.set(round(cx + r * math.cos(a)), round(cy + r * math.sin(a)), colour)

    def line(self, x0, y0, x1, y1, colour):
        steps = max(abs(x1 - x0), abs(y1 - y0), 1)
        for i in range(steps + 1):
            self.set(round(x0 + (x1 - x0) * i / steps), round(y0 + (y1 - y0) * i / steps), colour)

    def write(self, path, scale):
        rows = []
        for row in self.px:
            big = [p for p in row for _ in range(scale)]
            rows.extend([big] * scale)
        _write_png(path, rows)


def _write_png(path, rows):
    height, width = len(rows), len(rows[0])

    def chunk(tag, data):
        body = tag + data
        return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body))

    raw = b"".join(b"\x00" + bytes(c for p in row for c in p) for row in rows)
    png = (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
           + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))
    target = pathlib.Path(path)
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(png)


def seasoned():
    c = Canvas(hex_rgba("#3B2A22"), hex_rgba("#1E1511"))
    ember = [hex_rgba(h) for h in ("#FFD66B", "#FF9F3A", "#E0602A", "#9C3418")]
    # Steam over the pan.
    for x0 in (11, 16, 21):
        for i, y in enumerate(range(4, 11)):
            c.set(x0 + (1 if (i // 2) % 2 else 0), y, hex_rgba("#D9D2C8", 170))
    # A pan: dark iron bowl with a handle to the right.
    c.rect(6, 14, 25, 15, hex_rgba("#5A5550"))
    c.rect(7, 16, 24, 18, hex_rgba("#3E3A37"))
    c.rect(9, 19, 22, 19, hex_rgba("#2A2725"))
    c.rect(25, 15, 29, 16, hex_rgba("#2A2725"))
    # Food in the pan, with gold seasoning specks.
    c.rect(9, 13, 22, 13, hex_rgba("#B5652E"))
    for x in (10, 13, 17, 20):
        c.set(x, 13, hex_rgba("#F4D35E"))
    for x in (11, 15, 19):
        c.set(x, 12, hex_rgba("#7FB069"))
    # Flames under it.
    for i, x in enumerate(range(8, 24, 3)):
        h = 3 + (i % 2)
        for k in range(h):
            c.rect(x, 26 - k, x + 1, 26 - k, ember[min(k, 3)] if k else ember[2])
        c.set(x, 26 - h, ember[0])
    c.rect(6, 27, 25, 28, hex_rgba("#5B3A24"))
    return c


def speaking_tubes():
    c = Canvas(hex_rgba("#22303A"), hex_rgba("#121A20"))
    copper = [hex_rgba(h) for h in ("#F2A07E", "#E0815C", "#C1623F", "#9C4A2C", "#6E3320")]
    green = hex_rgba("#5EBBA0")
    # A tube coming up from the bottom and bending right, ending in a horn.
    c.rect(6, 14, 10, 28, copper[2])
    c.rect(6, 14, 7, 28, copper[1])
    c.rect(10, 14, 10, 28, copper[3])
    c.rect(6, 10, 18, 14, copper[2])
    c.rect(6, 10, 18, 11, copper[1])
    c.rect(6, 14, 18, 14, copper[3])
    for x in (9, 15):
        c.set(x, 12, green)
    c.set(8, 22, green)
    # The horn mouth.
    for i, x in enumerate(range(19, 23)):
        c.rect(x, 10 - i, x, 14 + i, copper[2] if x < 22 else copper[3])
        c.set(x, 10 - i, copper[0])
    # Sound arcs.
    for r, alpha in ((5, 255), (8, 200), (11, 140)):
        c.ring(21, 12, r, hex_rgba("#FFE3B8", alpha), -50, 50)
    return c


def sunfast():
    c = Canvas(hex_rgba("#7FB7E6"), hex_rgba("#3F6E94"))
    # Sun in the top right corner.
    c.disc(24, 7, 4, hex_rgba("#FFE27A"))
    c.disc(24, 7, 3, hex_rgba("#FFF1B0"))
    for a in range(0, 360, 45):
        r = math.radians(a)
        c.set(round(24 + 6 * math.cos(r)), round(7 + 6 * math.sin(r)), hex_rgba("#FFE27A"))
    # A wool block whose colour fades from the shaded corner to the sunny one.
    shades = [hex_rgba(h) for h in ("#B02E26", "#C25A52", "#D88A84", "#EBC0BC")]
    for y in range(11, 28):
        for x in range(4, 21):
            t = ((x - 4) + (27 - y)) / 32
            colour = shades[min(3, int(t * 4))]
            if (x + y) % 5 == 0:
                colour = tuple(max(0, v - 18) if i < 3 else v for i, v in enumerate(colour))
            c.set(x, y, colour)
    c.rect(4, 11, 20, 11, hex_rgba("#5A1510"))
    c.rect(4, 27, 20, 27, hex_rgba("#5A1510"))
    c.rect(4, 11, 4, 27, hex_rgba("#5A1510"))
    c.rect(20, 11, 20, 27, hex_rgba("#5A1510"))
    # Moss creeping up the shaded (left, north) side.
    for y, w in ((27, 3), (26, 2), (25, 2), (24, 1), (22, 1)):
        c.rect(4, y, 4 + w, y, hex_rgba("#5C8A3A"))
    return c


def wood_wide_web():
    c = Canvas(hex_rgba("#2C3B2A"), hex_rgba("#151E14"))
    soil = hex_rgba("#4A3524")
    c.rect(1, 19, 30, 30, soil)
    c.rect(1, 19, 30, 19, hex_rgba("#5E8C3C"))
    thread = hex_rgba("#EDE3C8")
    for cx in (8, 23):
        c.rect(cx - 1, 9, cx + 1, 18, hex_rgba("#6B4A2B"))
        c.rect(cx - 1, 9, cx - 1, 18, hex_rgba("#7E5A36"))
        c.disc(cx, 7, 5, hex_rgba("#3F7A35"))
        c.disc(cx - 1, 6, 3, hex_rgba("#57983F"))
        # Roots.
        c.line(cx, 20, cx - 3, 24, hex_rgba("#6B4A2B"))
        c.line(cx, 20, cx + 3, 24, hex_rgba("#6B4A2B"))
    # A mushroom by each trunk.
    for mx in (12, 27):
        c.rect(mx, 17, mx, 18, hex_rgba("#E8DCC6"))
        c.rect(mx - 1, 16, mx + 1, 16, hex_rgba("#9A6B4A"))
    # The thread linking the two root systems underground.
    for x in range(8, 24):
        y = 26 + round(math.sin((x - 8) / 15 * math.pi) * 2)
        if x % 2 == 0:
            c.set(x, y, thread)
    c.line(8, 24, 8, 26, thread)
    c.line(23, 24, 23, 26, thread)
    return c


def earworms():
    c = Canvas(hex_rgba("#2F2A3A"), hex_rgba("#17141E"))
    note = hex_rgba("#43C46B")
    dark = hex_rgba("#2C8A49")
    # Two joined eighth notes.
    c.disc(9, 23, 3, note)
    c.disc(20, 20, 3, note)
    c.rect(11, 8, 12, 23, note)
    c.rect(22, 5, 23, 20, note)
    c.line(11, 8, 23, 5, note)
    c.line(11, 9, 23, 6, note)
    c.line(11, 10, 23, 7, dark)
    c.set(8, 22, hex_rgba("#8BEBA8"))
    c.set(19, 19, hex_rgba("#8BEBA8"))
    # Hum lines drifting off to the right.
    for i, y in enumerate((12, 16)):
        for x in range(25, 30):
            c.set(x, y + (1 if (x + i) % 2 else 0), hex_rgba("#C9B8F0", 200))
    return c


MODS = {
    "seasoned": ("seasoned", seasoned),
    "speaking-tubes": ("speakingtubes", speaking_tubes),
    "sunfast": ("sunfast", sunfast),
    "wood-wide-web": ("woodwideweb", wood_wide_web),
    "earworms": ("earworms", earworms),
}

if __name__ == "__main__":
    for folder, (mod_id, draw) in MODS.items():
        canvas = draw()
        canvas.write(ROOT / folder / "src/main/resources/assets" / mod_id / "icon.png", 4)
        canvas.write(ROOT / folder / "docs/store/avatar.png", 13)
        print("wrote", folder)
