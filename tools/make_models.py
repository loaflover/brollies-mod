#!/usr/bin/env python3
"""Writes the item models, block models and block states.

Run from anywhere:  python3 make_models.py
The sloped canopies need exact angles, so it is easier to calculate them than to type them.
You can also open the results in Blockbench and edit them by hand.
"""
import json
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "common/src/main/resources/assets/brollies"
NEW = ROOT / "common-26.4/src/main/resources/assets/brollies"
R = lambda n: round(n, 4) + 0.0


def write(path, data, out=OUT):
    file = out / f"{path}.json"
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(json.dumps(data, indent=2) + "\n")


def box(a, b, faces, tint=None):
    """faces: {direction: (texture, uv)}"""
    out = {}
    for side, (texture, uv) in faces.items():
        out[side] = {"uv": [R(n) for n in uv], "texture": texture}
        if tint is not None:
            out[side]["tintindex"] = tint
    return {"from": [R(n) for n in a], "to": [R(n) for n in b], "faces": out}


# Corner order of the top and bottom faces in the game: (which x, which z), 0 = low, 1 = high.
CORNERS = {"up": [(0, 0), (0, 1), (1, 1), (1, 0)], "down": [(0, 1), (0, 0), (1, 0), (1, 1)]}


def fit_uv(face, want):
    """Finds the uv box and rotation that put the wanted (u, v) on each corner of a flat face."""
    us = sorted({u for u, _ in want.values()})
    vs = sorted({v for _, v in want.values()})
    for u1, u2 in (us, us[::-1]):
        for v1, v2 in (vs, vs[::-1]):
            table = [(u1, v1), (u1, v2), (u2, v2), (u2, v1)]
            for turn in range(4):
                if all(want[c] == table[(i + turn) % 4] for i, c in enumerate(CORNERS[face])):
                    return {"uv": [R(u1), R(v1), R(u2), R(v2)], **({"rotation": turn * 90} if turn else {})}
    raise ValueError("no fit")


def slope(side, radius, y, length, angle, across, uv_across, uv_along, texture, tint=None):
    """A thin sloped sheet. It starts `radius` from the middle at height `y` and runs outwards and down."""
    sign = 1 if side in "se" else -1
    a = math.radians(angle)
    start = 8 + sign * radius
    pivot_y = y
    if not -16 <= start + sign * length <= 32:  # model limits: measure from the outer edge instead
        pivot_y = y - length * math.sin(a)
        end = start + sign * length * math.cos(a)
        start, pivot = end - sign * length, end
    else:
        pivot = start
    lo, hi = sorted((start, start + sign * length))
    t0, t1 = 8 + across[0], 8 + across[1]
    if side in "ns":
        a3, b3, origin = [t0, pivot_y, lo], [t1, pivot_y, hi], [8, pivot_y, pivot]
        axis, turn = "x", sign * angle
    else:
        a3, b3, origin = [lo, pivot_y, t0], [hi, pivot_y, t1], [pivot, pivot_y, 8]
        axis, turn = "z", -sign * angle
    want = {}
    for cx in (0, 1):
        for cz in (0, 1):
            along, sideways = (cz, cx) if side in "ns" else (cx, cz)
            outer = along if sign > 0 else 1 - along
            want[(cx, cz)] = (R(uv_across[sideways]), R(uv_along[outer]))
    faces = {}
    for face in ("up", "down"):
        faces[face] = {**fit_uv(face, want), "texture": texture}
        if tint is not None:
            faces[face]["tintindex"] = tint
    return {"from": [R(n) for n in a3], "to": [R(n) for n in b3],
            "rotation": {"origin": [R(n) for n in origin], "axis": axis, "angle": turn}, "faces": faces}


def shaft(x0, x1, y0, y1, texture, u, z0=None, z1=None, v=(0, 16), caps=True):
    z0, z1 = (x0 if z0 is None else z0), (x1 if z1 is None else z1)
    wx, wz = x1 - x0, z1 - z0
    faces = {
        "north": (texture, (u, v[0], u + wx, v[1])), "south": (texture, (u + 2, v[0], u + 2 + wx, v[1])),
        "west": (texture, (u + 1, v[0], u + 1 + min(wz, 3), v[1])), "east": (texture, (u + 1, v[0], u + 1 + min(wz, 3), v[1])),
    }
    if caps:
        faces["up"] = (texture, (u, 0, u + wx, min(wz, 4)))
        faces["down"] = (texture, (u + 2, 0, u + 2 + wx, min(wz, 4)))
    return box((x0, y0, z0), (x1, y1, z1), faces)


# ---------------------------------------------------------------- umbrellas
PATTERNS = ("stripes", "dots", "rim", "creeper", "flowers", "stars", "hearts", "moon", "fish", "lightning")  # in the order of UmbrellaPattern


def patterned(parts):
    """The cloth pieces once more, drawn on top with the pattern picture. Tint 2 is the colour of the pattern."""
    out = []
    for part in parts:
        faces = {s: {**f, "texture": "#pattern", "tintindex": 2} for s, f in part["faces"].items() if f["texture"] == "#cloth"}
        if faces:
            out.append({**part, "faces": faces})
    return out


