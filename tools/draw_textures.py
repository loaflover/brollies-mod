#!/usr/bin/env python3
"""Draws every Brollies texture. All of it is original pixel art made by this script.

Run from anywhere:  python3 draw_textures.py     (needs: pip install pillow)
If you have replaced a picture by hand, do not run this again: it would draw over yours.
"""
import json
import math
import random
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).resolve().parent.parent / "common/src/main/resources"
TEX = ASSETS / "assets/brollies/textures"


def rgb(h, a=255):
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


CLEAR = (0, 0, 0, 0)
# Five shades each, from outline to highlight. 'r' is the thin rib line between panels.
CLOTH = dict(o="6a6a72", d="a6a6ac", m="cbcbd0", l="e8e8ea", h="ffffff", r="93939b")  # grey: the game tints it
PAPER = dict(o="7a5a36", d="cdae78", m="e2c893", l="f0dcae", h="fbf0cf", r="b48f58", a="c2452f", b="8f2d22")
COPPER = dict(o="6b2f1c", d="a8522f", m="c96d43", l="e38c5f", h="fbc29b", r="8b4026", a="5fae94", b="3f8573")
NEW = dict(COPPER, a=COPPER["m"], b=COPPER["d"])
PHANTOM = dict(o="1f2742", d="3d4d78", m="5468a0", l="7488bf", h="a9bde4", r="2f3b61", a="9be36a", b="5fa53f")
WOOD = dict(O="3b2412", D="5e3b1e", M="855630", L="a97445")
BAMBOO = dict(O="4d5a1d", D="7a8b2f", M="a3b545", L="c8d66e")
METAL = dict(O="54291a", D="8f4529", M="c0683f", L="eaa07a")
BONE = dict(O="6f6a5c", D="a8a18d", M="d5cfba", L="f3efe0")
POLE = dict(O="67502c", D="8f7443", M="b0905a", L="c9a96e")  # the game's stripped oak
TIMBER = dict(O="3e2a17", D="5a4424", M="7a5a34", L="8f6d40")  # and its spruce


def draw(rows, *palettes):
    colours = {".": CLEAR}
    for p in palettes:
        colours.update({k: rgb(v) for k, v in p.items()})
    img = Image.new("RGBA", (16, 16), CLEAR)
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, row, len(row))
        for x, c in enumerate(row):
            img.putpixel((x, y), colours[c])
    return img


def art(name, rows, *palettes):
    save(name, draw(rows, *palettes))


def save(name, img):
    file = TEX / f"{name}.png"
    file.parent.mkdir(parents=True, exist_ok=True)
    img.save(file)


def tile(rows):
    """A small picture of letters that repeats: says which shade a pixel has."""
    return lambda x, y: rows[y % len(rows)][x % len(rows[0])]


# The thread of woven cloth: mostly plain, with short dashes like the game's wool. 'm' is plain.
WEAVE = tile(["mmmmmmmmmmmmmmmm",
              "mllmmmmmmmdddmmm",
              "mmmmmmmmmmmmmmmm",
              "mmmmmdddmmmmmmll",
              "mmmmmmmmmmmmmmmm",
              "ddmmmmmmmlllmmmm",
              "mmmmmmmmmmmmmmmm",
              "mmmlllmmmmmmmddm"])


def draped(i, j, w, h):
    """Smooth cloth on a body, a pixel i across and j down: light from the left, and two long folds."""
    if i == 0 and w > 3:
        return "l"
    if i == w - 1:
        return "d"
    if w > 5 and i == w // 2 + 1 and h // 3 <= j < h - 1:
        return "d"
    if w > 5 and i == w // 2 - 1 and j < h // 2:
        return "l"
    return "m"


# ---------------------------------------------------------------- icons
DOME = [
    "................",
    "................",
    ".....oooooo.....",
    "...oohlrrmdoo...",
    "..ohhlrllmrddo..",
    ".ohhlrlllmmrddo.",
    ".ohhrllllmmmrdo.",
    "ohhlrllllmmmrddo",
    "ohoorlloommroodo",
    "oo..ooo..ooo..oo",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
]
HANDLE = [
    ".......LM.......",
    ".......LD.......",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    ".......LD.......",
    ".......LD.......",
    ".......LD.......",
    ".......LD.......",
    "....MD.LD.......",
    "....LMDMD.......",
    ".....MMD........",
]


def over(base, top):
    return ["".join(t if t != "." else b for b, t in zip(br, tr)) for br, tr in zip(base, top)]


# Icons have two outlines, both of the colour of the thing itself: 'o' where the light comes from, and 'O' for the rest.
CANVAS = dict(h="fbf7ee", w="e6dccb", W="c9bda8")
STRIPE = dict(o="8f8f8f", O="6c6c6c", R="f8f8f8", r="e2e2e2", S="bcbcbc")  # grey: the game tints it
OAK = dict(P="c9a96e", p="b0905a", q="8f7443", Q="5f4828")


def striped(name, rows, *rest):
    """Two pictures: what keeps its colour, and the stripes with the outline of the cloth, which the game tints."""
    art(f"item/{name}", ["".join("." if c in STRIPE else c for c in row) for row in rows], CANVAS, OAK, *rest)
    art(f"item/{name}_stripes", ["".join(c if c in STRIPE else "." for c in row) for row in rows], STRIPE)


def icons():
    striped("patio_parasol", [
        "................",
        ".......Pq.......",
        "......oooO......",
        "....oorhhSOO....",
        "...oRrhhwwSSO...",
        "..oRRrhhwwSSSO..",
        ".oRRrhhhwwwSSSO.",
        ".oRRrhhhwwwSSSO.",
        ".OSSOwwOOWWOSSO.",
        "..OO.OO..OO.OO..",
        ".......Pq.......",
        ".......Pq.......",
        ".......Pq.......",
        ".......Pq.......",
        ".....PppqqQ.....",
        "................",
    ])


# ---------------------------------------------------------------- cloth for the 3D umbrellas
def canopy(name, p, trim=None, seed=1, ragged=False):
    """One of the four sides of an open canopy: a wedge, point at the top, rim at the bottom.
    The see-through corners matter. Keep them if you repaint this."""
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16), CLEAR)
    for y in range(16):
        slant = (y + 1) / 16 * 16.5
        radius = slant * 0.924 if slant <= 10.5 else 9.70 + (slant - 10.5) * 0.707
        half = min(8, max(1, round(8 * radius / 13.94 + 0.25)))
        for x in range(8 - half, 8 + half):
            edge = min(x - (8 - half), 7 + half - x)
            shade = "l" if y < 5 else "m" if y < 12 else "d"
            if edge == 0:
                shade = "r"
            elif x in (7, 8) and y > 2:
                shade = "h" if x == 7 and y < 11 else shade
            elif edge == 1 and y > 5:
                shade = "d" if y > 9 else "m"
            elif rnd.random() < 0.10:
                shade = {"l": "h", "m": "l", "d": "m"}[shade]
            if trim and y in trim:
                shade = "a" if x < 8 or edge < 2 else "b"
                if edge == 0:
                    shade = "r"
            img.putpixel((x, y), rgb(p[shade]))
    # Rim: a light band above a dark hem. Ragged cloth gets notches cut out of the hem.
    for x in range(1, 15):
        img.putpixel((x, 14), rgb(p["l"]))
    for x in range(16):
        img.putpixel((x, 15), CLEAR if ragged and x in (3, 4, 7, 8, 11, 12) else rgb(p["o"]))
        if ragged and x in (3, 4, 7, 8, 11, 12):
            img.putpixel((x, 14), rgb(p["o"]))
    save(name, img)
    return img


def patches(name, img, p, spots):
    for x, y in spots:
        if img.getpixel((x, y))[3]:
            img.putpixel((x, y), rgb(p["a" if (x + y) % 3 else "b"]))
    save(name, img)


def pole(name, p, joints=()):
    """Left half: the shaft. Right half: the grip."""
    img = Image.new("RGBA", (16, 16))
    shaft = "LMDM"
    for y in range(16):
        for x in range(16):
            key = shaft[x % 4]
            if x >= 8:
                key = "MDOD"[x % 4] if y % 4 else "LMDM"[x % 4]
            if y in joints:
                key = "O"
            img.putpixel((x, y), rgb(p[key]))
    save(name, img)


