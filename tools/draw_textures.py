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
POLE = dict(O="6b5138", D="a8875f", M="c9a87c", L="e3c79d")


def art(name, rows, *palettes):
    colours = {".": CLEAR}
    for p in palettes:
        colours.update({k: rgb(v) for k, v in p.items()})
    img = Image.new("RGBA", (16, 16), CLEAR)
    for y, row in enumerate(rows):
        assert len(row) == 16, (name, y, row, len(row))
        for x, c in enumerate(row):
            img.putpixel((x, y), colours[c])
    save(name, img)
    return img


def save(name, img):
    file = TEX / f"{name}.png"
    file.parent.mkdir(parents=True, exist_ok=True)
    img.save(file)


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


def icons():
    art("item/umbrella_canopy", DOME, CLOTH)
    art("item/umbrella_handle", HANDLE, WOOD)

    # Paper: a wide, shallow cone with a painted ring and a straight bamboo handle.
    art("item/paper_umbrella", [
        ".......LD.......",
        ".......LD.......",
        "......oooo......",
        ".....ohlmdo.....",
        "...oohrlmrdoo...",
        "..ohhrllmmrddo..",
        ".oaaraaabbrbbbo.",
        "ohhhrlllmmmrdddo",
        "ohhrllllmmmmrddo",
        "oooooooooooooooo",
        ".......LD.......",
        ".......LD.......",
        ".......OD.......",
        ".......LD.......",
        ".......LD.......",
        ".......OO.......",
    ], PAPER, BAMBOO)

    # Copper: a tall spike to catch lightning. It is clean when it is new, the green comes with age.
    copper = over(DOME, HANDLE)
    copper[0] = "......LhLD......"
    copper[1] = ".......LD......."
    copper[5] = ".ohhlrlllmmrmmo."
    copper[6] = ".ohhrllllmmmrdo."
    copper[7] = "ohllrllllmmmrddo"
    copper[8] = "ollorlloommroodo"
    art("item/copper_umbrella", copper, NEW, METAL)

    # Phantom: ragged wing edge, bone handle, and two green glints like a phantom's eyes.
    phantom = over(DOME, HANDLE)
    phantom[5] = ".ohhlrlllmmrddo."
    phantom[6] = ".ohballllmabrdo."
    phantom[7] = "ohhlrllllmmmrddo"
    phantom[8] = "ohoorooooooroodo"
    phantom[9] = "oo..oo.LD.oo..oo"
    phantom[10] = "o....o.LD.o....o"
    art("item/phantom_umbrella", phantom, PHANTOM, BONE)

    parasol = [
        ".......LD.......",
        "......oooo......",
        "....oohRRwoo....",
        "..oohhRRRRwwoo..",
        ".ohhhRRRRRSwwwo.",
        "ohhhRRRRRRSSwwwo",
        "owwwRRRRRSSSwwwo",
        "oowoSRoRSoSSowoo",
        ".o.o.o.LD.o.o.o.",
        ".......LD.......",
        ".......LD.......",
        ".......LD.......",
        ".......LD.......",
        ".......LD.......",
        ".....OMMMDO.....",
        "....OLMMMDDO....",
    ]
    art("item/patio_parasol", ["".join("." if c in "oRS" else c for c in row) for row in parasol], dict(h="fffaf0", w="dfd3c0"), POLE)
    art("item/patio_parasol_stripes", ["".join(c if c in "oRS" else "." for c in row) for row in parasol],
        dict(o="6e6e6e", R="ffffff", S="cacaca"))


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
RED_CAP = dict(o="5e1414", d="9c2220", r="c4302a", h="e2564a", w="f6eee0", W="d9ccb8")
BROWN_CAP = dict(o="4a3220", d="775538", r="977051", h="b48f6d", w="c9a986", W="b08c69")
RED_STEM = dict(g="efe4d0", G="cdbb9c", s="e9dfcb", L="fbf5e8", D="b9a98c")
# The Nether ones: 'w' and 'W' are glowing shroomlight, and so are the gills.
CRIMSON_CAP = dict(o="330808", d="5e0f10", r="80191a", h="a63226", w="ffd68a", W="f08a3c")
WARPED_CAP = dict(o="0a3336", d="0f6266", r="17817c", h="2cab9d", w="ffd68a", W="f08a3c")
CRIMSON_STEM = dict(g="f2a052", G="8a2a22", s="7a3550", L="97486a", D="55243a")
WARPED_STEM = dict(g="f2b45e", G="1d6f6d", s="2f7f80", L="48a39d", D="1f5558")
BROWN_STEM = dict(g="dcc4a0", G="b39670", s="e0d2b8", L="f3e9d6", D="ab987a")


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
    dot, small = ["##", "##"], ["##"]
    open_cloth = {
        "stripes": {(x, y) for x, y in every if y in (4, 5, 9, 10, 14, 15)},
        "dots": stamp(dot, [(7, 3), (4, 7), (10, 7), (7, 10), (2, 11), (12, 11)]) | stamp(small, [(5, 14), (9, 14)]),
        "rim": {(x, y) for x, y in every if y >= 12},
        "creeper": stamp(CREEPER, [(4, 7)]),
        "flowers": stamp(FLOWER, [(6, 4), (2, 10), (10, 10)]) | stamp(small, [(7, 14)]),
        "stars": stamp(STAR, [(6, 5), (1, 11), (10, 11)]),
        "hearts": stamp(HEART, [(5, 5)]) | stamp(["#.#", "###", ".#."], [(2, 12), (11, 12)]),
        "moon": stamp(MOON, [(5, 4)]) | stamp(["#"], [(9, 7), (12, 13), (3, 13), (7, 13)]),
        "fish": stamp(FISH, [(4, 6)]) | stamp(["#"], [(5, 5), (3, 12), (12, 13)]),
        "lightning": stamp(BOLT, [(6, 4)]) | stamp([".#", "##", "#."], [(2, 12), (12, 12)]),
    }
    icon = {
        "stripes": {(x, y) for x, y in every if y in (3, 4, 7)},
        "dots": stamp(dot, [(7, 2), (4, 4), (10, 4), (7, 6), (1, 7), (13, 7)]),
        "rim": {(x, y) for x, y in every if y >= 7},
        "creeper": stamp(["##..##", "##..##", "..##..", ".####.", ".#..#."], [(5, 3)]),
        "flowers": stamp(FLOWER, [(6, 2), (2, 5), (10, 5)]),
        "stars": stamp(STAR, [(6, 2), (1, 5), (10, 5)]),
        "hearts": stamp(["##.##", "#####", "#####", ".###.", "..#.."], [(5, 3)]),
        "moon": stamp([".###", "##..", "##..", "##..", ".###"], [(6, 3)]) | stamp(["#"], [(11, 4), (3, 6), (12, 7)]),
        "fish": stamp([".###..#", "##.####", "#######", ".###..#"], [(4, 4)]),
        "lightning": stamp(["...##", "..##.", ".####", "..##.", ".##.."], [(5, 3)]),
    }
    outline = rgb(CLOTH["o"])
    for shapes, base, ending in ((open_cloth, "item/umbrella_open_cloth", ""), (icon, "item/umbrella_canopy", "_icon")):
        cloth = Image.open(TEX / f"{base}.png").convert("RGBA")
        for name, spots in shapes.items():
            img = Image.new("RGBA", (16, 16), CLEAR)
            for spot in spots:
                p = cloth.getpixel(spot)
                if p[3] and (p != outline or not ending):
                    img.putpixel(spot, p)
            save(f"item/pattern_{name}{ending}", img)