def umbrella_templates():
    top, in_len, out_len = 22, 10.5, 6
    in_r = in_len * math.cos(math.radians(22.5))
    in_y = top - in_len * math.sin(math.radians(22.5))
    rim = in_r + out_len * math.cos(math.radians(45))
    split = 16 * in_len / (in_len + out_len)
    u = lambda t: 8 + 8 * t / rim
    parts = []
    for side in "nsew":
        parts.append(slope(side, 0, top, in_len, 22.5, (-in_r, in_r), (u(-in_r), u(in_r)), (0, split), "#cloth", 0))
        parts.append(slope(side, in_r, in_y, out_len, 45, (-rim, rim), (0, 16), (split, 16), "#cloth", 0))
    parts.append(shaft(7.5, 8.5, 1.5, 24.5, "#pole", 0))
    parts.append(shaft(7.25, 8.75, -4, 1.5, "#pole", 8, v=(0, 5)))
    parts.append(shaft(7.25, 8.75, -5.5, -4, "#pole", 8, z0=4.5, z1=8.75, v=(6, 8)))
    parts.append(shaft(7.25, 8.75, -4, -2.5, "#pole", 8, z0=4.5, z1=6, v=(9, 10)))
    hand = {"rotation": [18, 0, 8], "translation": [0, 6.5, 0.5], "scale": [1, 1, 1]}
    # In first person the canopy sits high up, so it frames the view instead of blocking it.
    first = {"rotation": [4, 0, 6], "translation": [4, 13, -2.5], "scale": [0.7, 0.7, 0.7]}
    # No left hand entries: the game mirrors the right hand ones by itself.
    display = {"thirdperson_righthand": hand, "firstperson_righthand": first}
    write("models/item/template_umbrella_open", {
        "gui_light": "side", "textures": {"particle": "#cloth"}, "elements": parts, "display": display})
    write("models/item/template_umbrella_open_pattern", {
        "gui_light": "side", "textures": {"particle": "#cloth"}, "elements": parts + patterned(parts), "display": display})

    # Closed: point down, handle up, standing on y = 0.
    def cloth(half, y0, y1, v):
        uv = (8 - half, v[0], 8 + half, v[1])
        faces = {s: ("#cloth", uv) for s in ("north", "south", "east", "west")}
        faces["up"] = faces["down"] = ("#cloth", (8 - half, 9, 8 + half, 9 + 2 * half))
        return box((8 - half, y0, 8 - half), (8 + half, y1, 8 + half), faces, 0)

    closed = [
            shaft(7.5, 8.5, 0, 21, "#pole", 0),
            cloth(1, 3, 7, (2, 6)), cloth(1.5, 7, 13, (5, 10)), cloth(2, 13, 18.5, (10, 15)),
            shaft(7.25, 8.75, 21, 25, "#pole", 8, v=(0, 4)),
            shaft(7.25, 8.75, 25, 26.5, "#pole", 8, z0=4.5, z1=8.75, v=(6, 8)),
            shaft(7.25, 8.75, 23.5, 25, "#pole", 8, z0=4.5, z1=6, v=(9, 10)),
    ]
    write("models/item/template_umbrella_closed", {"gui_light": "side", "textures": {"particle": "#cloth"}, "elements": closed})
    write("models/item/template_umbrella_closed_pattern", {
        "gui_light": "side", "textures": {"particle": "#cloth"}, "elements": closed + patterned(closed)})

    for name in ("umbrella", "paper_umbrella", "copper_umbrella", "phantom_umbrella"):
        textures = {"cloth": f"brollies:item/{name}_open_cloth", "pole": f"brollies:item/{name}_pole"}
        for pose in ("open", "closed"):
            write(f"models/item/{name}_{pose}", {"parent": f"brollies:item/template_umbrella_{pose}", "textures": textures})
        layers = {"layer0": "brollies:item/umbrella_canopy", "layer1": "brollies:item/umbrella_handle"} \
            if name == "umbrella" else {"layer0": f"brollies:item/{name}"}
        # The game takes the last one that fits, so the more exact ones come later.
        overrides = []
        for value, pose in ((0, ""), (0.5, "_open"), (1.0, "_closed")):
            if pose:
                overrides.append({"predicate": {"brollies:pose": value}, "model": f"brollies:item/{name}{pose}"})
            for i, pattern in enumerate(PATTERNS if name == "umbrella" else ()):
                model = f"{name}{pose}_{pattern}"
                overrides.append({"predicate": {**({"brollies:pose": value} if pose else {}), "brollies:pattern": (i + 1) / 10}, "model": f"brollies:item/{model}"})
                write(f"models/item/{model}", {"parent": f"brollies:item/template_umbrella{pose}_pattern", "textures": {
                    **textures, "pattern": f"brollies:item/pattern_{pattern}"}} if pose else {
                    "parent": "minecraft:item/generated", "textures": {**layers, "layer2": f"brollies:item/pattern_{pattern}_icon"}})
        write(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": layers, "overrides": overrides})


# ---------------------------------------------------------------- shroombrellas
# One 64x64 picture per colour, so 4 pixels are 1 step of uv and 1 pixel is 1/16 block, like on a normal block.
# Top left: the cap from above. Top right: the gills from below. Below them: cap sides, stem, and the folded cap.
def px(*n, size=64):
    return tuple(v * 16 / size for v in n)


# How the picture is laid out: its size, the middle of the cap, the middle of the gills, and the row of y = 0 on the sides.
HELD = (64, 16, 48, 58)
PARASOL = (128, 24, 88, 88)


def cap_box(x0, y0, z0, x1, y1, z1, skip=(), down="gills", sheet=HELD):
    """A piece of the cap. Coordinates are from the middle of the stem; every pixel lands where it belongs on the cap."""
    size, mid, gills, bottom = sheet
    at = lambda *n: px(*n, size=size)
    under = gills if down == "gills" else mid
    faces = {"up": at(x0 + mid, z0 + mid, x1 + mid, z1 + mid), "down": at(x0 + under, z1 + mid, x1 + under, z0 + mid),
             "north": at(mid - x1, bottom - y1, mid - x0, bottom - y0), "south": at(x0 + mid, bottom - y1, x1 + mid, bottom - y0),
             "west": at(z0 + mid, bottom - y1, z1 + mid, bottom - y0), "east": at(mid - z1, bottom - y1, mid - z0, bottom - y0)}
    return box((8 + x0, y0, 8 + z0), (8 + x1, y1, 8 + z1), {s: ("#shroom", uv) for s, uv in faces.items() if s not in skip})


def cap_layer(radius, corner, y0, y1, sheet=HELD):
    """A square slab with its corners cut off, so the cap looks round."""
    c = radius - corner
    return [cap_box(-c, y0, -radius, c, y1, radius, sheet=sheet), cap_box(c, y0, -c, radius, y1, c, ("west",), sheet=sheet),
            cap_box(-radius, y0, -c, -c, y1, c, ("east",), sheet=sheet)]


def cap_lip(radius, corner, y0, y1, sheet=HELD):
    """The rim that hangs down around the gills."""
    c, i = radius - corner, radius - 2
    out = []
    for s in (-1, 1):
        lo, hi = sorted((s * i, s * radius))
        out += [cap_box(-c, y0, lo, c, y1, hi, ("up",), "cap", sheet), cap_box(lo, y0, -c, hi, y1, c, ("up",), "cap", sheet)]
        for t in (-1, 1):
            x0, x1 = sorted((s * (c - 2), s * c))
            z0, z1 = sorted((t * (c - 2), t * i))
            out.append(cap_box(x0, y0, z0, x1, y1, z1, ("up",), "cap", sheet))
            x0, x1 = sorted((s * c, s * i))
            z0, z1 = sorted((t * (c - 2), t * c))
            out.append(cap_box(x0, y0, z0, x1, y1, z1, ("up",), "cap", sheet))
    return out


def stem(half, y0, y1, row=None):
    row = 47 - y1 if row is None else row
    side = px(43 - half, row, 43 + half, row + y1 - y0)
    end = px(43 - half, 56, 43 + half, 56 + 2 * half)
    return box((8 - half, y0, 8 - half), (8 + half, y1, 8 + half),
               {**{s: ("#shroom", side) for s in ("north", "south", "east", "west")}, "up": ("#shroom", end), "down": ("#shroom", end)})


def shroombrellas():
    # Same grip and reach as the other umbrellas. Red is a tall dome, brown is wide and flat, like the giant mushrooms.
    hand = {"rotation": [18, 0, 8], "translation": [0, 6.5, 0.5], "scale": [1, 1, 1]}
    # Held further out than the cloth ones, because the thick stem would fill the view.
    first = {"red": {"rotation": [4, 0, 6], "translation": [6.5, 12, -8], "scale": [0.55, 0.55, 0.55]},
             "brown": {"rotation": [4, 0, 4], "translation": [7, 13, -9], "scale": [0.65, 0.65, 0.65]}}
    shapes = {
        "red": cap_lip(13, 4, 13, 15) + cap_layer(13, 4, 15, 18) + cap_layer(11, 4, 18, 21) + cap_layer(8, 3, 21, 24)
               + cap_layer(4, 1, 24, 25) + [stem(1.75, -3, 15), stem(2.75, 9, 10)],
        "brown": cap_lip(15, 4, 15, 17) + cap_layer(15, 4, 17, 19) + cap_layer(11, 4, 19, 21) + cap_layer(5, 2, 21, 22)
                 + [stem(1.75, -3, 17), stem(2.75, 11, 12)],
    }

    # Closed: point down and stem up, like the other closed umbrellas.
    def fold(half, y0, y1):
        side, end = px(51 - half, 52 - y1, 51 + half, 52 - y0), px(51 - half, 56, 51 + half, 56 + 2 * half)
        return box((8 - half, y0, 8 - half), (8 + half, y1, 8 + half),
                   {**{s: ("#shroom", side) for s in ("north", "south", "east", "west")}, "up": ("#shroom", px(48 - half, 16 - half, 48 + half, 16 + half)),
                    "down": ("#shroom", end)})

    closed = [fold(1, 2, 4), fold(2, 4, 8), fold(2.5, 8, 17), stem(1.5, 17, 25, 34), stem(2, 25, 28, 50)]
    for colour, parts in shapes.items():
        name = f"{colour}_shroombrella"
        textures = {"particle": "#shroom", "shroom": f"brollies:item/{name}_model"}
        write(f"models/item/{name}_open", {"gui_light": "side", "textures": textures, "elements": parts + [stem(2.25, -6, -3)],
                                           "display": {"thirdperson_righthand": hand, "firstperson_righthand": first[colour]}})
        write(f"models/item/{name}_closed", {"gui_light": "side", "textures": textures, "elements": closed})
        write(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"brollies:item/{name}"}, "overrides": [
            {"predicate": {"brollies:pose": 0.5}, "model": f"brollies:item/{name}_open"},
            {"predicate": {"brollies:pose": 1.0}, "model": f"brollies:item/{name}_closed"}]})