# ---------------------------------------------------------------- mushroom colours
RED_CAP = dict(o="8f1d1d", O="641212", d="a82323", r="c62a29", h="dd4640", w="e8e1d6", W="c3baac")
BROWN_CAP = dict(o="6b4d35", O="4b3423", d="7c5a3f", r="95704f", h="ab8562", w="ab8562", W="95704f")
CRIMSON_CAP = dict(o="5c0405", O="390203", d="6a0405", r="860a0a", h="a3201c", w="ffd68a", W="f09a4a")
WARPED_CAP = dict(o="0e5257", O="093539", d="10646a", r="177a7e", h="21968f", w="ffd68a", W="f09a4a")
PALE_STEM = dict(g="c9ad74", G="a08655", s="d3ccc0", L="e8e3d9", D="ada597", X="7d7566")
CRIMSON_STEM = dict(g="fe9a48", G="d9650f", s="873a58", L="9f4a6c", D="6b2c46", X="46192d")
WARPED_STEM = dict(g="fe9a48", G="d9650f", s="398382", L="4aa09d", D="2b6767", X="194445")


# ---------------------------------------------------------------- patterns
CREEPER = ["........", ".##..##.", ".##..##.", "...##...", "..####..", "..####..", "..#..#..", "........"]
FLOWER = [".##.", "#..#", "#..#", ".##."]
STAR = ["..#..", "#####", ".###.", ".#.#."]
# These stay in the upper part of the cloth, above the bend, so that they keep their shape.
HEART = ["##.##", "#####", "#####", ".###.", "..#.."]
MOON = ["..###.", ".##...", "##....", "##....", ".##...", "..###."]
FISH = [".###..#", "##.####", "#######", ".###..#"]
BOLT = ["..##", ".##.", "####", ".##.", "##..", "#..."]