# ---------------------------------------------------------------- shroombrellas
def shroombrellas():
    art("item/red_shroombrella", [
        "................",
        ".....oooooo.....",
        "...oohhrrrroo...",
        "..ohhwwrrrrrdo..",
        ".ohhwwwwrrwwrdo.",
        ".ohrwwwWrrwWrdo.",
        "ohrrrwWrrrrrrrdo",
        "owwrrrrrwwrrrrdo",
        "owWrrrrwwwWrrwwo",
        "oorrrrrrwWrrrWoo",
        ".ooGgGgGgGgGgoo.",
        "...ooosLsDooo...",
        "......sLsD......",
        "......sLsD......",
        ".....sLLssD.....",
        ".....oDDDDo.....",
    ], RED_CAP, RED_STEM)
    art("item/brown_shroombrella", [
        "................",
        "................",
        "................",
        ".....oooooo.....",
        "..ooohhhhrrooo..",
        ".ohhhwwrrrrrrdo.",
        "ohhrrrrrrrwWrddo",
        "ohrrrrwWrrrrrddo",
        "oodrrrrrrrrdddoo",
        ".ooGgGgGgGgGgoo.",
        "...ooosLsDooo...",
        "......sLsD......",
        "......sLsD......",
        "......sLsD......",
        ".....sLLssD.....",
        ".....oDDDDo.....",
    ], BROWN_CAP, BROWN_STEM)
    art("item/crimson_shroombrella", [
        "................",
        ".....oooooo.....",
        "...oohhrrrroo...",
        "..ohhrrrrwwrdo..",
        ".ohrwwrrrwWrrdo.",
        ".ohrwWrrrrrrrdo.",
        "ohrrrrrwwrrrrrdo",
        "orwwrrrwWrrwwrdo",
        "orwWrrrrrrrwWddo",
        "oddddddddddddddo",
        "odGgGgGgGgGgGgdo",
        "od.ooosLsDooo.do",
        "oo....sLsD....oo",
        "......sLsD......",
        ".....sLLssD.....",
        ".....oDDDDo.....",
    ], CRIMSON_CAP, CRIMSON_STEM)
    art("item/warped_shroombrella", [
        ".......oo.......",
        "......ohdo......",
        ".....ohrrdo.....",
        ".....ohwrdo.....",
        "....ohrWrrdo....",
        "...ohhrrrwrdo...",
        "..ohrwwrrWrrdo..",
        ".ohhrwWrrrrwwrdo",
        "ohrrrrrrrrrwWrdo",
        "oddddddddddddddo",
        ".ooGgGgGgGgGgoo.",
        "...ooosLsDooo...",
        "......sLsD......",
        "......sLsD......",
        ".....sLLssD.....",
        ".....oDDDDo.....",
    ], WARPED_CAP, WARPED_STEM)
    # left, top, width, height of each spot: on the cap from above, on its sides, and on the folded cap
    red = ([(14, 14, 4, 4), (9, 10, 3, 3), (20, 9, 3, 3), (21, 19, 3, 3), (10, 21, 3, 3), (4, 14, 2, 4), (26, 13, 2, 4), (14, 4, 4, 2),
            (15, 26, 4, 2), (15, 22, 2, 2), (5, 7, 2, 2), (25, 24, 2, 2)],
           [(7, 40, 4, 3), (19, 41, 4, 3), (13, 37, 4, 3), (24, 37, 2, 3), (6, 37, 2, 2), (10, 34, 3, 3), (18, 34, 3, 2)],
           [(49, 36, 2, 3), (52, 39, 2, 2), (48, 41, 2, 2)])
    shroom_sheet("item/red_shroombrella_model", RED_CAP, RED_STEM, red, (33, 45))
    shroom_sheet("item/brown_shroombrella_model", BROWN_CAP, BROWN_STEM, ([(8, 9, 4, 2), (19, 12, 3, 2), (12, 21, 5, 2), (23, 21, 3, 2), (4, 17, 3, 2)], [], []), (36, 43))
    crimson = ([(13, 14, 4, 4), (8, 8, 3, 3), (21, 9, 3, 3), (22, 20, 3, 3), (9, 21, 3, 3), (3, 15, 2, 3), (27, 14, 2, 3), (14, 3, 3, 2), (17, 27, 3, 2)],
               [(5, 42, 3, 3), (12, 40, 3, 3), (18, 43, 3, 3), (24, 40, 3, 3), (14, 36, 3, 2)], [(49, 36, 2, 2), (52, 40, 2, 2), (48, 43, 2, 2)])
    warped = ([(10, 10, 3, 3), (20, 12, 3, 3), (12, 20, 3, 3), (22, 22, 2, 2), (5, 15, 2, 2), (16, 5, 2, 2), (26, 8, 2, 2), (7, 25, 2, 2)],
              [(6, 41, 2, 2), (13, 42, 2, 2), (20, 41, 2, 2), (25, 42, 2, 2), (15, 37, 2, 2)], [(49, 37, 2, 2), (52, 41, 2, 2)])
    shroom_sheet("item/crimson_shroombrella_model", CRIMSON_CAP, CRIMSON_STEM, crimson, (33, 47))
    shroom_sheet("item/warped_shroombrella_model", WARPED_CAP, WARPED_STEM, warped, (31, 44))