# ---------------------------------------------------------------- blocks
def parasol():
    pole, base = "#pole", "#base"
    lower = [
        box((4, 0, 4), (12, 2, 12), {"up": (base, (4, 4, 12, 12)), "down": (base, (4, 4, 12, 12)),
                                    **{s: (base, (4, 10, 12, 12)) for s in ("north", "south", "east", "west")}}),
        box((6, 2, 6), (10, 3, 10), {"up": (base, (6, 6, 10, 10)),
                                    **{s: (base, (6, 10, 10, 11)) for s in ("north", "south", "east", "west")}}),
        shaft(7, 9, 3, 16, pole, 0, v=(3, 16), caps=False),
    ]
    write("models/block/patio_parasol_lower", {
        "parent": "minecraft:block/block",
        "textures": {"particle": "brollies:block/patio_parasol_cloth", "pole": "brollies:block/patio_parasol_pole",
                     "base": "brollies:block/patio_parasol_base"}, "elements": lower})

    # The extra piece in a parasol that was made taller.
    write("models/block/patio_parasol_middle", {
        "parent": "minecraft:block/block",
        "textures": {"particle": "brollies:block/patio_parasol_pole", "pole": "brollies:block/patio_parasol_pole"},
        "elements": [shaft(7, 9, 0, 16, pole, 0, caps=False)]})

    cos, sin, rim_y = math.cos(math.radians(22.5)), math.sin(math.radians(22.5)), 16
    top = rim_y + 24 / cos * sin
    step = lambda r: top - r / cos * sin
    upper = [shaft(7, 9, 0, 16, pole, 0, caps=False), shaft(7, 9, 16, top - 0.5, pole, 0, v=(0, 9), caps=False),
             shaft(7, 9, top - 0.6, top + 2.4, pole, 0, v=(0, 3))]
    # Everything made of cloth is there twice: white, and then the tinted stripes on top.
    layers = [("", None), ("_stripes", 0)]
    for layer, tint in layers:
        canopy(upper, layer, tint, step, cos)
    folded = [shaft(7, 9, 0, 16, pole, 0, caps=False), shaft(7, 9, 16, top - 0.5, pole, 0, v=(0, 9), caps=False),
              shaft(7, 9, top - 0.6, top + 2.4, pole, 0, v=(0, 3))]
    for layer, tint in layers:
        for half, y0, y1, v in ((1.6, 21, 25.5, (0, 4.5)), (2.3, 13, 21, (4.5, 12.5)), (2.9, 6, 13, (5, 12)), (2.3, 3.5, 6, (12, 14.5))):
            wall = (f"#cloth{layer}", (8 - half, v[0], 8 + half, v[1]))
            cap = (f"#cloth{layer}", (8 - half, 8 - half, 8 + half, 8 + half))
            folded.append(box((8 - half, y0, 8 - half), (8 + half, y1, 8 + half),
                              {**{s: wall for s in ("north", "south", "east", "west")}, "up": cap, "down": cap}, tint))
    textures = {"particle": "brollies:block/patio_parasol_cloth", "pole": "brollies:block/patio_parasol_pole",
                **{t + l: f"brollies:block/patio_parasol_{t}{l}" for t in ("cloth", "corner", "fringe") for l, _ in layers}}
    for name, parts in (("upper", upper), ("folded", folded)):
        write(f"models/block/patio_parasol_{name}", {
            "parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout",
            "textures": textures, "elements": parts})
    parasol_state("patio_parasol", "near")
    write("models/item/patio_parasol", {"parent": "minecraft:item/generated", "textures": {
        "layer0": "brollies:item/patio_parasol", "layer1": "brollies:item/patio_parasol_stripes"}})


