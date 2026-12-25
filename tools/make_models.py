#!/usr/bin/env python3
"""Writes the item models, block models and block states.

Run from anywhere:  python3 make_models.py
The sloped canopies need exact angles, so it is easier to calculate them than to type them.
You can also open the results in Blockbench and edit them by hand.
"""
import json
import math
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / "common/src/main/resources/assets/brollies"
R = lambda n: round(n, 4) + 0.0


def write(path, data):
    file = OUT / f"{path}.json"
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
    write("models/item/template_umbrella_open", {
        "gui_light": "side", "textures": {"particle": "#cloth"}, "elements": parts,
        "display": {"thirdperson_righthand": hand, "firstperson_righthand": first}})

    # Closed: point down, handle up, standing on y = 0.
    def cloth(half, y0, y1, v):
        uv = (8 - half, v[0], 8 + half, v[1])
        faces = {s: ("#cloth", uv) for s in ("north", "south", "east", "west")}
        faces["up"] = faces["down"] = ("#cloth", (8 - half, 9, 8 + half, 9 + 2 * half))
        return box((8 - half, y0, 8 - half), (8 + half, y1, 8 + half), faces, 0)

    write("models/item/template_umbrella_closed", {
        "gui_light": "side", "textures": {"particle": "#cloth"}, "elements": [
            shaft(7.5, 8.5, 0, 21, "#pole", 0),
            cloth(1, 3, 7, (2, 6)), cloth(1.5, 7, 13, (5, 10)), cloth(2, 13, 18.5, (10, 15)),
            shaft(7.25, 8.75, 21, 25, "#pole", 8, v=(0, 4)),
            shaft(7.25, 8.75, 25, 26.5, "#pole", 8, z0=4.5, z1=8.75, v=(6, 8)),
            shaft(7.25, 8.75, 23.5, 25, "#pole", 8, z0=4.5, z1=6, v=(9, 10)),
        ]})

    for name in ("umbrella", "paper_umbrella", "copper_umbrella", "phantom_umbrella"):
        textures = {"cloth": f"brollies:item/{name}_open_cloth", "pole": f"brollies:item/{name}_pole"}
        for pose in ("open", "closed"):
            write(f"models/item/{name}_{pose}", {"parent": f"brollies:item/template_umbrella_{pose}", "textures": textures})
        layers = {"layer0": "brollies:item/umbrella_canopy", "layer1": "brollies:item/umbrella_handle"} \
            if name == "umbrella" else {"layer0": f"brollies:item/{name}"}
        write(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": layers, "overrides": [
            {"predicate": {"brollies:pose": 0.5}, "model": f"brollies:item/{name}_open"},
            {"predicate": {"brollies:pose": 1.0}, "model": f"brollies:item/{name}_closed"}]})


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
    write("blockstates/patio_parasol", {"variants": {
        "half=lower,middle=false": {"model": "brollies:block/patio_parasol_lower"},
        "half=lower,middle=true": {"model": "brollies:block/patio_parasol_middle"},
        "half=upper,open=true": {"model": "brollies:block/patio_parasol_upper"},
        "half=upper,open=false": {"model": "brollies:block/patio_parasol_folded"}}})
    write("models/item/patio_parasol", {"parent": "minecraft:item/generated", "textures": {
        "layer0": "brollies:item/patio_parasol", "layer1": "brollies:item/patio_parasol_stripes"}})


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
    }
    for colour, cap in caps.items():
        name = f"{colour}_mushroom_parasol"
        parts = {"lower": [trunk(4.5, 0, 3), trunk(3.5, 3, 5), trunk(2.5, 5, 16)], "middle": [trunk(2.5, 0, 16)], "upper": cap,
                 "folded": [trunk(2.5, 0, 5), bud(7, 5, 14), bud(5, 14, 17)]}
        for part, elements in parts.items():
            write(f"models/block/{name}_{part}", {
                "parent": "minecraft:block/block", "ambientocclusion": False,
                "textures": {"particle": f"minecraft:block/{colour}_mushroom_block", "shroom": f"brollies:block/{name}"}, "elements": elements})
        write(f"blockstates/{name}", {"variants": {
            "half=lower,middle=false": {"model": f"brollies:block/{name}_lower"},
            "half=lower,middle=true": {"model": f"brollies:block/{name}_middle"},
            "half=upper,open=true": {"model": f"brollies:block/{name}_upper"},
            "half=upper,open=false": {"model": f"brollies:block/{name}_folded"}}})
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


if __name__ == "__main__":
    umbrella_templates()
    shroombrellas()
    parasol()
    mushroom_parasols()
    stand()
    sensor()