def mushroom_parasols():
    art("item/red_mushroom_parasol", [
        "....oooooooo....",
        "..oohhrwwrrroo..",
        ".ohhrrwwwwrrrdo.",
        "ohwwrrwwwWrwwrdo",
        "owwwwrrWWrwwwWdo",
        "owwWWrrrrrrwWrdo",
        "orrrrrwwrrrrrddo",
        "oddddrwWrddddddo",
        "ooGgGgGgGgGgGgoo",
        ".oooosLssDDoooo.",
        "....DsLssDDD....",
        ".....sLssD......",
        ".....sLssD......",
        ".....sLssD......",
        "....sLLsssD.....",
        "....DDDDDDD.....",
    ], RED_CAP, RED_STEM)
    art("item/brown_mushroom_parasol", [
        "................",
        "................",
        "....oooooooo....",
        ".oooohhhrrroooo.",
        "ohhhhhrrrwWrrrdo",
        "ohrrwWrrrrrrrrdo",
        "orrrrrrrrrrrrddo",
        "oddddddddddddddo",
        "ooGgGgGgGgGgGgoo",
        ".oooosLssDDoooo.",
        "....DsLssDDD....",
        ".....sLssD......",
        ".....sLssD......",
        ".....sLssD......",
        "....sLLsssD.....",
        "....DDDDDDD.....",
    ], BROWN_CAP, BROWN_STEM)
    art("item/crimson_mushroom_parasol", [
        "....oooooooo....",
        "..oohhrrrrrroo..",
        ".ohhrrrwwrrrrdo.",
        "ohwwrrrwWrrwwrdo",
        "ohwWrrrrrrrwWrdo",
        "orrrrrwwrrrrrddo",
        "orwwrrwWrrwwrddo",
        "odwWddddddwWdddo",
        "odGgGgGgGgGgGgdo",
        "od.oosLssDDoo.do",
        "oo..DsLssDDD..oo",
        ".....sLssD......",
        ".....sLssD......",
        ".....sLssD......",
        "....sLLsssD.....",
        "....DDDDDDD.....",
    ], CRIMSON_CAP, CRIMSON_STEM)
    art("item/warped_mushroom_parasol", [
        "......oooo......",
        ".....ohrrdo.....",
        "....ohrwrrdo....",
        "...ohhrWrrrdo...",
        "..ohhrrrrwrrdo..",
        ".ohrwwrrrWrrrdo.",
        "ohhrwWrrrrrwwrdo",
        "oddddddddddwWddo",
        "ooGgGgGgGgGgGgoo",
        ".oooosLssDDoooo.",
        "....DsLssDDD....",
        ".....sLssD......",
        ".....sLssD......",
        ".....sLssD......",
        "....sLLsssD.....",
        "....DDDDDDD.....",
    ], WARPED_CAP, WARPED_STEM)
    crimson = ([(21, 21, 5, 5), (11, 14, 4, 4), (32, 10, 4, 4), (34, 31, 4, 4), (13, 34, 4, 4), (22, 3, 4, 3), (42, 21, 3, 4), (3, 26, 3, 4), (26, 42, 4, 3)],
               [(5, 72, 4, 4), (14, 75, 4, 4), (22, 72, 4, 4), (31, 75, 4, 4), (40, 72, 4, 4), (12, 69, 3, 2), (27, 69, 3, 2)],
               [(66, 70, 4, 4), (74, 72, 4, 4), (71, 66, 3, 3)])
    warped = ([(16, 13, 3, 3), (30, 17, 3, 3), (18, 31, 3, 3), (33, 33, 3, 3), (7, 22, 3, 3), (23, 6, 3, 3), (38, 11, 3, 3), (10, 38, 3, 3)],
              [(7, 73, 3, 3), (20, 73, 3, 3), (34, 73, 3, 3), (14, 70, 2, 2), (29, 70, 2, 2)],
              [(67, 69, 3, 3), (74, 74, 3, 3)])
    red = ([(21, 21, 6, 6), (13, 16, 4, 4), (31, 12, 4, 4), (32, 30, 4, 4), (15, 32, 4, 4), (22, 5, 4, 4), (40, 21, 3, 4), (5, 28, 4, 4),
            (28, 39, 4, 4), (9, 8, 3, 3), (38, 36, 3, 3), (12, 0, 5, 3), (33, 1, 4, 2), (0, 13, 3, 5), (45, 31, 3, 5), (16, 45, 5, 3)],
           [(3, 73, 5, 4), (13, 74, 4, 4), (23, 73, 5, 4), (34, 74, 4, 4), (42, 73, 4, 4), (10, 69, 4, 2), (29, 69, 4, 3), (17, 66, 4, 3), (28, 66, 3, 2)],
           [(66, 69, 4, 4), (74, 71, 4, 4), (71, 74, 3, 2), (74, 66, 3, 3), (69, 65, 3, 2)])
    brown = ([(11, 13, 6, 3), (30, 18, 5, 3), (17, 31, 7, 3), (35, 32, 5, 3), (5, 26, 5, 3), (24, 4, 6, 2)], [], [])
    for colour, cap, flesh, spots, last in (("red", RED_CAP, RED_STEM, red, 79), ("brown", BROWN_CAP, BROWN_STEM, brown, 76),
                                             ("crimson", CRIMSON_CAP, CRIMSON_STEM, crimson, 81), ("warped", WARPED_CAP, WARPED_STEM, warped, 77)):
        shroom_sheet(f"block/{colour}_mushroom_parasol", cap, flesh, spots, (64, last), 128)