def parasol_state(name, closed_lamp):
    """The four parts, plus the lantern. On a closed mushroom it hangs further out, past the folded cap."""
    parts = [({"half": "lower", "middle": "false"}, "lower"), ({"half": "lower", "middle": "true"}, "middle"),
             ({"half": "upper", "open": "true"}, "upper"), ({"half": "upper", "open": "false"}, "folded")]
    out = [{"when": when, "apply": {"model": f"brollies:block/{name}_{part}"}} for when, part in parts]
    for lamp in ("lantern", "soul"):
        for is_open, place in (("true", "near"), ("false", closed_lamp)):
            out.append({"when": {"half": "upper", "open": is_open, "lamp": lamp}, "apply": {"model": f"brollies:block/parasol_{lamp}_{place}"}})
    write(f"blockstates/{name}", {"multipart": out})


def lamps():
    """The game's own lantern on a short arm. Its shape and uv are those of the normal hanging lantern."""
    for place, x in (("near", 14), ("far", 19)):
        body = {**{s: ("#lantern", (0, 2, 6, 9)) for s in ("north", "south", "east", "west")},
                "up": ("#lantern", (0, 9, 6, 15)), "down": ("#lantern", (0, 9, 6, 15))}
        cap = {**{s: ("#lantern", (1, 0, 5, 2)) for s in ("north", "south", "east", "west")}, "up": ("#lantern", (1, 10, 5, 14))}
        arm = {s: ("#pole", (0, 0, min(16, x - 8), 1)) for s in ("north", "south", "up", "down")}
        arm["east"] = ("#pole", (0, 0, 1, 1))
        parts = [box((x - 3, 0, 5), (x + 3, 7, 11), body), box((x - 2, 7, 6), (x + 2, 9, 10), cap),
                 box((x - 0.5, 9, 7.5), (x + 0.5, 11.5, 8.5), {s: ("#pole", (4, 0, 5, 2.5)) for s in ("north", "south", "east", "west")}),
                 box((8, 11.5, 7.5), (x + 1, 12.5, 8.5), arm)]
        for lamp, texture in (("lantern", "lantern"), ("soul", "soul_lantern")):
            write(f"models/block/parasol_{lamp}_{place}", {
                "parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout",
                "textures": {"particle": f"minecraft:block/{texture}", "lantern": f"minecraft:block/{texture}", "pole": "brollies:block/patio_parasol_pole"},
                "elements": parts})