def patterns():
    """What lies on top of the wool cloth, in the greys of the cloth below it: the game adds the colour."""
    def stamp(shape, places):
        return {(x0 + x, y0 + y) for x0, y0 in places for y, row in enumerate(shape) for x, c in enumerate(row) if c == "#"}

    every = [(x, y) for x in range(16) for y in range(16)]
    dot, small = ["##", "##", "##"], ["##"]  # a pixel is wider than it is high on the cloth, so this one is round
    open_cloth = {
        "stripes": {(x, y) for x, y in every if y in (4, 5, 9, 10, 14, 15)},
        "dots": stamp(dot, [(7, 4), (2, 12), (7, 12), (12, 12)]),
        "rim": {(x, y) for x, y in every if y >= 12},
        "creeper": stamp(CREEPER, [(4, 7)]),
        "flowers": stamp(FLOWER, [(6, 4), (2, 10), (10, 10)]) | stamp(small, [(7, 14)]),
        "stars": stamp(STAR, [(6, 5), (1, 11), (10, 11)]),
        "hearts": stamp(HEART, [(5, 5)]) | stamp(["#.#", "###", ".#."], [(2, 12), (11, 12)]),
        "moon": stamp(MOON, [(5, 4)]) | stamp(["#"], [(9, 7), (12, 13), (3, 13), (7, 13)]),
        "fish": stamp(FISH, [(4, 6)]) | stamp(["#"], [(5, 5), (3, 12), (12, 13)]),
        "lightning": stamp(BOLT, [(6, 4)]) | stamp([".#", "##", "#."], [(2, 12), (12, 12)]),
    }
    cloth = Image.open(TEX / "item/umbrella_open_cloth.png").convert("RGBA")
    for name, spots in open_cloth.items():
        img = Image.new("RGBA", (16, 16), CLEAR)
        for spot in spots:
            if cloth.getpixel(spot)[3]:
                img.putpixel(spot, rgb("eeeef0") if name == "dots" else cloth.getpixel(spot))
        save(f"item/pattern_{name}", img)
    # In a slot the cloth is too low for a picture with a shape. There one big one is put on it, and this is its place.
    motif = {
        "creeper": ["##..##", "##..##", "..##..", ".####.", ".#..#."],
        "flowers": ["..##..", "#.##.#", "##..##", "##..##", "..##.."],
        "stars": ["..#..", "#####", ".###.", ".#.#."],
        "hearts": ["##.##", "#####", "#####", ".###.", "..#.."],
        "moon": [".###", "##..", "#...", "##..", ".###"],
        "fish": [".###..#", "##.####", "#######", ".###..#"],
        "lightning": ["...##", "..##.", ".####", "..##.", ".##.."],
    }
    for name, rows in motif.items():
        img = Image.new("RGBA", (16, 16), CLEAR)
        for x, y in stamp(rows, [(8 - (len(rows[0]) + 1) // 2, 0)]):
            img.putpixel((x, y), rgb("f2f2f4" if y < 3 else "dcdce0"))
        save(f"item/pattern_{name}_icon", img)


# ---------------------------------------------------------------- shroombrellas
def mushroom_parasols():
    stem = [".......LsD......"] * 4 + ["......LssDX.....", ".....XXXXXXX....", "................"]
    art("item/red_mushroom_parasol", [
        "................",
        ".....ooooooo....",
        "...oohrwwrrrOO..",
        "..ohhrrwWrrrrdO.",
        "..ohwwrrrrwwrdO.",
        "..orwWrrrrwWddO.",
        "..ordrrwwrrdddO.",
        "..OOddddddddOOO.",
        "...OGgGggGgGgO..",
    ] + stem, RED_CAP, PALE_STEM)
    art("item/brown_mushroom_parasol", [
        "................",
        "................",
        "................",
        "....ooooooooo...",
        "..oohhhhrrrrrOO.",
        ".ohhhhrrrrrrrrdO",
        ".orrrrrrrrrddddO",
        ".OOdddddddddOOO.",
        "...OGgGggGgGgO..",
    ] + stem, BROWN_CAP, PALE_STEM)
    art("item/crimson_mushroom_parasol", [
        "................",
        ".....ooooooo....",
        "...oohhrrrrrOO..",
        "..ohhrrwwrrrrdO.",
        "..ohrrrwWrrwwdO.",
        ".ohwwrrrrrrwWddO",
        ".orwWrrrrrrrrddO",
        ".ordddddddddddOO",
        ".OdOGgGggGgGgOdO",
        ".OO....LsD....OO",
    ] + stem[1:], CRIMSON_CAP, CRIMSON_STEM)
    art("item/warped_mushroom_parasol", [
        "........oO......",
        ".......ohrO.....",
        "......ohrrdO....",
        ".....ohhrrrdO...",
        "....ohwwrrrddO..",
        "...ohrwWrrwwddO.",
        "..ohrrrrrrwWdddO",
        "..OOddddddddOOO.",
        "...OGgGggGgGgO..",
    ] + stem, WARPED_CAP, WARPED_STEM)


def icon_cloths():
    """The open cloth once more for the item in a slot, with the light in it: the upper part in the shade, and the lower part bright."""
    for name in ("umbrella", "paper_umbrella", "phantom_umbrella", *(f"{s}copper_umbrella" for s in ("", "exposed_", "weathered_", "oxidized_"))):
        img = Image.open(TEX / f"item/{name}_open_cloth.png").convert("RGBA")
        for y in range(16):
            for x in range(16):
                *tone, a = img.getpixel((x, y))
                img.putpixel((x, y), (*(min(255, round(v * (0.78 if y < 10 else 1.25))) for v in tone), a))
        save(f"item/{name}_icon_cloth", img)


def gills():
    """What the giant mushrooms of the game do not have: gills. Seen from below, with the stem in the middle."""
    for size, name in ((32, "shroombrella"), (48, "mushroom_parasol")):
        for glow, base, light, dark in (("", "c9ad74", "dbc18a", "ab8f5c"), ("glowing_", "fe9a48", "ffc07a", "d9650f")):
            img, half = Image.new("RGBA", (size, size), rgb(base)), size // 2
            for x in range(size):
                for y in range(size):
                    a, b = sorted((max(half - 1 - x, x - half), max(half - 1 - y, y - half)))  # the same eight times around
                    if b < 2:
                        img.putpixel((x, y), rgb(dark))
                    elif a == 0 or b - a == 0 or b > 4 and a * 2 in (b, b + 1):
                        img.putpixel((x, y), rgb(light))
                    elif b > 8 and (a * 4 in (b, b + 1, b + 2, b + 3) or a * 4 in (b * 3, b * 3 + 1, b * 3 + 2, b * 3 + 3)):
                        img.putpixel((x, y), rgb(dark))
            save(f"block/{glow}{name}_gills", img)


# ---------------------------------------------------------------- awning and wind chimes
def awning_and_chimes():
    striped("awning", [
        "................",
        ".PPPPPPPPPPPPPq.",
        ".qqqqqqqqqqqqqQ.",
        "..oRrhhRrhhRSO..",
        "..oRrhhRrhhRSO..",
        "..oRrhhRrhhRSO..",
        "..oRrhhRrhhRSO..",
        ".oRRrhhRrhhRSSO.",
        ".oRRrhhRrhhRSSO.",
        ".oSSSwwSSwwSSSO.",
        ".OOOOOOOOOOOOOO.",
        ".ORrOhwOrSOwwOO.",
        "..OO.WW.OO.WW...",
        "................",
        "................",
        "................",
    ])
    tube = dict(A="8a4632", B="b26247", C="d67b5b", E="f0a284")
    line = dict(t="d9d2c0", u="b5ad98")
    for stage, p in AGED.items():
        if stage:
            p = SHEET[stage]
            tube = dict(A=p["o"], B=p["d"], C=p["l"], E=p["h"])
        art(f"item/{stage}wind_chimes", [
            "................",
            ".......tu.......",
            "......t..u......",
            "...LLLLLMMMM....",
            "...MMMMMDDDDO...",
            "....t..t..t.....",
            "...EB..t.EB.EB..",
            "...CB.LMDCB.CB..",
            "...CB.DDOCB.CB..",
            "...CB..t.CB.CB..",
            "...CB..t.CB.CB..",
            "...AA..t.CB.AA..",
            "......LM.CB.....",
            "......MD.AA.....",
            "......DO........",
            "................",
        ], tube, line, TIMBER)
        small_parts(stage, tube, line)


# The grain of wood, as long streaks.
GRAIN = tile(["MMMMLLLMMMMMMMMM", "MMMMMMMMMMDDDDMM", "LLMMMMMMMMMMMMLL", "MMMDDDDMMMMMMMMM"])


def small_parts(stage, tube, line):
    """64x64, laid out like the skins of creatures: see client/SmallParts.java for what is where. Only the tubes turn green."""
    img = Image.new("RGBA", (64, 64), CLEAR)

    def fill(x0, y0, w, h, tone):
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                img.putpixel((x, y), rgb(tone(x - x0, y - y0)))
    fill(0, 0, 24, 6, lambda x, y: TIMBER[GRAIN(x, y)])
    fill(0, 6, 24, 2, lambda x, y: TIMBER["D"])
    fill(0, 9, 6, 11, lambda x, y: tube["A" if y == 10 else "ECB"[min(x % 3, 2)] if y > 1 else "B"])
    fill(8, 9, 2, 17, lambda x, y: line["tu"[y // 2 % 2]])
    fill(12, 9, 8, 4, lambda x, y: TIMBER[GRAIN(x, y)])
    fill(12, 15, 5, 3, lambda x, y: TIMBER["L" if y == 0 else "M" if y == 1 else "D"])
    fill(0, 32, 35, 18, lambda x, y: TIMBER[GRAIN(x, y)])
    fill(28, 0, 34, 17, lambda x, y: POLE[GRAIN(x, y)])
    save("entity/small_parts" + (f"_{stage[:-1]}" if stage else ""), img)


def brellasmith():
    """A yellow raincoat and a sou'wester. 64x64, laid out like every villager: see VillagerModel in the game."""
    coat = dict(o="8a5a10", d="c98a1c", m="e8b02c", l="f7cc4e", h="ffe58a")
    button, umbrella = "3b4a66", ("b33a34", "f1e6d2", "5e3b1e")
    for folder, arms in (("villager", 8), ("zombie_villager", 12)):
        img = Image.new("RGBA", (64, 64), CLEAR)

        def cloth(x0, y0, w, h, edge=True):
            """With an edge, a hat or its brim. Else a piece of the coat, with folds in it."""
            for y in range(y0, y0 + h):
                for x in range(x0, x0 + w):
                    rim = x in (x0, x0 + w - 1) or y == y0 + h - 1
                    img.putpixel((x, y), rgb(coat[("d" if rim else "l" if y == y0 else "m") if edge else draped(x - x0, y - y0, w, h)]))

        def dot(colour, *points):
            for x, y in points:
                img.putpixel((x, y), rgb(colour))
        # The hat: its top, a band around the head, longer at the back, and the wide brim.
        cloth(40, 0, 8, 8, False)
        for x0, low in ((32, 12), (40, 11), (48, 12), (56, 15)):
            cloth(x0, 8, 8, low - 8, False)
            dot(coat["d"], *((x, low - 1) for x in range(x0, x0 + 8)))
            dot(coat["h"], *((x, 8) for x in range(x0 + 1, x0 + 7)))
        cloth(31, 48, 16, 16)   # the brim from above, and from below
        cloth(48, 48, 16, 16)
        cloth(30, 48, 1, 16, False)
        cloth(47, 48, 1, 16, False)
        cloth(31, 47, 32, 1, False)
        dot(coat["o"], *((x, y) for x in range(35, 43) for y in (52, 59)), *((x, y) for x in (35, 42) for y in range(52, 60)))
        # The coat, over the body and the long robe.
        for x0, w in ((16, 6), (22, 8), (30, 6), (36, 8)):
            cloth(x0, 26, w, 12, False)
        cloth(22, 20, 8, 6, False)
        for x0, w in ((0, 6), (6, 8), (14, 6), (20, 8)):
            cloth(x0, 44, w, 18, False)
            dot(coat["o"], *((x, 61) for x in range(x0, x0 + w)))
            dot(coat["d"], *((x, 60) for x in range(x0, x0 + w)))
            dot(coat["h"], *((x, 44) for x in range(x0, x0 + w)))
        cloth(6, 38, 8, 6, False)
        dot(coat["o"], *((10, y) for y in range(45, 62)))        # where it closes
        dot(button, (8, 47), (8, 51), (8, 55))
        dot(coat["o"], (7, 57), (8, 57), (11, 57), (12, 57))     # pockets
        # A small umbrella on the back.
        red, white, wood = umbrella
        dot(red, (23, 47), (24, 47), (22, 48), (25, 48), (21, 49), (24, 49), (22, 50), (26, 49), (25, 50), (21, 50))
        dot(white, (23, 48), (24, 48), (22, 49), (23, 49), (25, 49), (23, 50), (24, 50), (26, 50))
        dot(wood, (24, 51), (24, 52), (24, 53), (24, 54), (23, 55), (22, 54))
        # The sleeves.
        for x0 in (44, 48, 52, 56):
            cloth(x0, 26, 4, arms, False)
            dot(coat["o"], *((x, 25 + arms) for x in range(x0, x0 + 4)))
        cloth(48, 22, 8, 4, False)
        if folder == "villager":  # the part where the arms are crossed
            for x0, w in ((40, 4), (44, 8), (52, 4), (56, 8)):
                cloth(x0, 42, w, 4, False)
            cloth(44, 38, 16, 4, False)
        save(f"entity/{folder}/profession/brellasmith", img)
        (TEX / f"entity/{folder}/profession/brellasmith.png.mcmeta").write_text('{\n  "villager": {\n    "hat": "full"\n  }\n}\n')


def rain_drum():
    """A drum of dark iron seen from above, with eight tongues around the middle, and its side."""
    iron = dict(O="2f3134", D="45484c", M="62666a", L="7f8488", B="9a9fa3", b="83888c")
    art("block/rain_drum_top", [
        "OOOOOOOOOOOOOOOO",
        "OOOOLLLLLLLLOOOO",
        "OOLLMMMMMMMMMDOO",
        "OOLMMMOOOOMMMDOO",
        "OLMMOOOBbOOOMMDO",
        "OLMMOBObbOBOMMDO",
        "OLMOOOOOOOOOOMDO",
        "OLMOBbOLMOBbOMDO",
        "OLMObbOMMObbOMDO",
        "OLMOOOOOOOOOOMDO",
        "OLMMOBOBbOBOMMDO",
        "OLMMOOObbOOOMMDO",
        "OOLMMMOOOOMMMDOO",
        "OOMMMMMMMMMMMDOO",
        "OOOODDDDDDDDOOOO",
        "OOOOOOOOOOOOOOOO",
    ], iron)
    art("block/rain_drum_side", ["L" * 16, "MMMMMMLLLLMMMMMM", "M" * 16, "M" * 16, "DDDDMMMMMMMMDDDD", "D" * 16, "D" * 16, "O" * 16] + ["O" * 16] * 8, iron)


# ---------------------------------------------------------------- rain outfit
RUBBER = dict(O="6c6c6c", o="8f8f8f", d="bcbcbc", m="dedede", l="f6f6f6", h="ffffff")  # grey: the game tints it
TRIM = dict(K="3b4a66", k="28344a", S="4a4038", s="6a5d50", W="f1e6d2", R="b33a34", P="5e3b1e")


def outfit():
    """Each piece is there twice: what takes the dye, and on top of that what does not. The same for what is seen on the body."""
    def icon(name, rows):
        art(f"item/{name}", ["".join(c if c in RUBBER else "." for c in row) for row in rows], RUBBER)
        art(f"item/{name}_overlay", ["".join(c if c in TRIM else "." for c in row) for row in rows], TRIM)
    icon("rain_hat", [
        "................",
        "................",
        "................",
        "......ooooO.....",
        ".....olllmdO....",
        "....ollmmmddO...",
        "....olmmmmmdO...",
        "....KKKKKKkkk...",
        "...olmmmmmmddO..",
        "..olllmmmmmmddO.",
        ".ollllmmmmmmmddO",
        ".OddddddddddddOO",
        "..OOO......OOO..",
        "................",
        "................",
        "................",
    ])
    icon("raincoat", [
        "................",
        "....oo....oO....",
        "..ooldo..odmOO..",
        ".ollmldooddmmdO.",
        ".olmmllddmmmmdO.",
        ".olmOlmmdmmOmdO.",
        ".olmOlmKdmmOmdO.",
        ".oddOlmmdmmOddO.",
        "..OOOlmKdmmOOO..",
        "....olmmdmmO....",
        "....olmKdmmO....",
        "....olmmdmmO....",
        "...ollmmdmmdO...",
        "...oddddddddO...",
        "....OOOOOOOO....",
        "................",
    ])
    icon("rubber_boots", [
        "................",
        "................",
        "................",
        "...WWWW..WWWW...",
        "...olmO..olmO...",
        "...olmO..olmO...",
        "...olmO..olmO...",
        "...olmO..olmO...",
        "...olmO..olmO...",
        "..oolmO..olmOO..",
        ".ollmmO..olmmdO.",
        ".olmmdO..olmmdO.",
        ".SsssSS..SsssSS.",
        "................",
        "................",
        "................",
    ])
    coat, over_coat, boots, over_boots = (Image.new("RGBA", (64, 32), CLEAR) for _ in range(4))

    def cloth(img, x0, y0, w, h, dark=()):
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                # Every four pixels are one side of an arm or leg, and the body has a wide front and back.
                part = 4 if w % 8 == 0 and w != 24 else w
                i = (x - x0) % part if w != 24 else (x - x0 if x < x0 + 4 else x - x0 - 4 if x < x0 + 12 else x - x0 - 12 if x < x0 + 16 else x - x0 - 16)
                wide = part if w != 24 else 4 if x < x0 + 4 or x0 + 12 <= x < x0 + 16 else 8
                img.putpixel((x, y), rgb(RUBBER["d" if y in dark else draped(i, y - y0, wide, h)]))

    def dot(img, colour, *points):
        for x, y in points:
            img.putpixel((x, y), rgb({**RUBBER, **TRIM}[colour]))
    # 64x32 like all armour. The body: a top, and right, front, left and back in a row below it.
    cloth(coat, 20, 16, 16, 4)
    cloth(coat, 16, 20, 24, 12)
    dot(coat, "O", *((24, y) for y in range(21, 32)), (22, 20), (23, 21), (25, 21), (26, 20))
    dot(coat, "l", (21, 20), (27, 20), (22, 21), (26, 21))
    dot(over_coat, "K", (22, 23), (22, 26), (22, 29))
    dot(over_coat, "k", (23, 23), (23, 26), (23, 29))
    for x, y, c in ((35, 22, "R"), (36, 22, "R"), (34, 23, "R"), (35, 23, "W"), (36, 23, "W"), (37, 23, "R"), (33, 24, "R"), (34, 24, "W"), (35, 24, "R"), (36, 24, "R"),
                    (37, 24, "W"), (38, 24, "R"), (36, 25, "P"), (36, 26, "P"), (36, 27, "P"), (35, 28, "P"), (34, 27, "P")):
        dot(over_coat, c, (x, y))  # the umbrella on the back of the Brellasmith
    cloth(coat, 44, 16, 8, 4)
    cloth(coat, 40, 20, 16, 12, (31,))
    dot(coat, "O", *((x, 30) for x in range(40, 56)))
    # The lower part hangs over the legs. Boots start where it ends.
    cloth(coat, 0, 20, 16, 6, (24,))
    dot(coat, "O", *((x, 25) for x in range(16)))
    dot(coat, "d", (5, 21), (6, 21))
    cloth(boots, 8, 16, 4, 4)
    cloth(boots, 0, 26, 16, 5)
    dot(over_boots, "W", *((x, 26) for x in range(16)))
    dot(over_boots, "S", *((x, 31) for x in range(16)), *((x, y) for x in range(8, 12) for y in range(16, 20)))
    dot(over_boots, "s", *((x, 31) for x in range(0, 16, 2)))
    for name, img in (("raincoat", coat), ("raincoat_overlay", over_coat), ("rubber_boots", boots), ("rubber_boots_overlay", over_boots)):
        piece, _, part = name.partition("_overlay") if name.endswith("_overlay") else (name, "", "")
        ending = "_overlay" if name.endswith("_overlay") else ""
        for file in (f"common-1.20.1/src/main/resources/assets/minecraft/textures/models/armor/brollies_{piece}_layer_1{ending}",
                     f"common-1.21.1/src/main/resources/assets/brollies/textures/models/armor/{piece}_layer_1{ending}",
                     f"common-26.4/src/main/resources/assets/brollies/textures/entity/equipment/humanoid/{piece}{ending}"):
            save(ASSETS.parents[3] / file, img)
    # The hat is a model of its own, but the old versions still look for these, and warn when there are none.
    for name in ("rain_hat_layer_1", "rain_hat_layer_1_overlay"):
        save(ASSETS.parents[3] / f"common-1.20.1/src/main/resources/assets/minecraft/textures/models/armor/brollies_{name}", Image.new("RGBA", (64, 32), CLEAR))
        save(ASSETS.parents[3] / f"common-1.21.1/src/main/resources/assets/brollies/textures/models/armor/{name}", Image.new("RGBA", (64, 32), CLEAR))
    # The hat as it sits on a head: cloth on the left, the band and the inside on the right.
    img = Image.new("RGBA", (32, 32), CLEAR)
    for y in range(32):
        for x in range(32):
            if y < 24:  # two pixels here are one on the head
                img.putpixel((x, y), rgb(RUBBER["l" if y < 2 or x < 2 else "m"]))
            else:
                img.putpixel((x, y), rgb(TRIM["K" if y < 28 else "k"]) if x < 24 else rgb(RUBBER["d"]))
    save("item/rain_hat_worn", img)


# ---------------------------------------------------------------- raincoats for cats and wolves
def pet_coats():
    """The icon, and what is seen on the animal: see client/PetCoatModel.java for what is where. Two pictures each, like the rain outfit."""
    rows = [
        "................",
        "................",
        "................",
        "...........ooO..",
        "...ooooooooolmO.",
        "..ollWllllmKmdO.",
        ".ollmWmmmmmKmdO.",
        ".ollmWmmmmmKmdO.",
        ".olmmWmmmmmKmdO.",
        ".olmmWmmmmmKddO.",
        ".oldOOddddOOddO.",
        ".olO..OOOO..olO.",
        ".OOO........OOO.",
        "................",
        "................",
        "................",
    ]
    art("item/pet_raincoat", ["".join("m" if c in "WK" else c for c in row) for row in rows], RUBBER)
    art("item/pet_raincoat_overlay", ["".join(c if c in TRIM else "." for c in row) for row in rows], TRIM)
    def coat(name, boxes):
        """boxes: (u, v, width, length, depth, bands, hem). Bands are rows, counted from the front, that go all the way round."""
        cloth, trim = Image.new("RGBA", (64, 64), CLEAR), Image.new("RGBA", (64, 64), CLEAR)
        for u, v, w, h, d, bands, hem in boxes:
            for y in range(v, v + d):
                for x in range(u + d, u + d + 2 * w):
                    cloth.putpixel((x, y), rgb(RUBBER["d"]))
            for y in range(h):
                for x in range(2 * (w + d)):
                    # Right side, belly, left side and back, each with its own light edge.
                    i, wide = (x, d) if x < d else (x - d, w) if x < d + w else (x - d - w, d) if x < 2 * d + w else (x - 2 * d - w, w)
                    tone = "O" if hem and y == h - 1 else "d" if hem and y == h - 2 else "l" if i == 0 and wide > 3 else "d" if i == wide - 1 and wide > 3 else "m"
                    cloth.putpixel((u + x, v + d + y), rgb(RUBBER[tone]))
                    if y in bands:
                        trim.putpixel((u + x, v + d + y), rgb(TRIM[bands[y]] if bands[y] in TRIM else bands[y]))
        save(f"entity/raincoat_{name}", cloth)
        save(f"entity/raincoat_{name}_trim", trim)
    coat("wolf", [(18, 14, 6, 9, 6, {2: "W"}, True), (21, 0, 8, 6, 7, {4: "K"}, False), (0, 32, 8, 1, 7, {0: "K"}, False), (0, 18, 2, 4, 2, {}, True)])
    coat("cat", [(20, 0, 4, 16, 6, {5: "K", 10: "W"}, True), (0, 32, 4, 1, 6, {0: "K"}, False), (8, 13, 2, 2, 2, {}, True), (40, 0, 2, 5, 2, {}, True)])


# ---------------------------------------------------------------- copper that turns green
# The four steps of the game's copper. 'a' and 'b' are the spots where it is already one step further.
AGED = {"": COPPER,
        "exposed_": dict(o="4c3a31", d="83654f", m="a07f69", l="b9977c", h="d8bb9f", r="6d5444", a="76a58b", b="5c8a72"),
        "weathered_": dict(o="2d4738", d="4d745b", m="649470", l="7dac84", h="a8cda6", r="40634e", a="57a68a", b="8b7c5c"),
        "oxidized_": dict(o="1d483e", d="3b7d6b", m="4fa185", l="68ba9b", h="9adcc3", r="306657", a="3f8f77", b="357a68")}
AGED_METAL = {"": METAL, "exposed_": dict(O="42332b", D="6f5545", M="92745f", L="c3a68c"), "weathered_": dict(O="273f32", D="416350", M="5d8a6a", L="93bd97"),
              "oxidized_": dict(O="193f36", D="337060", M="489a80", L="84cfb3")}
# The same four for everything that is not an umbrella: these stand beside the game's copper blocks. 'a' and 'b' are the spots.
SHEET = {"": dict(o="7f3f2c", d="a75a40", m="c26b4c", l="d67b5b", h="ee9a7c", a="c26b4c", b="b26247"),
         "exposed_": dict(o="5a4a3a", d="82694f", m="a87762", l="ba8277", h="d39a8f", a="7a9869", b="8a7a5c"),
         "weathered_": dict(o="3b563f", d="4f7a5c", m="64a077", l="72b088", h="93caab", a="748d57", b="8d8770"),
         "oxidized_": dict(o="2d5a4b", d="3d7864", m="4c9484", l="59b292", h="84d6b2", a="53a178", b="44877a")}
# Where the spots are, in a tile of 16. Green runs down in patches, and on the weathered one some brown is left.
PATCHES = {"": tile(["."]), "exposed_": tile([
    "................", "..aa............", "..aaa.......b...", "...a.......aab..", "...........aaa..", "............a...", "................", "......bb........",
    ".....baaa.......", "......aa........", "................", ".a...........aa.", "aab.........aaab", "aa...........aa.", "................", "................"]),
    "weathered_": tile([
    "................", "....bb..........", "...bbaa.....aa..", "....aa.....aaa..", "............a...", ".aa.............", "aaab......bb....", ".ab......bbaa...",
    "..........aa....", "................", "....aaa.........", "...aaab......a..", "....bb......aaa.", "............aab.", "................", "................"]),
    "oxidized_": tile([
    "................", "..aaa...........", "..aaaa......bb..", "...........bbb..", "................", "................", "......bb........", ".....bbbb...aaa.",
    "......bb....aaaa", "................", "................", ".aaa............", "aaaa......bb....", "..........bbb...", "................", "................"])}
VANILLA_COPPER = {"": "copper_block", "exposed_": "exposed_copper", "weathered_": "weathered_copper", "oxidized_": "oxidized_copper"}


def plate(x, y):
    """Sheets of copper, eight pixels wide, like the game's cut copper: a lit edge, a dark seam, and a broad band of light across."""
    i, j = x % 8, y % 8
    if i == 7 or j == 7:
        return "d"
    if i == 0 or j == 0:
        return "h" if i + j < 3 else "l"
    return "l" if i + j in (5, 6) else "m"


SPOTS = {"": 0.03, "exposed_": 0.22, "weathered_": 0.2, "oxidized_": 0.12}


def spotted(rnd, img, p, share):
    """Green spreads in patches of a few pixels."""
    size = img.width
    for _ in range(int(share * size * img.height / 2.6)):
        x0, y0 = rnd.randrange(size), rnd.randrange(img.height)
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1))[:rnd.choice((2, 3, 4))]:
            x, y = x0 + dx, y0 + dy
            if x < size and y < img.height and img.getpixel((x, y))[3] and img.getpixel((x, y)) != rgb(p["o"]):
                img.putpixel((x, y), rgb(p["a" if rnd.random() < 0.65 else "b"]))


ROOSTER = [  # the same as in client/VaneModel.java
    "..........cc....",
    "..t......ccc....",
    ".tut.....hhh....",
    ".tuut...hhehk...",
    "tutut...hhhhkk..",
    "tuttut.bhhhhv...",
    ".tuttbbbbhhvv...",
    "..ttbbwwwbbh....",
    "...bbwwwwwbb....",
    "....bbwwwbb.....",
    ".....bbbbb......",
    "......sbs.......",
    "t......s.....k..",
    "ttssssssssssskk.",
    "t......s.....k.."]


def weather_vane():
    letters = {"n": ["#...#", "##..#", "#.#.#", "#..##", "#...#"], "e": ["####.", "#....", "###..", "#....", "####."],
               "s": [".###.", "#....", ".##..", "...#.", "###.."], "w": ["#...#", "#...#", "#.#.#", "##.##", "#...#"]}
    for stage, p in SHEET.items():
        spots = PATCHES[stage]
        tones = {"t": p["d"], "u": p["m"], "c": p["d"], "h": p["l"], "e": p["o"], "s": p["d"], "k": p["h"], "b": p["m"], "v": p["d"], "w": p["l"]}
        img = Image.new("RGBA", (64, 32), CLEAR)
        for i, tone in enumerate("tucheskbvw"):
            for y in range(2 * i, 2 * i + 2):
                for x in range(40):
                    spot = spots(x + 5 * i, 1 + 3 * i) if tone in "tubw" else "."
                    img.putpixel((x, y), rgb(p[spot] if spot != "." else tones[tone]))
        save(f"entity/weather_vane_{stage[:-1] or 'unaffected'}", img)
        art(f"item/{stage}weather_vane", [
            "................",
            "..oo.....o.o.o..",
            ".ollO....odododO",
            ".oldmO...olllmO.",
            ".odlmdO..olOlmhh",
            "..odlmO..olmmdO.",
            ".oodmmdoollmdO..",
            ".odddmmlllmmdO..",
            "..OOdmmaalmmO...",
            "....OdmaammdO...",
            ".....OdmmdOO....",
            "......OddO......",
            ".o.....md.....O.",
            ".olllllmdmmmmhhO",
            ".O.....md.....O.",
            "................",
        ], {**p, "O": {"": "6b3322", "exposed_": "4a3c2f", "weathered_": "2e4632", "oxidized_": "21483b"}[stage]})
        # Metal in the first six rows, and the letters below it, two by two.
        img = Image.new("RGBA", (16, 16), CLEAR)
        for y in range(6):
            for x in range(16):
                spot = spots(x, y)
                img.putpixel((x, y), rgb(p["l" if y == 0 else "d" if y == 5 else spot if spot != "." else "m"]))
        for i, side in enumerate("nesw"):
            for y, row in enumerate(letters[side]):
                for x, c in enumerate(row):
                    if c == "#":
                        img.putpixel((x + 5 * (i % 2), 6 + y + 5 * (i // 2)), rgb(p["l" if y < 2 else "m"]))
        save(f"block/{stage}weather_vane", img)


def lightning_parasol():
    """Its pole and foot are the game's own copper."""
    for stage, p in SHEET.items():
        full, corner = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16), CLEAR)
        for y in range(16):
            for x in range(16):
                spot = PATCHES[stage](x, y)
                full.putpixel((x, y), rgb(p[spot if spot != "." and plate(x, y) != "d" else plate(x, y)]))
        for y in range(16):
            for x in range(y + 1):
                corner.putpixel((x, y), rgb(p["d"]) if x == y else full.getpixel((x, y)))
        save(f"block/{stage}lightning_parasol_cloth", full)
        save(f"block/{stage}lightning_parasol_corner", corner)
        fringe = Image.new("RGBA", (16, 16), CLEAR)
        for x in range(16):
            for y in range(3 if x % 4 in (1, 2) else 2):
                fringe.putpixel((x, y), rgb(p["l" if y == 0 else "d" if y == 2 or x % 4 == 3 else "m"]))
        save(f"block/{stage}lightning_parasol_fringe", fringe)
        green = {"": "mmmm", "exposed_": "aaaa", "weathered_": "abba", "oxidized_": "aaaa"}[stage]
        rows = [
            ".......hm.......",
            ".......hm.......",
            "......oooO......",
            "....oollmmOO....",
            "...olhlmmdmdO...",
            "..olhllm12mddO..",
            ".ollh3lmm1dmmdO.",
            ".olh34lmmmdmmdO.",
            ".OddOddOOddOddO.",
            "..OO.OO..OO.OO..",
            ".......lm.......",
            ".......lm.......",
            ".......lm.......",
            ".......lm.......",
            ".....llmmdO.....",
            "................",
        ]
        rows = ["".join(green[int(c) - 1] if c.isdigit() else c for c in row) for row in rows]
        art(f"item/{stage}lightning_parasol", rows, {**p, "O": {"": "6b3322", "exposed_": "4a3c2f", "weathered_": "2e4632", "oxidized_": "21483b"}[stage]})
    hot = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            hot.putpixel((x, y), rgb(["ffffff", "e6f4ff", "c4e2ff", "e6f4ff"][x % 4]))
    save("block/lightning_parasol_rod_on", hot)


def aged_umbrellas():
    """The new one is drawn with the others."""
    for stage, p in list(AGED.items())[1:]:
        rnd = random.Random(53)
        rows = over(DOME, HANDLE)
        rows[0] = "......LhLD......"
        rows[1] = ".......LD......."
        rows[5] = ".ohhlrlllmmraao."
        rows[6] = ".ohbrllllmmmrao."
        rows[7] = "ohalrllllmaarddo"
        rows[8] = "oaaorlloomaroodo"
        name = f"item/{stage}copper_umbrella_open_cloth"
        img = canopy(name, p, seed=3)
        spotted(rnd, img, p, SPOTS[stage])
        save(name, img)
        pole(f"item/{stage}copper_umbrella_pole", AGED_METAL[stage])


# ---------------------------------------------------------------- sky lanterns
def sky_lanterns():
    """Grey paper that the game tints, and on top of that the hoop and the light of the flame. See client/SkyLanternModel.java for what is where."""
    paper, flame = dict(o="9c9c9c", O="7c7c7c", d="c2c2c2", m="dcdcdc", l="f0f0f0", h="ffffff"), dict(H="6b4a26", F="ffe28a", f="ffb23e", Y="fff6cf")
    rows = [
        "................",
        ".....ooooo......",
        "....olllmmO.....",
        "...ollhlmmmO....",
        "..ollhllmmmdO...",
        "..olhlllmmmdO...",
        "..ollllmmmmdO...",
        "..olldddddddO...",
        "..olllFFFmmdO...",
        "...olFFYFFdO....",
        "...olFYYYFdO....",
        "....oFFYFFO.....",
        "....HHHHHHH.....",
        "......fFf.......",
        ".......f........",
        "................",
    ]
    art("item/sky_lantern", ["".join(c if c in flame else "." for c in row) for row in rows], flame)
    art("item/sky_lantern_paper", ["".join("l" if c in "FY" and y < 12 else c if c in paper else "." for c in row) for y, row in enumerate(rows)], paper)
    bag, light = Image.new("RGBA", (64, 64), CLEAR), Image.new("RGBA", (64, 64), CLEAR)
    # Width, height and corner of each step in the picture, from the hoop up, and how high above the hoop it starts.
    for size, high, v, low in ((8, 2, 0, 0), (10, 3, 10, 2), (12, 8, 23, 5), (9, 2, 43, 13)):
        for y in range(v, v + size):  # its top, and its open underside with the flame
            for x in range(size, 3 * size):
                under = x >= 2 * size
                a, b = x - (2 * size if under else size) - (size - 1) / 2, y - v - (size - 1) / 2
                if under and v == 0:
                    r = max(abs(a), abs(b))
                    if r > size / 2 - 1:
                        light.putpixel((x, y), rgb(flame["H"]))
                    else:
                        light.putpixel((x, y), rgb(flame["Y" if r < 1 else "F" if r < 2 else "f"]))
                bag.putpixel((x, y), rgb(paper["h" if max(abs(a), abs(b)) < size / 2 - 2 else "l"]))
        for y in range(high):
            up = low + high - 1 - y
            for x in range(4 * size):
                along = x % size
                edge = along in (0, size - 1)
                tone = "d" if edge and size > 8 else "m" if edge else "h" if 2 <= along <= 3 and up not in (4, 6, 12) else "l"
                if up in (5, 13) and high > 2:
                    tone = "d"
                bag.putpixel((x, v + size + y), rgb(paper[tone]))
                if low == 0 and y == high - 1:
                    light.putpixel((x, v + size + y), rgb(flame["H"]))
                else:  # the flame shines through the paper, most of all low down in the middle
                    from_middle = abs(along - (size - 1) / 2) / (size / 2)
                    glow = max(0, 1 - up / 15 - 0.45 * from_middle ** 2)
                    glow = math.ceil(glow * 4) / 4  # in four steps
                    if glow > 0:
                        light.putpixel((x, v + size + y), rgb("ffdc86", int(215 * glow)))
    save("entity/sky_lantern", bag)
    save("entity/sky_lantern_flame", light)


# ---------------------------------------------------------------- beach towel and deck chair
def beach():
    """White cloth, and on top of it what takes the colour. The towel is 14 wide and 30 long, with a fringe at both ends."""
    white, tint = {"l": "fffaf0", "m": "f4ecdd", "d": "e6dccb", "e": "d9cdb8"}, {"l": "fbfbfb", "m": "ededed", "d": "dfdfdf", "e": "c6c6c6"}

    def weave(img, x, y, shades, edge):
        img.putpixel((x, y), rgb(shades["e" if edge else WEAVE(x, y)]))
    towel, stripes = Image.new("RGBA", (32, 32), CLEAR), Image.new("RGBA", (32, 32), CLEAR)
    for y in range(32):
        end = min(y, 31 - y)
        for x in range(1, 15):
            if end == 0:
                if x % 2:
                    towel.putpixel((x, y), rgb(white["m"]))
                continue
            weave(towel, x, y, white, x in (1, 14) or end == 1)
            if end not in (3, 5, 6, 8):
                weave(stripes, x, y, tint, x in (1, 14) or end == 1)
    save("block/beach_towel", towel)
    save("block/beach_towel_stripes", stripes)
    canvas, stripes = Image.new("RGBA", (32, 32), CLEAR), Image.new("RGBA", (32, 32), CLEAR)
    for y in range(32):
        for x in range(12):
            weave(canvas, x, y, white, x in (0, 11))
            if x not in (3, 4, 7, 8):
                weave(stripes, x, y, tint, x in (0, 11))
    save("block/deck_chair", canvas)
    save("block/deck_chair_stripes", stripes)
    striped("beach_towel", [
        "................",
        "....w.w.w.w.....",
        "...oRRRRRRrO....",
        "...oRRrrrrSO....",
        "...ohhhhhwwO....",
        "...oRRrrrrSO....",
        "...ohhhhhwwO....",
        "...oRRrrrrSO....",
        "...oRrrrrrSO....",
        "...oRrrrrrSO....",
        "...ohhhhhwwO....",
        "...oRrrrrrSO....",
        "...ohhhhhwwO....",
        "...OSSSSSSSO....",
        "....w.w.w.w.....",
        "................",
    ])
    striped("deck_chair", [
        "................",
        "...PPPPPPPPPq...",
        "...PRrhRrhRSq...",
        "...PRrhRrhRSq...",
        "...PRrhRrhRSq...",
        "...PRrhRrhRSq...",
        "...PRrhRrhRSq...",
        "...PSSwSSwSSq...",
        "..PRRrhRrhRRSq..",
        "..PRRrhRrhRRSq..",
        "..PPPPPPPPPPPq..",
        "..QPq......PqQ..",
        "...Pq......Pq...",
        "..Pq........Pq..",
        "..Qq........QQ..",
        "................",
    ])


# ---------------------------------------------------------------- snow on parasols and awnings
def snow_cover():
    """256x512. client/SnowCover.java says what is where: the parts are laid out like those of creatures, a top with its four sides below it."""
    img = Image.new("RGBA", (256, 512), CLEAR)
    rnd = random.Random(12)
    tones = dict(h="ffffff", l="f3fcfd", m="e6f2f6", d="d6e6ee")
    cos = math.cos(math.radians(22.5))

    # Like the game's snow: white, with a few slanting streaks of the palest blue.
    drift = tile(["hhhhhhhhhhhhhhhh", "hhhhhhllhhhhhhhh", "hhhhlllhhhhhhhhh", "hhhhhhhhhhhhhllh", "hhhhhhhhhhhlllhh", "hhhhhhhhhhhhhhhh", "lhhhhhhhhhhhhhhh", "hhhhhhhhhhhhhhll",
                  "hhhhhhhlllhhhhhh", "hhhhhlllhhhhhhhh", "hhhhhhhhhhhhhhhh", "hhhhhhhhhhhhhhhh", "hhllhhhhhhhhhhhh", "llllhhhhhhlllhhh", "hhhhhhhhhlllhhhh", "hhhhhhhhhhhhhhhh"])
    for y in range(56):
        for x in range(200):
            img.putpixel((x, y), rgb(tones["l" if y > 49 else drift(x, y)]))

    def sheet(u, v, width, length, thick, depth, inside, rim=True):
        """The top, with the low edge at its first row, and then the sides: one end, the high edge, the other end, the low edge."""
        edge, ragged = [0] * width, {0: (3, 4), 1: (0, 2), 2: (0, 0)}[depth]
        step = rnd.randint(*ragged)
        for x in range(width):  # goes in and out in steps of a few pixels
            if x % 3 == 0:
                step = rnd.randint(*ragged)
            edge[x] = step
        if not rim:
            edge = [0] * width
        holes = set()
        if depth == 0:
            for _ in range(width * length // 50):  # bare patches, wider than high
                x0, y0, w = rnd.randrange(width), rnd.randrange(length), rnd.choice((3, 4, 5))
                holes |= {(x0 + dx, y0 + dy) for dy in range(3) for dx in range(dy == 0, w - (dy == 2))}
        rows = math.ceil(thick)
        for x in range(width):
            for y in range(length):
                if not inside(x, y) or y < edge[x] or (x, y) in holes:
                    continue
                img.putpixel((u + length + x, v + y), rgb(tones["d" if y == edge[x] else drift(x, y)]))
            for y in range(rows):
                if inside(x, 0) and edge[x] == 0 and depth:
                    img.putpixel((u + 2 * length + width + width - 1 - x, v + length + y), rgb(tones["l" if y == rows - 1 else "h"]))
        if depth:
            for z in range(length):
                for y in range(rows):  # only where there is snow up to that end
                    if inside(0, z):
                        img.putpixel((u + z, v + length + y), rgb(tones["h"]))
                    if inside(width - 1, length - 1 - z):
                        img.putpixel((u + length + width + z, v + length + y), rgb(tones["h"]))
    for i, thick in enumerate((0.7, 1.8, 3.2)):
        sheet(0, 56 + 37 * i, 16, 32, thick, i, lambda x, y: True)
        more = thick * math.sin(math.radians(22.5)) + 0.4  # the higher the snow, the further out two slopes meet
        sheet(100, 56 + 37 * i, 31, 32, thick, i, lambda x, y: x < (32 - y) * cos + more)
        sheet(0, 168 + 29 * i, 50, 26, thick, i, lambda x, y: abs(x - 24.5) < (26 - y) * cos + more)
    for i, thick in enumerate((0.7, 1.8, 3.2)):  # beside a corner that goes in, with the second wall on the left: see valley()
        from_left = lambda x, y: x + 17 > (31.5 - y) * cos
        hip = lambda x, y: x < (32 - y) * cos + thick * math.sin(math.radians(22.5)) + 0.4
        sheet(0, 256 + 37 * i, 16, 32, thick, i, from_left)
        sheet(100, 256 + 37 * i, 16, 18, thick, i, lambda x, y: x + 1 > (17.5 - y) * cos, False)
        sheet(0, 367 + 37 * i, 31, 32, thick, i, lambda x, y: from_left(x, y) and hip(x, y))
        sheet(130, 367 + 37 * i, 16, 32, thick, i, lambda x, y: from_left(x, y) and from_left(15 - x, y))
    # Where two slopes meet there is no side to see.
    for i in range(3):
        for u0, v0, w, d in ((100, 56 + 37 * i, 31, 32), (0, 168 + 29 * i, 50, 26)):
            for z in range(d):
                for y in range(4):
                    if u0 == 0:
                        img.putpixel((u0 + z, min(255, v0 + d + y)), CLEAR)
                    if v0 + d + y < 256:
                        img.putpixel((u0 + d + w + z, v0 + d + y), CLEAR)
    save("entity/snow_cover", img)


# ---------------------------------------------------------------- string lights and clothesline
def lines():
    wire = dict(k="2e3a33", K="48574d")
    bulbs = dict(R="ea6257", r="b83c34", Y="ffdd80", y="dc9f3c", B="6fa8dc", b="3f6fb5", G="74b85a", g="477f3a", W="fbf7ee", w="d3c7ae")
    rows = [
        "................",
        ".k............k.",
        ".kk..........kk.",
        "..kk........kk..",
        "..KKkk....kkKK..",
        "..RR.kkkkkk.GG..",
        ".RRRr.KKKK.GGGg.",
        ".RRRr.YYBB.GGGg.",
        ".RRrrYYYBBBGGgg.".replace("YYYBBB", "YYyBBb"),
        "..rr.YYyBBb.gg..",
        ".....yyybbb.....",
        "......y..b......",
        "................",
        "................",
        "................",
        "................",
    ]
    # From left to right the four bulbs are R, Y, B and G.
    for name, order in (("string_lights", "YYYY"), ("christmas_lights", "RGWR"), ("colorful_lights", "RGBY")):
        colour = {c: bulbs[o] for c, o in zip("RYBG", order)} | {c.lower(): bulbs[o.lower()] for c, o in zip("RYBG", order)}
        art(f"item/{name}", rows, wire, colour)
    rope = dict(t="d9cba6", u="a8976c")
    tunic = dict(o="72462c", O="4d2d1a", d="804f31", m="9a6340", l="b47c54")
    art("item/clothesline", [
        "................",
        "................",
        "....P......P....",
        ".ttuPttuttuPttu.",
        "....q......q....",
        "...ollO..OlmO...",
        "..ollmlOOlmmmO..",
        ".olmmmmllmmmmdO.",
        ".oldOmmmmmmOddO.",
        "..OOOlmmmmdOOO..",
        "....olmmmmdO....",
        "....olmmmmdO....",
        "....oldddddO....",
        ".....OOOOOO.....",
        "................",
        "................",
    ], rope, tunic, OAK)
    # Bulb glass in grey at the top left, its socket to the right of that, and the wire in the last rows.
    img = Image.new("RGBA", (16, 16), rgb(wire["k"]))
    for y in range(7):
        for x in range(3):
            img.putpixel((x, y), rgb(["ffffff", "f4f4f4", "dcdcdc"][x] if 0 < y < 6 else "cfcfcf"))
    for y in range(2):
        for x in range(8, 10):
            img.putpixel((x, y), rgb(wire["K" if x == 8 else "k"]))
    save("block/string_lights", img)

    # The same glass once more for each way it shines. Every picture is soft and slow: no bulb changes more than twice in a second.
    def moving(name, tones, ticks):
        out = Image.new("RGBA", (16, 16 * len(tones)))
        for i, tone in enumerate(tones):
            for y in range(16):
                for x in range(16):
                    r, g, b, a = img.getpixel((x, y))
                    out.putpixel((x, 16 * i + y), (round(r * tone), round(g * tone), round(b * tone), a) if x < 3 and y < 7 else (r, g, b, a))
        save(name, out)
        (TEX / f"{name}.png.mcmeta").write_text(json.dumps({"animation": {"frametime": ticks, "interpolate": True}}) + "\n")
    for bulb in range(3):  # once around in three seconds
        moving(f"block/string_lights_running_{bulb}", [0.3 + 0.7 * max(0, math.cos(2 * math.pi * (i / 15 - bulb / 3))) ** 1.5 for i in range(15)], 4)
    for bulb in range(6):  # waves of different length that fit eight seconds
        rnd = random.Random(70 + bulb)
        waves = [(n, rnd.uniform(0, 2 * math.pi), rnd.uniform(0.5, 1)) for n in rnd.sample((2, 3, 4, 5, 6, 7), 3)]
        tones = [sum(h * math.sin(2 * math.pi * n * i / 32 + p) for n, p, h in waves) for i in range(32)]
        low, high = min(tones), max(tones)
        moving(f"block/string_lights_twinkling_{bulb}", [0.35 + 0.65 * (t - low) / (high - low) for t in tones], 5)
    # Rope in the top half and pegs in the bottom half.
    img = Image.new("RGBA", (16, 16), rgb(POLE["M"]))
    for y in range(8):
        for x in range(16):
            img.putpixel((x, y), rgb(rope["t" if (x + y) % 4 < 2 else "u"]))
    for y in range(8, 16):
        for x in range(16):
            img.putpixel((x, y), rgb(POLE["L" if y % 4 == 0 else "M"]))
    save("block/clothesline", img)


# ---------------------------------------------------------------- blocks
def valley():
    """Cloth that ends where it meets the cloth of a second wall: two blocks wide, two long, with that wall on the left.
    Cloth slopes, so a row is a bit less than a pixel deep seen from above. Both sides have the pixels on the line, so no hole is left."""
    for layer in ("", "_stripes"):
        cloth, out = Image.open(TEX / f"block/patio_parasol_cloth{layer}.png").convert("RGBA"), Image.new("RGBA", (32, 32), CLEAR)
        for y in range(32):
            for x in range(32):
                if x + 1 > (y + 0.5) * math.cos(math.radians(22.5)):
                    out.putpixel((x, y), cloth.getpixel((x % 16, y % 16)))
        save(f"block/patio_parasol_valley{layer}", out)


def blocks():
    plain = {"h": (rgb("f8f8f8"), rgb("fbf7ee")), "m": (rgb("ececec"), rgb("f3ede0")), "d": (rgb("d4d4d4"), rgb("dfd6c6"))}
    greys = {c[0] for c in plain.values()}
    # The stripes are grey pictures of their own, laid over the white cloth and tinted by the game.
    red, red2, white, white2, hem = map(rgb, ("f8f8f8", "d4d4d4", "fbf7ee", "dfd6c6", "b0b0b0"))

    def split(name, img):
        cloth, stripes = img.copy(), Image.new("RGBA", (16, 16), CLEAR)
        for y in range(16):
            for x in range(16):
                p = img.getpixel((x, y))
                if p in greys or p == hem:
                    stripes.putpixel((x, y), p)
                    cloth.putpixel((x, y), white2)
        save(name, cloth)
        save(name + "_stripes", stripes)

    def stripe(x):
        return x % 8 in (0, 1, 6, 7)

    full = Image.new("RGBA", (16, 16))
    corner = Image.new("RGBA", (16, 16), CLEAR)
    for y in range(16):
        for x in range(16):
            # Each stripe is a fold of its own, four pixels wide: lit on its left and dark on its right.
            fold = (x + 2) % 4
            thread = WEAVE(x, y)
            c = plain["h" if fold == 0 else "d" if fold == 3 else "h" if thread == "l" else "m"][0 if stripe(x) else 1]
            full.putpixel((x, y), c)
            if x <= y:
                corner.putpixel((x, y), hem if x == y else c)
    split("block/patio_parasol_cloth", full)
    split("block/patio_parasol_corner", corner)

    fringe = Image.new("RGBA", (16, 16), CLEAR)
    for x in range(16):
        length = 3 if x % 4 in (1, 2) else 2
        for y in range(length):
            c = red if stripe(x) else white
            fringe.putpixel((x, y), hem if y == 0 else c if y < length - 1 else (red2 if stripe(x) else white2))
    split("block/patio_parasol_fringe", fringe)

    valley()

    # Rain sensor: a wooden box with a copper tray, and in it a dish of glass that fills with water.
    oak = dict(L="b8945f", M="af8f55", D="9f844d", S="7e6237", s="67502c")
    p = SHEET[""]
    art("block/rain_sensor_side", ["M" * 16] * 10 + [
        "hhhlllllllllllll",
        "mmmmmmmmmmmmmmdd",
        "LLLLMMMMMLLLMMMM",
        "MMMMMMDDDDMMMMMM",
        "DDMMMMMMMMMMDDDD",
        "S" * 16,
    ], oak, {k: p[k] for k in "hlmd"})
    for inverted in (False, True):
        ring = SHEET["oxidized_" if inverted else ""]
        for wet in (False, True):
            dish = dict(G="4f7fc4", g="3f6fb5", w="a9cdf0", W="e4f2ff", k="2c4f8a") if wet else dict(G="a9b5b6", g="98a5a7", w="7d8b8e", W="c6d0d0", k="5f6c6f")
            art("block/rain_sensor" + ("_inverted" if inverted else "") + ("_wet" if wet else "") + "_top", [
                "hhhllllllllllllm",
                "hmmmmmmmmmmmmmmd",
                "hmddddddddddddmd",
                "lmdkkkkkkkkkkdmd",
                "lmdkGGGGGGGgkdmd",
                "lmdkGGGwGGGgkdmd",
                "lmdkGGGwwGGgkdmd",
                "lmdkGGwwwGGgkdmd",
                "lmdkGwWwwwGgkdmd",
                "lmdkGwWwwwGgkdmd",
                "lmdkGGwwwGggkdmd",
                "lmdkGgggggggkdmd",
                "lmdkkkkkkkkkkdmd",
                "lmddddddddddddmd",
                "lmmmmmmmmmmmmmmd",
                "mddddddddddddddd",
            ], {k: ring[k] for k in "hlmd"}, dish)


def mod_icon():
    """128x128 picture for the mod list."""
    canopy_img = draw(DOME, CLOTH)
    icon = Image.new("RGBA", (16, 16), rgb("8fb7cf"))
    for x, y in ((1, 1), (4, 11), (13, 10), (11, 13), (2, 13), (14, 1), (12, 0), (3, 1)):
        icon.putpixel((x, y), rgb("d9edf7"))
        if y < 15:
            icon.putpixel((x, y + 1), rgb("b9d8e8"))
    for y in range(16):
        for x in range(16):
            r, g, b, a = canopy_img.getpixel((x, y))
            if a:
                icon.putpixel((x, y), (r * 0xD8 // 255, g * 0x44 // 255, b * 0x3A // 255, 255))
    icon.alpha_composite(draw(HANDLE, WOOD))
    icon.resize((128, 128), Image.NEAREST).save(ASSETS / "brollies_icon.png")


if __name__ == "__main__":
    icons()
    canopy("item/umbrella_open_cloth", CLOTH)
    canopy("item/paper_umbrella_open_cloth", PAPER, trim=(8, 9), seed=2)
    canopy("item/copper_umbrella_open_cloth", NEW, seed=3)
    patches("item/phantom_umbrella_open_cloth", canopy("item/phantom_umbrella_open_cloth", PHANTOM, seed=4, ragged=True), PHANTOM,
            [(5, 10), (6, 10), (9, 10), (10, 10)])
    pole("item/umbrella_pole", WOOD)
    pole("item/paper_umbrella_pole", BAMBOO, joints=(3, 9, 14))
    pole("item/copper_umbrella_pole", METAL)
    pole("item/phantom_umbrella_pole", BONE)
    patterns()
    gills()
    mushroom_parasols()
    awning_and_chimes()
    rain_drum()
    snow_cover()
    outfit()
    pet_coats()
    sky_lanterns()
    weather_vane()
    lightning_parasol()
    aged_umbrellas()
    icon_cloths()
    beach()
    brellasmith()
    lines()
    blocks()
    mod_icon()