def shroom_sheet(name, cap, flesh, spots, side_rows, size=64):
    """64x64 picture for a 3D shroombrella, 128x128 for a giant one. tools/make_models.py says which part goes where."""
    big, half, wide = size == 128, size // 2, 48 if size == 128 else 32
    rnd = random.Random(7)
    img = Image.new("RGBA", (size, size), rgb(cap["d"]))
    first, last = side_rows

    def paint(x0, y0, w, h, tone):
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                img.putpixel((x, y), rgb(tone(x, y)))

    def speckle(base, x, y):
        roll = rnd.random()
        return cap["h"] if base == "r" and roll < 0.08 else cap["d"] if base == "r" and roll > 0.92 else cap[base]
    middle = wide / 2 - 0.5
    paint(0, 0, wide, wide, lambda x, y: speckle("h" if math.hypot(x - middle, y - middle) < wide * 7 / 64 and cap is BROWN_CAP else "r", x, y))
    paint(0, half, wide, 16, lambda x, y: cap["d"] if y >= last - 1 else speckle("r", x, y))
    paint(*((64, 64, 16, 16) if big else (48, 32, 6, 32)), lambda x, y: speckle("r", x, y))

    def gills(x, y):
        dx, dy = x - half - middle, y - middle
        if math.hypot(dx, dy) < (4 if big else 2.6):
            return flesh["G"]
        return flesh["G" if int((math.atan2(dy, dx) + math.pi) / math.pi * (30 if big else 18)) % 2 else "g"]
    paint(half, 0, wide, wide, gills)
    light, dark = (94, 100) if big else (42, 45)
    paint(*((91, 64, 10, 16) if big else (40, 32, 6, 24)), lambda x, y: flesh["L" if x == light else "D" if x == dark or (x * 5 + y * 3) % 13 == 0 else "s"])
    paint(*((91, 84, 10, 10) if big else (40, 56, 6, 8)), lambda x, y: flesh["s" if (x + y) % 3 else "D"])
    for group, limit in zip(spots, ((0, wide), (first, last), (half, size))):
        for x0, y0, w, h in group:
            for y in range(y0, min(y0 + h, limit[1])):
                for x in range(x0, x0 + w):
                    if (w > 3 or h > 3) and w > 2 and h > 2 and x in (x0, x0 + w - 1) and y in (y0, y0 + h - 1):
                        continue  # round off the big ones
                    img.putpixel((x, y), rgb(cap["W" if y == y0 + h - 1 or x == x0 + w - 1 else "w"]))
    save(name, img)


# ---------------------------------------------------------------- awning and wind chimes
def awning_and_chimes():
    awning = [
        "OMMMMMMMMMMMMMMO",
        ".oRRRhhRRRhhRRo.",
        ".oRRRhhRRRhhRRo.",
        ".oRRRhhRRRhhRRo.",
        "oRRRhhhRRRhhhRRo",
        "oRRRhhhRRRhhhRRo",
        "oRRRhhhRRRhhhRRo",
        "oRRRhhhRRRhhhRRo",
        "oSSSwwwSSSwwwSSo",
        "oSSSwwwSSSwwwSSo",
        "oooooooooooooooo",
        "oRRohhhoRRohhoRo",
        ".oo.ooo.oo.oo.o.",
        "................",
        "................",
        "................",
    ]
    art("item/awning", ["".join("." if c in "oRS" else c for c in row) for row in awning], dict(h="fffaf0", w="dfd3c0"), POLE)
    art("item/awning_stripes", ["".join(c if c in "oRS" else "." for c in row) for row in awning], dict(o="6e6e6e", R="ffffff", S="cacaca"))
    tube = dict(A="6b2f1c", B="a8522f", C="e38c5f", E="fbc29b")
    line = dict(t="d9d2c0", u="b5ad98")
    for stage, p in AGED.items():
        if stage:
            tube = dict(A=p["o"], B=p["d"], C=p["l"], E=p["h"])
        art(f"item/{stage}wind_chimes", [
            ".......tu.......",
            "......t..u......",
            "...OMMMMMMMMO...",
            "...ODDDDDDDDO...",
            "....t..t..t.t...",
            "...EB..t.EB.EB..",
            "...CB.LMMCB.CB..",
            "...CB.DDDCB.CB..",
            "...CB..t.CB.CB..",
            "...CB..t.CB.CB..",
            "...CB..t.CB.AA..",
            "...AA..t.CB.....",
            "......LM.CB.....",
            "......MD.AA.....",
            "......DO........",
            "................",
        ], tube, line, WOOD)
        # Tubes on the left, string on the right, and wood for the disc, the clapper and the arm below them.
        img = Image.new("RGBA", (16, 16), rgb(WOOD["M"]))
        for y in range(16):
            for x in range(16):
                if y < 8:
                    key = "ECB"[min(x, 2)] if x < 8 else "tu"[y % 2]
                    img.putpixel((x, y), rgb({**tube, **line}[key]))
                elif (x * 3 + y * 5) % 7 < 2 or y == 15:
                    img.putpixel((x, y), rgb(WOOD["L" if y % 2 else "D"]))
        save(f"block/{stage}wind_chimes", img)
        small_parts(stage, tube, line)


def small_parts(stage, tube, line):
    """64x64, laid out like the skins of creatures: see client/SmallParts.java for what is where. Only the tubes turn green."""
    img = Image.new("RGBA", (64, 64), CLEAR)

    def fill(x0, y0, w, h, tone):
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                img.putpixel((x, y), rgb(tone(x - x0, y - y0)))

    def grain(p):
        return lambda x, y: p["L" if (x * 3 + y * 5) % 7 == 0 else "D" if (x * 5 + y * 2) % 9 == 0 else "M"]
    fill(0, 0, 24, 6, grain(WOOD))
    fill(0, 6, 24, 2, lambda x, y: WOOD["D"])
    fill(0, 9, 6, 11, lambda x, y: tube["A" if y == 10 else "ECB"[min(x % 3, 2)] if y > 1 else "B"])
    fill(8, 9, 2, 17, lambda x, y: line["tu"[y % 2]])
    fill(12, 9, 8, 4, grain(WOOD))
    fill(12, 15, 5, 3, lambda x, y: WOOD["L" if y == 0 else "M" if y == 1 else "D"])
    fill(0, 32, 35, 18, grain(WOOD))
    fill(28, 0, 34, 17, grain(POLE))
    save("entity/small_parts" + (f"_{stage[:-1]}" if stage else ""), img)