def mushroom_parasols():
    """The giant mushrooms. The solid shape in MushroomParasolBlock follows the lower two steps of each cap."""
    def trunk(half, y0, y1):
        side = px(96 - half, 80 - y1, 96 + half, 80 - y0, size=128)
        end = px(96 - half, 89 - half, 96 + half, 89 + half, size=128)
        return box((8 - half, y0, 8 - half), (8 + half, y1, 8 + half), {
            **{s: ("#shroom", side) for s in ("north", "south", "east", "west")}, "up": ("#shroom", end), "down": ("#shroom", end)})

    def bud(half, y0, y1):
        """A piece of the closed cap, which looks like a young, round mushroom."""
        side = px(72 - half, 82 - y1, 72 + half, 82 - y0, size=128)
        up, down = px(24 - half, 24 - half, 24 + half, 24 + half, size=128), px(88 - half, 24 - half, 88 + half, 24 + half, size=128)
        return box((8 - half, y0, 8 - half), (8 + half, y1, 8 + half), {
            **{s: ("#shroom", side) for s in ("north", "south", "east", "west")}, "up": ("#shroom", up), "down": ("#shroom", down)})

    P = PARASOL
    caps = {
        "red": cap_lip(24, 8, 9, 13, P) + cap_layer(24, 8, 13, 16, P) + cap_layer(20, 6, 16, 19, P) + cap_layer(14, 5, 19, 22, P)
               + cap_layer(7, 2, 22, 23, P) + [trunk(2.5, 0, 13), trunk(4, 5, 7)],
        "brown": cap_lip(24, 8, 12, 14, P) + cap_layer(24, 8, 14, 16, P) + cap_layer(16, 6, 16, 18, P) + cap_layer(7, 2, 18, 19, P)
                 + [trunk(2.5, 0, 14), trunk(4, 7, 9)],
        # The Nether ones: a drooping crimson dome, and a pointed warped hat.
        "crimson": cap_lip(24, 8, 7, 13, P) + cap_layer(24, 8, 13, 16, P) + cap_layer(20, 6, 16, 19, P) + cap_layer(13, 4, 19, 21, P)
                   + [trunk(2.5, 0, 13), trunk(4, 5, 7)],
        "warped": cap_lip(24, 8, 11, 14, P) + cap_layer(24, 8, 14, 16, P) + cap_layer(17, 6, 16, 18, P) + cap_layer(11, 4, 18, 20, P)
                  + cap_layer(6, 2, 20, 22, P) + cap_layer(3, 1, 22, 24, P) + [trunk(2.5, 0, 14), trunk(4, 7, 9)],
    }
    particles = {"red": "red_mushroom_block", "brown": "brown_mushroom_block", "crimson": "nether_wart_block", "warped": "warped_wart_block"}
    for colour, cap in caps.items():
        name = f"{colour}_mushroom_parasol"
        parts = {"lower": [trunk(4.5, 0, 3), trunk(3.5, 3, 5), trunk(2.5, 5, 16)], "middle": [trunk(2.5, 0, 16)], "upper": cap,
                 "folded": [trunk(2.5, 0, 5), bud(7, 5, 14), bud(5, 14, 17)]}
        for part, elements in parts.items():
            write(f"models/block/{name}_{part}", {
                "parent": "minecraft:block/block", "ambientocclusion": False,
                "textures": {"particle": f"minecraft:block/{particles[colour]}", "shroom": f"brollies:block/{name}"}, "elements": elements})
        parasol_state(name, "far")
        write(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"brollies:item/{name}"}})


def canopy(out, layer, tint, step, cos):
    for side in "nsew":
        for d in (-1, 1):  # left and right of the middle, mirrored
            def sheet(r0, r1, t0, t1, u, v, texture):
                across, uv = ((t0, t1), u) if d > 0 else ((-t1, -t0), u[::-1])
                out.append(slope(side, r0, step(r0), (r1 - r0) / cos, 22.5, across, uv, v, texture + layer, tint))
            sheet(0, 16, 0, 16, (0, 16), (0, 16), "#corner")
            sheet(16, 24, 0, 16, (0, 16), (0, 8), "#cloth")
            sheet(16, 24, 16, 24, (0, 8), (0, 8), "#corner")
    # Fringe hanging from the rim.
    fringe = (f"#fringe{layer}", (0, 0, 16, 3))
    for i in range(3):
        a = -16 + 16 * i
        for z in (-16, 32):
            out.append(box((a, 13, z), (a + 16, 16, z), {"north": fringe, "south": fringe}, tint))
            out.append(box((z, 13, a), (z, 16, a + 16), {"west": fringe, "east": fringe}, tint))


def stand():
    side, top = "#side", "#top"

    def wall(a, b):
        faces = {"up": (top, (a[0], a[2], b[0], b[2])), "down": (top, (3, 3, 3 + b[0] - a[0], 3 + b[2] - a[2]))}
        for s in ("north", "south"):
            faces[s] = (side, (a[0], 5, b[0], 16))
        for s in ("west", "east"):
            faces[s] = (side, (a[2], 5, b[2], 16))
        return box(a, b, faces)

    write("models/block/umbrella_stand", {
        "parent": "minecraft:block/block",
        "textures": {"particle": "brollies:block/umbrella_stand_side", "side": "brollies:block/umbrella_stand_side",
                     "top": "brollies:block/umbrella_stand_top"},
        "elements": [
            wall((3, 0, 3), (13, 11, 5)), wall((3, 0, 11), (13, 11, 13)),
            wall((3, 0, 5), (5, 11, 11)), wall((11, 0, 5), (13, 11, 11)),
            box((5, 0, 5), (11, 2, 11), {"up": (top, (5, 5, 11, 11)), "down": (top, (3, 3, 9, 5))}),
        ]})
    write("blockstates/umbrella_stand", {"variants": {"": {"model": "brollies:block/umbrella_stand"}}})
    write("models/item/umbrella_stand", {"parent": "brollies:block/umbrella_stand"})


