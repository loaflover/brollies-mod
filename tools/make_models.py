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
    for side in "nsew":
        for d in (-1, 1):  # left and right of the middle, mirrored
            def sheet(r0, r1, t0, t1, u, v, texture):
                across, uv = ((t0, t1), u) if d > 0 else ((-t1, -t0), u[::-1])
                upper.append(slope(side, r0, step(r0), (r1 - r0) / cos, 22.5, across, uv, v, texture))
            sheet(0, 16, 0, 16, (0, 16), (0, 16), "#corner")
            sheet(16, 24, 0, 16, (0, 16), (0, 8), "#cloth")
            sheet(16, 24, 16, 24, (0, 8), (0, 8), "#corner")
    # Fringe hanging from the rim.
    for i in range(3):
        a = -16 + 16 * i
        for z in (-16, 32):
            upper.append(box((a, 13, z), (a + 16, 16, z), {"north": ("#fringe", (0, 0, 16, 3)), "south": ("#fringe", (0, 0, 16, 3))}))
            upper.append(box((z, 13, a), (z, 16, a + 16), {"west": ("#fringe", (0, 0, 16, 3)), "east": ("#fringe", (0, 0, 16, 3))}))
    write("models/block/patio_parasol_upper", {
        "parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout",
        "textures": {"particle": "brollies:block/patio_parasol_cloth", "pole": "brollies:block/patio_parasol_pole",
                     **{t: f"brollies:block/patio_parasol_{t}" for t in ("cloth", "corner", "fringe")}},
        "elements": upper})
    write("blockstates/patio_parasol", {"variants": {
        "half=lower,middle=false": {"model": "brollies:block/patio_parasol_lower"},
        "half=lower,middle=true": {"model": "brollies:block/patio_parasol_middle"},
        "half=upper": {"model": "brollies:block/patio_parasol_upper"}}})
    write("models/item/patio_parasol", {"parent": "minecraft:item/generated", "textures": {"layer0": "brollies:item/patio_parasol"}})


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


if __name__ == "__main__":
    umbrella_templates()
    parasol()
    stand()