def brellasmith():
    """A yellow raincoat and a sou'wester. 64x64, laid out like every villager: see VillagerModel in the game."""
    coat = dict(o="8a5a10", d="c98a1c", m="e8b02c", l="f7cc4e", h="ffe58a")
    button, umbrella = "3b4a66", ("b33a34", "f1e6d2", "5e3b1e")
    for folder, arms in (("villager", 8), ("zombie_villager", 12)):
        rnd = random.Random(5)
        img = Image.new("RGBA", (64, 64), CLEAR)

        def cloth(x0, y0, w, h, edge=True):
            for y in range(y0, y0 + h):
                for x in range(x0, x0 + w):
                    side = x in (x0, x0 + w - 1)
                    tone = "d" if edge and (side or y == y0 + h - 1) else rnd.choice("mmmmmml" if (x - x0) * 2 < w else "mmmmmmd")
                    img.putpixel((x, y), rgb(coat[tone]))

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
    """A steel drum seen from above, with eight bronze tongues around the middle, and its side."""
    steel = dict(O="1f3a40", D="2c545b", M="3f7f86", L="62a9ab", S="c4ece8", B="e0a356")
    art("block/rain_drum_top", [
        "OOOOOOOOOOOOOOOO",
        "OOODLLLLLLLLDOOO",
        "OODLMMMMMMMMLDOO",
        "ODLMMMDBBDMMMLDO",
        "OLMMBBDBBDBBMMLO",
        "OLMMBBMDDMBBMMLO",
        "OLMDDMLLLLMDDMLO",
        "OLMBBDLSLLDBBMLO",
        "OLMBBDLLLLDBBMLO",
        "OLMDDMLLLLMDDMLO",
        "OLMMBBMDDMBBMMLO",
        "OLMMBBDBBDBBMMLO",
        "ODLMMMDBBDMMMLDO",
        "OODLMMMMMMMMLDOO",
        "OOODLLLLLLLLDOOO",
        "OOOOOOOOOOOOOOOO",
    ], steel)
    art("block/rain_drum_side", ["L" * 16, "M" * 16, "L" * 16, "M" * 16, "M" * 16, "M" * 16, "D" * 16, "O" * 16] + ["O" * 16] * 8, steel)


# ---------------------------------------------------------------- rain outfit
RUBBER = dict(O="7c7c7c", d="bdbdbd", m="e0e0e0", l="f4f4f4", h="ffffff")  # grey: the game tints it
TRIM = dict(K="3b4a66", k="28344a", S="4a4038", s="6a5d50", W="f1e6d2", R="b33a34", P="5e3b1e")


def outfit():
    """Each piece is there twice: what takes the dye, and on top of that what does not. The same for what is seen on the body."""
    def icon(name, rows):
        art(f"item/{name}", ["".join(c if c in RUBBER else "." for c in row) for row in rows], RUBBER)
        art(f"item/{name}_overlay", ["".join(c if c in TRIM else "." for c in row) for row in rows], TRIM)
    icon("rain_hat", [
        "................",
        "................",
        ".....OOOOOO.....",
        "....OlhhlmmO....",
        "...OlhhlmmmdO...",
        "...OlhlmmmmdO...",
        "...OllmmmmddO...",
        "...KkKKKKKkkK...",
        "..OllmmmmmmddO..",
        ".OlhhllmmmmmddO.",
        "OlhhllmmmmmmmddO",
        "OdddOOOOOOOOdddO",
        ".OOO........OOO.",
        "................",
        "................",
        "................",
    ])
    icon("raincoat", [
        "................",
        "....OO....OO....",
        "..OOlhO..OhmOO..",
        ".OlhlldOOdlmmdO.",
        ".OlhlmmllOmmmdO.",
        "OllmOlmmmOmmOmdO",
        "OlmdOlmKmOmmOmdO",
        "OlmdOlmmmOmmOmdO",
        "OddOOlmKmOmmOddO",
        ".OO.OlmmmOmmO.OO",
        "....OlmKmOmmO...",
        "....OlddmOddO...",
        "...OllmmmOmmdO..",
        "...OllmmmOmmdO..",
        "...OddddddddddO.".replace("dddddO.", "ddddO.."),
        "....OOOOOOOOO...",
    ])
    icon("rubber_boots", [
        "................",
        "................",
        "................",
        ".OOOOO....OOOOO.",
        ".WWWWW....WWWWW.",
        ".OhlmO....OhlmO.",
        ".OhlmO....OhlmO.",
        ".OhlmO....OhlmO.",
        ".OllmO....OllmO.",
        ".OllmOO..OOllmO.".replace("OO..OO", "O....O"),
        "OOlmmO....OlmmOO",
        "OhlmmO....OlmmdO",
        "OllmdO....OlmmdO",
        "SsSsSS....SsSsSS",
        "SSSSSS....SSSSSS",
        "................",
    ])
    rnd = random.Random(9)
    coat, over_coat, boots, over_boots = (Image.new("RGBA", (64, 32), CLEAR) for _ in range(4))

    def cloth(img, x0, y0, w, h, dark=()):
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                img.putpixel((x, y), rgb(RUBBER["d" if y in dark else rnd.choice("mmmmmll" if (x - x0) * 2 < w else "mmmmmmd")]))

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
    # The hat as it sits on a head: cloth on the left, the band and the inside on the right.
    img = Image.new("RGBA", (32, 32), CLEAR)
    for y in range(32):
        for x in range(32):
            if y < 24:
                img.putpixel((x, y), rgb(RUBBER["d" if (x * 5 + y * 11) % 17 == 0 else "l" if (x * 3 + y * 7) % 8 == 0 else "m"]))
            else:
                img.putpixel((x, y), rgb(TRIM["k" if (x + y) % 5 == 0 else "K"]) if x < 24 else rgb(RUBBER["d"]))
    save("item/rain_hat_worn", img)