def awning():
    """Drawn as if the wall is to the north. Two sheets and a fringe; the stripes lie on top like on the parasol."""
    cos, sin = math.cos(math.radians(22.5)), math.sin(math.radians(22.5))
    bar = "#pole"

    def rail(y0, y1, z0, z1):
        face = (bar, (0, 0, 16, 1))
        return box((0, y0, z0), (16, y1, z1), {**{s: face for s in ("north", "south", "up", "down")}, "east": (bar, (0, 0, 1, 1)), "west": (bar, (0, 0, 1, 1))})

    top, layers = 15, [("", None), ("_stripes", 0)]
    mid, edge = top - 16 * sin, top - 32 * sin
    opened, closed = [rail(14.5, 15.5, 0, 1), rail(edge - 1.1, edge - 0.1, 32 * cos - 1.1, 32 * cos - 0.1)], [rail(14.8, 15.8, 0, 1)]
    for layer, tint in layers:
        cloth, fringe = f"#cloth{layer}", (f"#fringe{layer}", (0, 0, 16, 3))
        opened += [slope("s", -8, top, 16, 22.5, (-8, 8), (0, 16), (0, 16), cloth, tint),
                   slope("s", -8 + 16 * cos, mid, 16, 22.5, (-8, 8), (0, 16), (0, 16), cloth, tint),
                   box((0, edge - 3, 32 * cos), (16, edge, 32 * cos), {"north": fringe, "south": fringe}, tint)]
        end = (cloth, (0, 0, 4, 4))
        roll = lambda y0, y1, z1: box((0, y0, 0.2), (16, y1, z1), {
            **{s: (cloth, (0, 16 - y1, 16, 16 - y0)) for s in ("north", "south")}, "up": (cloth, (0, 0, 16, z1)), "down": (cloth, (0, 0, 16, z1)), "east": end, "west": end}, tint)
        closed += [roll(11, 15, 4.2), box((0, 8, 3), (16, 11, 3), {"north": fringe, "south": fringe}, tint)]
    # The corner, as if the building's corner is to the north-east: it slopes down to the south and to the west.
    # The cloth of a side is as wide as it is deep here, or the two sides would not meet on the diagonal.
    c = 16 * cos
    around, tucked = [], [box((15, 14.8, 0), (16, 15.8, 1), {s: (bar, (0, 0, 1, 1)) for s in ("south", "west", "up", "down")})]
    ledge = (edge - 1.1, edge - 0.1)
    face = (bar, (0, 0, 16, 1))
    for x0, x1 in ((16 - 2 * c + 0.1, 16 - c), (16 - c, 16)):
        around.append(box((x0, ledge[0], 2 * c - 1.1), (x1, ledge[1], 2 * c - 0.1), {s: face for s in ("north", "south", "up", "down", "west")}))
        z0, z1 = 16 - x1, 16 - x0
        around.append(box((16 - 2 * c + 0.1, ledge[0], z0), (16 - 2 * c + 1.1, ledge[1], min(z1, 2 * c - 1.1)), {s: face for s in ("west", "east", "up", "down")}))
    for layer, tint in layers:
        cloth, cut, fringe = f"#cloth{layer}", f"#corner{layer}", (f"#fringe{layer}", (0, 0, 16, 3))
        near, far = (8 - c, 8), (8 - 2 * c, 8 - c)  # across the south side, from the middle of the block
        away = lambda pair: (-pair[1], -pair[0])  # the same strip across the west side
        for side, a, b, uv in (("s", near, far, (16, 0)), ("w", away(near), away(far), (0, 16))):
            around += [slope(side, -8, top, 16, 22.5, a, uv, (0, 16), cut, tint),
                       slope(side, -8 + c, mid, 16, 22.5, a, uv, (0, 16), cloth, tint),
                       slope(side, -8 + c, mid, 16, 22.5, b, uv, (0, 16), cut, tint)]
        for i in (0, 1):
            around += [box((16 - (i + 1) * c, edge - 3, 2 * c), (16 - i * c, edge, 2 * c), {"north": fringe, "south": fringe}, tint),
                       box((16 - 2 * c, edge - 3, i * c), (16 - 2 * c, edge, (i + 1) * c), {"west": fringe, "east": fringe}, tint)]
        side = (cloth, (0, 0, 4.2, 4))
        tucked += [box((11.8, 11, 0), (15.8, 15, 4.2), {**{s: side for s in ("south", "west")}, "up": (cloth, (0, 0, 4, 4)), "down": (cloth, (0, 0, 4, 4))}, tint),
                   box((13, 8, 3), (16, 11, 3), {s: (f"#fringe{layer}", (0, 0, 3, 3)) for s in ("north", "south")}, tint),
                   box((13, 8, 0), (13, 11, 3), {s: (f"#fringe{layer}", (0, 0, 3, 3)) for s in ("west", "east")}, tint)]
    textures = {"particle": "brollies:block/patio_parasol_cloth", "pole": "brollies:block/patio_parasol_pole",
                **{t + l: f"brollies:block/patio_parasol_{t}{l}" for t in ("cloth", "corner", "fringe") for l, _ in layers}}
    for name, parts in (("open", opened), ("closed", closed), ("corner_open", around), ("corner_closed", tucked)):
        write(f"models/block/awning_{name}", {"parent": "minecraft:block/block", "ambientocclusion": False,
                                              "render_type": "minecraft:cutout", "textures": textures, "elements": parts})
    write("blockstates/awning", {"variants": {
        f"corner={k},facing={f},open={o}": {"model": "brollies:block/awning_" + ("corner_" if k == "true" else "") + ("open" if o == "true" else "closed"), **({"y": y} if y else {})}
        for f, y in (("south", 0), ("west", 90), ("north", 180), ("east", 270)) for o in ("true", "false") for k in ("false", "true")}})
    write("models/item/awning", {"parent": "minecraft:item/generated", "textures": {
        "layer0": "brollies:item/awning", "layer1": "brollies:item/awning_stripes"}})