# ---------------------------------------------------------------- raincoats for cats and wolves
def pet_coats():
    """The icon, and what is seen on the animal: see client/PetCoatModel.java for what is where. Two pictures each, like the rain outfit."""
    rows = [
        "................",
        "................",
        "................",
        "...........OOO..",
        "..OOOOOOOOOlmdO.",
        ".OlhhWllllKmmdO.",
        ".OhllWlmmmKmddO.",
        ".OlllWmmmmKmmdO.",
        ".OllmWmmmmKmddO.",
        ".OlmmWmmmmKmdO..",
        ".OdddOOdddOOdO..",
        ".OlmO.OOOOOlmO..",
        ".OdmO.....OdmO..",
        "..OO.......OO...",
        "................",
        "................",
    ]
    art("item/pet_raincoat", ["".join("m" if c in "WK" else c for c in row) for row in rows], RUBBER)
    art("item/pet_raincoat_overlay", ["".join(c if c in TRIM else "." for c in row) for row in rows], TRIM)
    rnd = random.Random(19)

    def coat(name, boxes):
        """boxes: (u, v, width, length, depth, bands, hem). Bands are rows, counted from the front, that go all the way round."""
        cloth, trim = Image.new("RGBA", (64, 64), CLEAR), Image.new("RGBA", (64, 64), CLEAR)
        for u, v, w, h, d, bands, hem in boxes:
            for y in range(v, v + d):
                for x in range(u + d, u + d + 2 * w):
                    cloth.putpixel((x, y), rgb(RUBBER["d"]))
            for y in range(h):
                for x in range(2 * (w + d)):
                    tone = "O" if hem and y == h - 1 else "d" if hem and y == h - 2 and x % 5 else rnd.choice("mmmmmlld")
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
    for stage, p in AGED.items():
        metal = AGED_METAL[stage]
        tones = {"t": p["r"], "u": p["m"], "c": p["d"], "h": p["l"], "e": p["o"], "s": metal["M"], "k": p["h"], "b": p["m"], "v": p["r"], "w": p["d"]}
        rnd = random.Random(31)
        img = Image.new("RGBA", (64, 32), CLEAR)
        for i, tone in enumerate("tucheskbvw"):
            for y in range(2 * i, 2 * i + 2):
                for x in range(40):
                    r, g, b, _ = rgb(tones[tone])
                    shift = rnd.choice((-7, 0, 0, 0, 6))
                    img.putpixel((x, y), (max(0, min(255, r + shift)), max(0, min(255, g + shift)), max(0, min(255, b + shift)), 255))
                    if tone in "tubw" and rnd.random() < SPOTS[stage]:
                        img.putpixel((x, y), rgb(p["a" if rnd.random() < 0.6 else "b"]))
        save(f"entity/weather_vane_{stage[:-1] or 'unaffected'}", img)
        rows = ROOSTER + [".......s........"]
        icon = Image.new("RGBA", (16, 16), CLEAR)
        for y, row in enumerate(rows):
            for x, c in enumerate(row):
                if c != ".":
                    icon.putpixel((x, y), rgb(tones[c]))
                    if c in "tubw" and rnd.random() < SPOTS[stage] * 0.7:
                        icon.putpixel((x, y), rgb(p["a"]))
        save(f"item/{stage}weather_vane", icon)
        # Metal in the first six rows, and the letters below it, two by two.
        img = Image.new("RGBA", (16, 16), CLEAR)
        for y in range(6):
            for x in range(16):
                img.putpixel((x, y), rgb(metal["L" if y == 0 or (x * 3 + y * 5) % 7 == 0 else "D" if (x * 5 + y * 3) % 8 == 0 or y == 5 else "M"]))
        spotted(rnd, img, p, SPOTS[stage])
        for i, side in enumerate("nesw"):
            for y, row in enumerate(letters[side]):
                for x, c in enumerate(row):
                    if c == "#":
                        img.putpixel((x + 5 * (i % 2), 6 + y + 5 * (i // 2)), rgb(p["l" if y < 2 else "m"]))
        save(f"block/{stage}weather_vane", img)


def lightning_parasol():
    """Clean when it is new, so that the first green is seen."""
    for stage, p in {**AGED, "": NEW}.items():
        metal = AGED_METAL[stage]
        rnd = random.Random(41)

        def plate(x, y):
            """Sheets of copper with seams, and rivets along them."""
            if y % 8 == 7:
                return "d"
            if x % 8 == 0:
                return "d"
            if x % 8 == 1 or y % 8 == 0:
                return "h" if x % 8 == 1 and y % 8 == 3 else "l"
            return rnd.choice("mmmmmlr")
        full, corner = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16), CLEAR)
        for y in range(16):
            for x in range(16):
                full.putpixel((x, y), rgb(p[plate(x, y)]))
        spotted(rnd, full, p, (SPOTS[stage] if stage else 0) * 1.4)
        for y in range(16):
            for x in range(y + 1):
                corner.putpixel((x, y), rgb(p["o"]) if x == y else full.getpixel((x, y)))
        save(f"block/{stage}lightning_parasol_cloth", full)
        save(f"block/{stage}lightning_parasol_corner", corner)
        fringe = Image.new("RGBA", (16, 16), CLEAR)
        for x in range(16):
            for y in range(3 if x % 4 in (1, 2) else 2):
                fringe.putpixel((x, y), rgb(p["l" if y == 0 else "d" if y == 2 or x % 4 == 3 else "m"]))
        save(f"block/{stage}lightning_parasol_fringe", fringe)
        shaft = Image.new("RGBA", (16, 16))
        for y in range(16):
            for x in range(16):
                shaft.putpixel((x, y), rgb(metal["LMDM"[x % 4]]))
        spotted(rnd, shaft, p, (SPOTS[stage] if stage else 0))
        save(f"block/{stage}lightning_parasol_pole", shaft)
        art(f"item/{stage}lightning_parasol", [
            "......LMD.......",
            ".......M........",
            "......ohoo......",
            "....oohllmoo....",
            "..oohhlllmmdoo..",
            ".ohhalllllmmddo.",
            "ohhhalllmmmmmddo",
            "ohlllllmmmbbmddo",
            "ooloolmoomaoodoo",
            ".o..o..LD..o..o.",
            ".......LD.......",
            ".......LD.......",
            ".......LD.......",
            ".......LD.......",
            ".....OMMMDO.....",
            "....OLMMMDDO....",
        ], p, metal)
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
        art(f"item/{stage}copper_umbrella", rows, p, AGED_METAL[stage])
        name = f"item/{stage}copper_umbrella_open_cloth"
        img = canopy(name, p, seed=3)
        spotted(rnd, img, p, SPOTS[stage])
        save(name, img)
        pole(f"item/{stage}copper_umbrella_pole", AGED_METAL[stage])


# ---------------------------------------------------------------- sky lanterns
def sky_lanterns():
    """Grey paper that the game tints, and on top of that the hoop and the light of the flame. See client/SkyLanternModel.java for what is where."""
    paper, flame = dict(o="8c8c8c", d="bcbcbc", m="dcdcdc", l="f0f0f0", h="ffffff"), dict(H="6b4a26", F="ffe28a", f="ffb23e", Y="fff6cf")
    rows = [
        "................",
        ".....oooooo.....",
        "....olllmmdo....",
        "...ollhlmmmdo...",
        "..ollhllmmmmdo..",
        "..olhllllmmmdo..",
        "..olhllllmmmdo..",
        "..olllFFFFmmdo..",
        "..ollFFYYFFmdo..",
        "..odlFYYYYFmdo..",
        "...odFYYYYFdo...",
        "....oFFYYFFo....",
        "....HHHHHHHH....",
        ".......fF.......",
        ".......Ff.......",
        "................",
    ]
    art("item/sky_lantern", ["".join(c if c in flame else "." for c in row) for row in rows], flame)
    art("item/sky_lantern_paper", ["".join("l" if c in "FY" and y < 12 else c if c in paper else "." for c in row) for y, row in enumerate(rows)], paper)
    rnd = random.Random(23)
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
                bag.putpixel((x, y), rgb(paper["l" if (a + b) % 3 else "h"]))
        for y in range(high):
            up = low + high - 1 - y
            for x in range(4 * size):
                along = x % size
                edge = along in (0, size - 1)
                tone = "d" if edge and size > 8 else "m" if up > 11 or edge else rnd.choice("lllh")
                if up in (5, 13) and high > 2:
                    tone = "d"
                bag.putpixel((x, v + size + y), rgb(paper[tone]))
                if low == 0 and y == high - 1:
                    light.putpixel((x, v + size + y), rgb(flame["H"]))
                else:  # the flame shines through the paper, most of all low down in the middle
                    from_middle = abs(along - (size - 1) / 2) / (size / 2)
                    glow = max(0, 1 - up / 15 - 0.45 * from_middle ** 2)
                    if glow > 0:
                        light.putpixel((x, v + size + y), rgb("ffdc86", int(235 * glow)))
    save("entity/sky_lantern", bag)
    save("entity/sky_lantern_flame", light)


# ---------------------------------------------------------------- beach towel and deck chair
def beach():
    """White cloth, and on top of it what takes the colour. The towel is 14 wide and 30 long, with a fringe at both ends."""
    rnd = random.Random(4)
    white, tint = {"l": "fffaf0", "m": "f4ecdd", "d": "e2d7c3"}, {"l": "ffffff", "m": "ececec", "d": "cfcfcf"}

    def weave(img, x, y, shades, edge):
        img.putpixel((x, y), rgb(shades["d" if edge else rnd.choice("lmmmm")]))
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
    wood = Image.new("RGBA", (16, 16), CLEAR)
    for y in range(16):
        shade = ("c79a5f", "b98a50", "d2a76c", "ab7d46")[y % 4]
        for x in range(16):
            wood.putpixel((x, y), rgb("a27540" if rnd.random() < 0.07 else shade))
    save("block/deck_chair_wood", wood)
    icon = [
        "....f.f.f.f.....",
        "...oRRRRRRRRo...",
        "...oRRRRRRRSo...",
        "...ohhhhhhhwo...",
        "...oRRRRRRRSo...",
        "...ohhhhhhhwo...",
        "...oRRRRRRRSo...",
        "...oRRRRRRRSo...",
        "...oRRRRRRRSo...",
        "...oRRRRRRRSo...",
        "...oRRRRRRRSo...",
        "...ohhhhhhhwo...",
        "...oRRRRRRRSo...",
        "...ohhhhhhhwo...",
        "...oSSSSSSSSo...",
        "....f.f.f.f.....",
    ]
    chair = [
        "...KKKKKKKKKK...",
        "...LRRhRRhRRL...",
        "...LRRhRRhRRL...",
        "...LRRhRRhRRL...",
        "...LRRhRRhRRL...",
        "...LRRhRRhRRL...",
        "...LRRhRRhRRL...",
        "..LoSSwSSwSSoL..",
        "..LRRRhRRhRRRL..",
        "..LRRRhRRhRRRL..",
        "..KKKKKKKKKKKK..",
        "..DL........LD..",
        "...DL......LD...",
        "..LD........DL..",
        "..LD........DL..",
        "..D..........D..",
    ]
    timber = dict(K="8a6134", L="c79a5f", D="8a6134")
    for name, rows in (("beach_towel", icon), ("deck_chair", chair)):
        art(f"item/{name}", ["".join("." if c in "oRS" else c for c in row) for row in rows], dict(h="fffaf0", w="dfd3c0", f="f4ecdd"), timber)
        art(f"item/{name}_stripes", ["".join(c if c in "oRS" else "." for c in row) for row in rows], dict(o="7c7c7c", R="ffffff", S="d2d2d2"))


# ---------------------------------------------------------------- snow on parasols and awnings
def snow_cover():
    """256x512. client/SnowCover.java says what is where: the parts are laid out like those of creatures, a top with its four sides below it."""
    img = Image.new("RGBA", (256, 512), CLEAR)
    rnd = random.Random(12)
    tones = dict(h="ffffff", l="f6fafc", m="e9f1f6", d="d3e1eb", s="bfd2e0")
    cos = math.cos(math.radians(22.5))

    def tone(side=False):
        roll = rnd.random()
        return "d" if side and roll < 0.5 else "m" if side or roll < 0.16 else "h" if roll < 0.55 else "l"
    for y in range(56):
        for x in range(200):
            img.putpixel((x, y), rgb(tones[tone(y > 49)]))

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
            for _ in range(width * length // 26):
                x0, y0 = rnd.randrange(width), rnd.randrange(length)
                holes |= {(x0 + dx, y0 + dy) for dx in range(rnd.choice((1, 2, 3))) for dy in range(rnd.choice((1, 2)))}
        rows = math.ceil(thick)
        for x in range(width):
            for y in range(length):
                if not inside(x, y) or y < edge[x] or (x, y) in holes:
                    continue
                img.putpixel((u + length + x, v + y), rgb(tones["d" if y == edge[x] else tone()]))
            for y in range(rows):
                if inside(x, 0) and edge[x] == 0 and depth:
                    img.putpixel((u + 2 * length + width + width - 1 - x, v + length + y), rgb(tones["m" if y == rows - 1 else tone()]))
        if depth:
            for z in range(length):
                for y in range(rows):  # only where there is snow up to that end
                    if inside(0, z):
                        img.putpixel((u + z, v + length + y), rgb(tones[tone(True)]))
                    if inside(width - 1, length - 1 - z):
                        img.putpixel((u + length + width + z, v + length + y), rgb(tones[tone(True)]))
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
    wire = dict(k="24302a", K="3a4a40")
    bulbs = dict(R="ff6b5e", r="c93a32", Y="ffe08a", y="e0a63c", B="7cc4ff", b="3b7fd0", G="6fd05a", g="3f9a3c", W="fff8e8", w="d8cdb4")
    rows = [
        "k..............k",
        "kk............kk",
        ".kk..........kk.",
        "..kk........kk..",
        ".KKkk......kkKK.",
        ".RR.kkk..kkk.GG.",
        "RRRr.KkkkkK.GGGg",
        "RRRr.YYKKBB.GGGg",
        ".Rr.YYYyBBBb.Gg.",
        "....YYYyBBBb....",
        ".....Yy..Bb.....",
        "................",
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
    tunic = dict(o="4a2a16", d="7a4a2a", m="98603a", l="b67a4e")
    art("item/clothesline", [
        "................",
        "................",
        "...M........M...",
        "tutMtututututMtu",
        "...DooooooooD...",
        "..ommlo..olmmo..",
        ".ommmmloolmmmdo.",
        ".ommmmmmmmmmmdo.",
        ".oddommmmmmoddo.",
        "..oo.ommmmdo.oo.",
        ".....ommmmdo....",
        ".....ommmmdo....",
        ".....ommmmdo....",
        ".....oddddddo...".replace("ddddddo", "dddddo."),
        "......ooooo.....",
        "................",
    ], rope, tunic, WOOD)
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
    img = Image.new("RGBA", (16, 16), rgb(WOOD["L"]))
    for y in range(8):
        for x in range(16):
            img.putpixel((x, y), rgb(rope["t" if (x + y) % 3 else "u"]))
    for y in range(8, 16):
        for x in range(16):
            img.putpixel((x, y), rgb(WOOD["M" if y in (9, 13) else "L"]))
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
    # The stripes are grey pictures of their own, laid over the white cloth and tinted by the game.
    red, red2, white, white2, hem = map(rgb, ("ffffff", "dadada", "fbf5e8", "e4dac8", "a6a6a6"))

    def split(name, img):
        cloth, stripes = img.copy(), Image.new("RGBA", (16, 16), CLEAR)
        for y in range(16):
            for x in range(16):
                p = img.getpixel((x, y))
                if p in (red, red2, hem):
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
            c = red if stripe(x) else white
            if (x * 7 + y * 5) % 11 == 0 or x % 8 in (1, 5):
                c = red2 if stripe(x) else white2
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

    wood = Image.new("RGBA", (16, 16))
    base = Image.new("RGBA", (16, 16))
    rnd = random.Random(4)
    for y in range(16):
        for x in range(16):
            key = "LMDM"[x % 4]
            if y in (3, 11):
                key = "O"
            wood.putpixel((x, y), rgb(POLE[key]))
            stone = ["9a938a", "8b847b", "aaa39a"][rnd.choice((0, 0, 0, 1, 2))]
            if x in (4, 11) or y in (4, 11):
                stone = "b9b2a8" if x == 4 or y == 4 else "746e66"
            base.putpixel((x, y), rgb(stone))
    save("block/patio_parasol_pole", wood)
    save("block/patio_parasol_base", base)

    # Rain sensor: a copper tray with a glass dish that fills with water.
    side = Image.new("RGBA", (16, 16), rgb("8a5a33"))
    for y in range(16):
        for x in range(16):
            tone = ("a06c40", "936039", "835430")[(x * 5 + y * 3) % 7 % 3]
            if y == 10:
                tone = "f0a884"
            elif y in (11, 12):
                tone = "c96d43" if (x + y) % 5 else "a8522f"
            elif y == 13:
                tone = "6b2f1c"
            side.putpixel((x, y), rgb(tone))
    save("block/rain_sensor_side", side)
    for inverted in (False, True):
        for wet in (False, True):
            top = Image.new("RGBA", (16, 16))
            for y in range(16):
                for x in range(16):
                    ring = min(x, y, 15 - x, 15 - y)
                    if ring == 0:
                        tone = "f0a884" if x + y < 15 else "a8522f"
                    elif ring == 1:
                        tone = ("5fae94" if (x * y) % 7 == 2 else "c96d43") if not inverted else ("5fae94" if (x + y) % 3 else "3f8573")
                    elif ring == 2:
                        tone = "6b2f1c"
                    elif wet:
                        tone = "2f6fd0" if (x + 2 * y) % 5 else "3f86e6"
                    else:
                        tone = "b9c4c4" if (x + 2 * y) % 5 else "cfd8d6"
                    top.putpixel((x, y), rgb(tone))
            # A drop in the middle: pale when wet, a dull outline when dry.
            for y, row in enumerate(["...o..", "..ooo.", ".oohoo", ".oooho", ".ooooo", "..ooo."]):
                for x, c in enumerate(row):
                    if c != ".":
                        top.putpixel((x + 4, y + 5), rgb(("bfe3ff" if c == "o" else "ffffff") if wet else ("7f8f90" if c == "o" else "a3b0b0")))
            save("block/rain_sensor" + ("_inverted" if inverted else "") + ("_wet" if wet else "") + "_top", top)

    # Stand: a blue glazed pot with a cream band and a tiny umbrella painted on it.
    glaze = dict(O="1f3b52", D="2f5a78", M="3f7698", L="5b97b8", H="8fc0d6", c="f1e6cc", s="d3c3a0", r="d8443a")
    side = art("block/umbrella_stand_side", [
        "OOOOOOOOOOOOOOOO",
        "OOOOOOOOOOOOOOOO",
        "OOOOOOOOOOOOOOOO",
        "OOOOOOOOOOOOOOOO",
        "OOOOOOOOOOOOOOOO",
        "HHHHHHLLLLLLMMMM",
        "DDDDDDDDDDDDDDDD",
        "LLLLHLLMMMMMDDDD",
        "LLLcccccccccsDDD",
        "LLLccccrrcccsDDD",
        "LLLcccrrrrccsDDD",
        "LLLccccOccccsDDD",
        "LLLccOcOccccsDDD",
        "LLLcccOcccccsDDD",
        "LLHLLLMMMMMDDDDD",
        "DDDDDDDDDDDOOOOO",
    ], glaze)
    del side
    art("block/umbrella_stand_top", [
        "................",
        "................",
        "................",
        "...HHHHHHHLLL...",
        "...HLLLLLLLLM...",
        "...HLOOOOOOLM...",
        "...HLOOOOOOLM...",
        "...HLOOOOOOLM...",
        "...HLOOOOOOLM...",
        "...LLOOOOOOLM...",
        "...LLOOOOOOLM...",
        "...LLLLLLLLMM...",
        "...LMMMMMMMMD...",
        "................",
        "................",
        "................",
    ], glaze)


def mod_icon():
    """128x128 picture for the mod list."""
    canopy_img = Image.open(TEX / "item/umbrella_canopy.png").convert("RGBA")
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
    icon.alpha_composite(Image.open(TEX / "item/umbrella_handle.png").convert("RGBA"))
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
    shroombrellas()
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
    beach()
    brellasmith()
    lines()
    blocks()
    mod_icon()