def chimes():
    t = "#chimes"
    sides = ("north", "south", "east", "west")

    def rod(x, z, y0, y1, half, u, caps=True):
        side = (t, (u, 0, u + 2 * half, min(16, y1 - y0)))
        cap = (t, (u, 0, u + 2 * half, 2 * half))
        return box((x - half, y0, z - half), (x + half, y1, z + half), {**{s: side for s in sides}, **({"up": cap, "down": cap} if caps else {})})

    disc = {**{s: (t, (0, 14, 6, 15.5)) for s in sides}, "up": (t, (0, 8, 6, 14)), "down": (t, (0, 8, 6, 14))}
    hung = [box((5, 11, 5), (11, 12.5, 11), disc)]
    for (x, z), low in zip(((5.8, 5.8), (10.2, 5.8), (10.2, 10.2), (5.8, 10.2)), (3, 1.5, 0.5, 2.2)):
        hung += [rod(x, z, 9.5, 11, 0.15, 12, False), rod(x, z, low, 9.5, 0.7, 0)]
    hung += [rod(8, 8, 3, 11, 0.15, 12, False), box((7, 5.5, 7), (9, 7, 9), {**{s: (t, (8, 8, 10, 9.5)) for s in sides}, "up": (t, (8, 8, 10, 10)), "down": (t, (8, 8, 10, 10))}),
             box((7, 0.5, 8), (9, 3, 8), {s: (t, (8, 11, 10, 13.5)) for s in ("north", "south")})]
    above = [rod(8, 8, 12.5, 16, 0.25, 12)]
    # Long enough to reach the pole of a parasol. On a wall the far end is hidden inside it.
    face = (t, (0, 14, 16, 15.5))
    beside = [rod(8, 8, 12.5, 13.5, 0.25, 12), box((7.25, 13.5, -7), (8.75, 15, 9), {
        "east": face, "west": face, "north": (t, (0, 14, 1.5, 15.5)), "south": (t, (0, 14, 1.5, 15.5)), "up": (t, (0, 14, 16, 15.5)), "down": (t, (0, 14, 16, 15.5))})]
    for side in ("up", "down"):
        beside[-1]["faces"][side]["rotation"] = 90
    for name, holder in (("above", above), ("beside", beside)):
        write(f"models/block/wind_chimes_{name}", {
            "parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout",
            "textures": {"particle": "brollies:block/wind_chimes", "chimes": "brollies:block/wind_chimes"}, "elements": hung + holder})
    write("blockstates/wind_chimes", {"variants": {
        "held=up": {"model": "brollies:block/wind_chimes_above"},
        **{f"held={d}": {"model": "brollies:block/wind_chimes_beside", **({"y": y} if y else {})}
           for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}}})
    write("models/item/wind_chimes", {"parent": "minecraft:item/generated", "textures": {"layer0": "brollies:item/wind_chimes"}})


def line_state(name, extra=()):
    """A line is drawn from west to east, and turned when it runs from north to south. Its ends reach into what holds them."""
    parts = []
    for axis, turn in (("x", {}), ("z", {"y": 90})):
        for when, model in (({}, name), ({"start": "true"}, f"{name}_start"), ({"end": "true"}, f"{name}_end"), *extra):
            parts.append({"when": {"axis": axis, **when}, "apply": {"model": f"brollies:block/{model}", **turn}})
    write(f"blockstates/{name}", {"multipart": parts})


def lines():
    def model(name, texture, parts):
        write(f"models/block/{name}", {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout",
                                       "textures": {"particle": texture, "t": texture}, "elements": parts})

    def rope(x0, x1, y, half, v, turn=None):
        face, tip = ("#t", (0, v, min(16, x1 - x0), v + 1)), ("#t", (0, v, 1, v + 1))
        out = box((x0, y - half, 8 - half), (x1, y + half, 8 + half), {**{s: face for s in ("north", "south", "up", "down")}, "west": tip, "east": tip})
        if turn:
            out["rotation"] = {"origin": [turn[0], y, 8], "axis": "z", "angle": turn[1]}
        return out

    # String lights: the wire dips once in every block, with a bulb at the lowest point and one on each slope.
    texture, long = "brollies:block/string_lights", 8 / math.cos(math.radians(22.5))
    parts = [rope(0, long, 12, 0.3, 12, (0, -22.5)), rope(16 - long, 16, 12, 0.3, 12, (16, 22.5))]
    for x in (16 / 6, 8, 16 - 16 / 6):
        y = 12 - min(x, 16 - x) * math.tan(math.radians(22.5))
        socket = {s: ("#t", (8, 0, 10, 2)) for s in ("north", "south", "east", "west", "up", "down")}
        glass = {**{s: ("#t", (0, 0, 3, 4)) for s in ("north", "south", "east", "west")}, "down": ("#t", (0, 4, 3, 7)), "up": ("#t", (0, 4, 3, 7))}
        bulb = box((x - 1.2, y - 4.4, 6.8), (x + 1.2, y - 1.2, 9.2), glass, 0)
        bulb["shade"] = False
        parts += [box((x - 0.8, y - 1.2, 7.2), (x + 0.8, y + 0.2, 8.8), socket), bulb]
    model("string_lights", texture, parts)
    model("string_lights_start", texture, [rope(-7, 0, 12, 0.3, 12)])
    model("string_lights_end", texture, [rope(16, 23, 12, 0.3, 12)])
    line_state("string_lights")
    # From 26.3 on, a bulb that takes no shade says so in another way.
    old = json.loads((OUT / "models/block/string_lights.json").read_text())
    write("models/block/string_lights", old, ROOT / "common-26.2/src/main/resources/assets/brollies")
    for part in parts:
        if part.pop("shade", True) is False:
            part["shade_direction_override"] = "up"
    write("models/block/string_lights", {**old, "elements": parts}, NEW)

    texture = "brollies:block/clothesline"
    model("clothesline", texture, [rope(0, 16, 13, 0.35, 0)])
    model("clothesline_start", texture, [rope(-7, 0, 13, 0.35, 0)])
    model("clothesline_end", texture, [rope(16, 23, 13, 0.35, 0)])
    wood = {**{s: ("#t", (0, 8, 1.2, 11)) for s in ("north", "south", "east", "west")}, "up": ("#t", (0, 8, 1.2, 9)), "down": ("#t", (0, 8, 1.2, 9))}
    model("clothesline_pegs", texture, [box((x - 0.6, 11.4, 7.2), (x + 0.6, 14.4, 8.8), wood) for x in (4.5, 11.5)])
    line_state("clothesline", (({"used": "true"}, "clothesline_pegs"),))
    for name in ("string_lights", "clothesline"):
        write(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"brollies:item/{name}"}})


def parasol_banner():
    """Only the arm, as if the pole is to the north. The banner itself is drawn by StandRenderer."""
    face, end = ("#pole", (0, 0, 14, 1)), ("#pole", (0, 0, 1, 1))
    bar = box((1, 11.5, 0), (15, 12.5, 1), {**{s: face for s in ("north", "south", "up", "down")}, "east": end, "west": end})
    arm = box((7.5, 11.5, -7), (8.5, 12.5, 0), {s: ("#pole", (0, 0, 1, 7)) for s in ("east", "west", "up", "down")})
    write("models/block/parasol_banner", {"parent": "minecraft:block/block", "ambientocclusion": False, "textures": {
        "particle": "brollies:block/patio_parasol_pole", "pole": "brollies:block/patio_parasol_pole"}, "elements": [bar, arm]})
    write("blockstates/parasol_banner", {"variants": {f"facing={f}": {"model": "brollies:block/parasol_banner", **({"y": y} if y else {})}
                                                      for f, y in (("south", 0), ("west", 90), ("north", 180), ("east", 270))}})


def hanging():
    # The umbrella itself is drawn by StandRenderer. This is only for the bits that fly off when it breaks.
    write("models/block/hanging_umbrella", {"textures": {"particle": "brollies:block/patio_parasol_cloth"}})
    write("blockstates/hanging_umbrella", {"variants": {"": {"model": "brollies:block/hanging_umbrella"}}})


def sensor():
    for inverted in (False, True):
        for wet in (False, True):
            name = "rain_sensor" + ("_inverted" if inverted else "") + ("_wet" if wet else "")
            side = ("#side", (0, 10, 16, 16))
            write(f"models/block/{name}", {
                "parent": "minecraft:block/thin_block",
                "textures": {"particle": "#side", "side": "brollies:block/rain_sensor_side", "bottom": "minecraft:block/oak_planks",
                             "top": f"brollies:block/{name}_top"},
                "elements": [box((0, 0, 0), (16, 6, 16), {**{s: side for s in ("north", "south", "east", "west")},
                                                         "up": ("#top", (0, 0, 16, 16)), "down": ("#bottom", (0, 0, 16, 16))})]})
    write("blockstates/rain_sensor", {"variants": {
        f"inverted={i},weather={w}": {"model": "brollies:block/rain_sensor" + ("_inverted" if i == "true" else "") + ("_wet" if w else "")}
        for i in ("false", "true") for w in range(3)}})
    write("models/item/rain_sensor", {"parent": "brollies:block/rain_sensor"})


def item_files():
    """Newer versions read these to find the model of an item. The old ones read "overrides" in the model, and ItemColors."""
    white = {"type": "minecraft:constant", "value": 0xFFFFFF}
    umbrella = [{"type": "brollies:cloth"}, white, {"type": "brollies:pattern"}]

    def model(name, tints=(), kind="minecraft:model"):
        return {"type": kind, "model": f"brollies:item/{name}", **({"tints": list(tints)} if tints else {})}

    def choose(what, cases, other):
        return {"type": "minecraft:select", "property": what, "cases": [{"when": w, "model": m} for w, m in cases], "fallback": other}

    def item(name, file):
        write(f"items/{name}", {"model": file}, NEW)

    for name in ("umbrella", "paper_umbrella", "copper_umbrella", "phantom_umbrella", "red_shroombrella", "brown_shroombrella"):
        wool = name == "umbrella"

        def look(pose):
            if not wool:
                return model(name + pose)
            kind = "brollies:glow_model"
            return choose("brollies:pattern", [(p, model(f"{name}{pose}_{p}", umbrella, kind)) for p in PATTERNS], model(name + pose, umbrella[:1]))
        # Held or worn it is open. Everywhere else it is an icon.
        item(name, choose("minecraft:display_context", [(["thirdperson_lefthand", "thirdperson_righthand", "firstperson_lefthand",
                                                         "firstperson_righthand", "head"], look("_open"))], look("")))
        for pose in ("_open", "_closed"):
            item(name + pose, look(pose))
    for name in ("patio_parasol", "awning"):
        item(name, model(name, (white, {"type": "brollies:stripes"})))
    for name in ("wind_chimes", "string_lights", "clothesline", "umbrella_stand", "rain_sensor",
                 *(f"{c}_mushroom_parasol" for c in ("red", "brown", "crimson", "warped"))):
        item(name, model(name))


if __name__ == "__main__":
    umbrella_templates()
    shroombrellas()
    parasol()
    mushroom_parasols()
    lamps()
    awning()
    chimes()
    lines()
    parasol_banner()
    hanging()
    stand()
    sensor()
    item_files()
