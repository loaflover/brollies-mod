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


# ---------------------------------------------------------------- closed in the hand
def held(turns, scale, middle, at):
    """A display entry: turns the model around one axis after the other (they stay where they are) and puts its point `middle` at `at`, from the middle of the hand or slot."""
    m = [[1, 0, 0], [0, 1, 0], [0, 0, 1]]
    for axis, degrees in turns:
        c, s = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
        r = {"x": [[1, 0, 0], [0, c, -s], [0, s, c]], "y": [[c, 0, s], [0, 1, 0], [-s, 0, c]], "z": [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axis]
        m = [[sum(r[i][k] * m[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    # The game turns around z first, then y, then x.
    y = math.asin(max(-1, min(1, m[0][2])))
    if abs(m[0][2]) < 0.99999:
        x, z = math.atan2(-m[1][2], m[2][2]), math.atan2(-m[0][1], m[0][0])
    else:
        x, z = math.atan2(m[2][1], m[1][1]), 0
    off = [sum(m[i][j] * (middle[j] - 8) for j in range(3)) * scale for i in range(3)]
    return {"rotation": [R(math.degrees(a)) for a in (x, y, z)], "translation": [R(at[i] - off[i]) for i in range(3)], "scale": [scale] * 3}


def in_slot(turns, scale, middle):
    return {"gui": held(turns, scale, middle, (0, 0, 0)), "fixed": held([*turns, ("y", 180)], scale, middle, (0, 0, 0))}


def closed_display(tip, grip, middle, hand, first, icon):
    """How a closed one is held and shown. tip: 1 when the model stands the right way up, -1 when its tip points down. In a slot all of them point the same way, open or closed."""
    up = [] if tip > 0 else [("x", 180)]
    return {
        # Third person: y is forward and z is up.
        "thirdperson_righthand": held([*up, ("x", hand[0])], hand[1], grip, (0, -1.5, 0.5)),
        "firstperson_righthand": held([*up, ("y", 90), ("x", first[0]), ("z", first[1])], first[2], grip, first[3]),
        **in_slot([*up, ("y", 90), ("z", -45)], icon, middle),
        "ground": held([], 0.5, middle, (0, 5, 0)),
    }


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


STAGES = ("", "exposed_", "weathered_", "oxidized_")  # how green copper is, in the order of Patina.Stage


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
    display = {"thirdperson_righthand": hand, "firstperson_righthand": first, "ground": {"translation": [0, 4, 0], "scale": [0.35, 0.35, 0.35]}}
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
    shut = closed_display(-1, (8, 20, 8), (8, 13.25, 7), (-40, 0.9), (-14, 12, 0.58, (1.5, 3.5, -4)), 0.6364)
    write("models/item/template_umbrella_closed", {"gui_light": "front", "textures": {"particle": "#cloth"}, "elements": closed, "display": shut})
    write("models/item/template_umbrella_closed_pattern", {
        "gui_light": "front", "textures": {"particle": "#cloth"}, "elements": closed + patterned(closed), "display": shut})

    # In a slot: the closed one, which has opened. Grip and pole stay where they are, and the cloth is the open one seen from the side.
    # The cloth is upright here, because the game has no light for slopes of 45 degrees that stays the same. Light and shadow are in its picture.
    size, peak, across, panels = 0.78, 17, 2.2, []
    bend, hem = (peak - size * n for n in (top - in_y, top - in_y + out_len * math.sin(math.radians(45))))
    for half, y0, y1, u, v in ((in_r, bend, peak, (u(-in_r), u(in_r)), (0, split)), (rim, hem, bend, (0, 16), (split, 16))):
        for x in (8 - across, 8 + across):
            uv = tuple(R(n) for n in (u[0], v[0], u[1], v[1]))
            panels.append(box((x, R(y0), R(8 - half * size)), (x, R(y1), R(8 + half * size)), {s: ("#cloth", uv) for s in ("west", "east")}, 0))
    icon = [shaft(7.5, 8.5, 0, 19.2, "#pole", 0), *panels, shaft(7.25, 8.75, -4, 0, "#pole", 8, v=(0, 4)),
            shaft(7.25, 8.75, -5.5, -4, "#pole", 8, z0=4.5, z1=8.75, v=(6, 8)), shaft(7.25, 8.75, -4, -2.5, "#pole", 8, z0=4.5, z1=6, v=(9, 10))]
    motif = [box((x, 5.1, -1.2), (x, 16.6, 17.2), {"west": ("#pattern", (0, 0, 16, 10)), "east": ("#pattern", (0, 0, 16, 10))}, 2) for x in (5.7, 10.3)]
    slot = in_slot([("y", 270), ("z", -45)], 0.6364, (8, 7.75, 7))
    for kind, elements in (("", icon), ("_pattern", icon + patterned(icon)), ("_motif", icon + motif)):
        write(f"models/item/template_umbrella_icon{kind}", {"gui_light": "front", "textures": {"particle": "#cloth"}, "elements": elements, "display": slot})

    # Closed there is room for a small one only, where the cloth is widest.
    small = [box((x, 13.6, 1.2), (x, 22.1, 14.8), {s: ("#pattern", (16, 10, 0, 0)) for s in ("west", "east")}, 2) for x in (5.9, 10.1)]
    write("models/item/template_umbrella_closed_motif", {"gui_light": "front", "textures": {"particle": "#cloth"}, "elements": closed + small, "display": shut})

    for name in ("umbrella", "paper_umbrella", "copper_umbrella", "phantom_umbrella"):
        picture = lambda stage: {"cloth": f"brollies:item/{stage}{name}_icon_cloth", "pole": f"brollies:item/{stage}{name}_pole"}
        textures = {"cloth": f"brollies:item/{name}_open_cloth", "pole": f"brollies:item/{name}_pole"}
        for pose in ("open", "closed"):
            write(f"models/item/{name}_{pose}", {"parent": f"brollies:item/template_umbrella_{pose}", "textures": textures})
        # The game takes the last one that fits, so the more exact ones come later.
        overrides = []
        stages = STAGES[1:] if name == "copper_umbrella" else ()
        for value, pose in ((0, ""), (0.5, "_open"), (0.75, "_closed"), (1.0, "_closed")):  # 0.75: closed in a slot
            if pose:
                overrides.append({"predicate": {"brollies:pose": value}, "model": f"brollies:item/{name}{pose}"})
            for i, stage in enumerate(stages):
                model = f"{stage}{name}{pose}"
                overrides.append({"predicate": {**({"brollies:pose": value} if pose else {}), "brollies:weathering": (i + 1) / 10}, "model": f"brollies:item/{model}"})
                write(f"models/item/{model}", {"parent": f"brollies:item/template_umbrella{pose}", "textures": {
                    "cloth": f"brollies:item/{stage}{name}_open_cloth", "pole": f"brollies:item/{stage}{name}_pole"}} if pose else {
                    "parent": "brollies:item/template_umbrella_icon", "textures": picture(stage)})
            for i, pattern in enumerate(PATTERNS if name == "umbrella" else ()):
                small = value == 0.75 and i >= 3
                model = f"{name}{pose}{'_icon' if small else ''}_{pattern}"
                overrides.append({"predicate": {**({"brollies:pose": value} if pose else {}), "brollies:pattern": (i + 1) / 10}, "model": f"brollies:item/{model}"})
                write(f"models/item/{model}", {"parent": f"brollies:item/template_umbrella{pose}_{'motif' if small else 'pattern'}", "textures": {
                    **textures, "pattern": f"brollies:item/pattern_{pattern}{'_icon' if small else ''}"}} if pose else {
                    "parent": "brollies:item/template_umbrella_icon_" + ("pattern" if i < 3 else "motif"),
                    "textures": {**picture(""), "pattern": f"brollies:item/pattern_{pattern}" + ("" if i < 3 else "_icon")}})
        write(f"models/item/{name}", {"parent": "brollies:item/template_umbrella_icon", "textures": picture(""), "overrides": overrides})


# ---------------------------------------------------------------- shroombrellas
def px(*n, size=64):
    return tuple(v * 16 / size for v in n)


# How the picture of a giant one is laid out: its size, the middle of the cap, the middle of the gills, and the row of y = 0 on the sides.
PARASOL = (128, 24, 88, 88)


def cap_box(x0, y0, z0, x1, y1, z1, skip=(), down="gills", sheet=PARASOL):
    """A piece of the cap. Coordinates are from the middle of the stem; every pixel lands where it belongs on the cap."""
    size, mid, gills, bottom = sheet
    at = lambda *n: px(*n, size=size)
    under = gills if down == "gills" else mid
    faces = {"up": at(x0 + mid, z0 + mid, x1 + mid, z1 + mid), "down": at(x0 + under, z1 + mid, x1 + under, z0 + mid),
             "north": at(mid - x1, bottom - y1, mid - x0, bottom - y0), "south": at(x0 + mid, bottom - y1, x1 + mid, bottom - y0),
             "west": at(z0 + mid, bottom - y1, z1 + mid, bottom - y0), "east": at(mid - z1, bottom - y1, mid - z0, bottom - y0)}
    return box((8 + x0, y0, 8 + z0), (8 + x1, y1, 8 + z1), {s: ("#shroom", uv) for s, uv in faces.items() if s not in skip})


def cap_layer(radius, corner, y0, y1, sheet=PARASOL):
    """A square slab with its corners cut off, so the cap looks round."""
    c = radius - corner
    return [cap_box(-c, y0, -radius, c, y1, radius, sheet=sheet), cap_box(c, y0, -c, radius, y1, c, ("west",), sheet=sheet),
            cap_box(-radius, y0, -c, -c, y1, c, ("east",), sheet=sheet)]


def cap_lip(radius, corner, y0, y1, sheet=PARASOL):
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


# The caps of the ones to hold are put together from cubes of one pixel, and their skin is the game's own giant mushroom, in the same place as on a block.
class Cap:
    def __init__(self):
        self.cells, self.look = set(), {}

    def slab(self, radius, corner, y0, y1, hole=0):
        """A square with its corners cut off, so that it looks round. hole: how far the inside is empty."""
        for x in range(-radius, radius):
            for z in range(-radius, radius):
                far = [max(-v, v + 1) for v in (x, z)]
                if min(far) > radius - corner and max(far) > radius - corner and (corner > 1 or min(far) == radius):
                    continue
                if hole and max(far) <= hole - 2 or hole and max(far) <= hole and min(far) <= radius - corner - 2:
                    continue
                self.cells.update((x, y, z) for y in range(y0, y1))
        return self

    def spot(self, side, across, up, wide, high):
        """Another skin on one side. Seen from above, up is the distance to the south."""
        for i in range(across, across + wide):
            for j in range(up, up + high):
                if wide * high >= 12 and i in (across, across + wide - 1) and j in (up, up + high - 1):
                    continue  # the big ones are round
                self.look[side, i, j] = (i - across, j - up)
        return self

    def faces(self, under=None, rim=None):
        """One flat piece for everything of the same skin that can be seen."""
        ways = {"up": (0, 1, 0), "down": (0, -1, 0), "north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0)}
        low = min(y for _, y, _ in self.cells)
        out = []
        for side, (dx, dy, dz) in ways.items():
            flat = {}
            for x, y, z in self.cells:
                if (x + dx, y + dy, z + dz) in self.cells:
                    continue
                depth, i, j = {"up": (y + 1, x, z), "down": (y, x, z), "north": (z, x, y), "south": (z + 1, x, y), "west": (x, z, y), "east": (x + 1, z, y)}[side]
                skin = "#cap"
                if side == "down" and under is not None and y >= under:
                    skin = "#gills"
                elif (side, i, j) in self.look:
                    skin = "#spots"
                elif rim is not None and side not in ("up", "down") and y < low + rim:
                    skin = "#rim"
                # A picture ends after 16 pixels, except the one of the gills.
                flat.setdefault((depth, skin, *((0, 0) if skin == "#gills" else ((i + 8) // 16, (j + 8) // 16 if side in ("up", "down") else j // 16))), set()).add((i, j))
            for (depth, skin, *_), left in sorted(flat.items()):
                while left:
                    i0, j0 = min(left, key=lambda c: (c[1], c[0]))
                    i1 = i0
                    while (i1 + 1, j0) in left:
                        i1 += 1
                    j1 = j0
                    while all((i, j1 + 1) in left for i in range(i0, i1 + 1)):
                        j1 += 1
                    left -= {(i, j) for i in range(i0, i1 + 1) for j in range(j0, j1 + 1)}
                    out.append(self.piece(side, depth, skin, i0, j0, i1 + 1, j1 + 1))
        return out

    def icon(self, rim=None):
        """What is seen of it in a slot, with light from the top left and a dark edge at the lower right. Each step has that of its own."""
        low = min(y for _, y, _ in self.cells)
        wide = {}
        for _, y, z in self.cells:
            wide[y] = max(wide.get(y, 0), z + 1)
        out = []
        for side, step in (("west", -1), ("east", 1)):
            for depth in sorted({x for x, _, _ in self.cells}):
                left = {(z, y) for x, y, z in self.cells if x == depth and (x + step, y, z) not in self.cells}
                skin = lambda z, y: ("#spots" if (side, z, y) in self.look else "#rim" if rim is not None and y < low + rim else "#cap",
                                     3 + (((z + 0.5) / wide[y] > -0.35) + ((z + 0.5) / wide[y] > 0.35) + (z == wide[y] - 1)), (z + 8) // 16, y // 16)
                while left:
                    z0, y0 = min(left, key=lambda c: (c[1], c[0]))
                    z1, y1 = z0 + 1, y0 + 1
                    while (z1, y0) in left and skin(z1, y0) == skin(z0, y0):
                        z1 += 1
                    while all((z, y1) in left and skin(z, y1) == skin(z0, y0) for z in range(z0, z1)):
                        y1 += 1
                    left -= {(z, y) for z in range(z0, z1) for y in range(y0, y1)}
                    part = self.piece(side, depth + (step > 0), skin(z0, y0)[0], z0, y0, z1, y1)
                    part["faces"][side]["tintindex"] = skin(z0, y0)[1]
                    out.append(part)
        return out

    def piece(self, side, depth, skin, i0, j0, i1, j1):
        if side in ("up", "down"):
            a, b = (8 + i0, depth, 8 + j0), (8 + i1, depth, 8 + j1)
            u, v = (i0 + 8, i1 + 8), (j0 + 8, j1 + 8) if side == "up" else (8 - j1, 8 - j0)
        else:
            a, b = ((8 + i0, j0, 8 + depth), (8 + i1, j1, 8 + depth)) if side in ("north", "south") else ((8 + depth, j0, 8 + i0), (8 + depth, j1, 8 + i1))
            u, v = (i0 + 8, i1 + 8) if side in ("south", "west") else (8 - i1, 8 - i0), (-j1, -j0)
        if skin == "#gills":
            uv = ((i0 + 16) / 2, (16 - j1) / 2, (i1 + 16) / 2, (16 - j0) / 2)
        elif skin == "#spots":
            # The lightest corner of the picture.
            at = self.look[side, i0, j0]
            uv = (self.light[0] + at[0], self.light[1] + at[1], self.light[0] + at[0] + i1 - i0, self.light[1] + at[1] + j1 - j0)
        else:
            left, top = u[0] // 16 * 16, v[0] // 16 * 16
            uv = (u[0] - left, v[0] - top, u[1] - left, v[1] - top)
        return box(a, b, {side: (skin, uv)})


def stem(wide, y0, y1):
    """The stem is a piece of the log or mushroom it would be as a block."""
    u, v = (16 - wide) // 2, 16 - y1 % 16 if y1 % 16 else 0
    side = (u, max(0, v - max(0, v + y1 - y0 - 16)), u + wide, min(16, v + y1 - y0))
    return box((8 - wide / 2, y0, 8 - wide / 2), (8 + wide / 2, y1, 8 + wide / 2),
               {**{s: ("#stem", side) for s in ("north", "south", "east", "west")}, "up": ("#stem", (u, u, u + wide, u + wide)), "down": ("#stem", (u, u, u + wide, u + wide))})


def lit(parts, width):
    """Pieces of a stem for the icon: every pixel of the width gets its own light."""
    out = []
    for part in parts:
        (x0, y0, z0), (x1, y1, z1) = part["from"], part["to"]
        n = round(z1 - z0)
        for i in range(n):
            faces = {}
            for side in ("west", "east"):
                u0, v0, u1, v1 = part["faces"][side]["uv"]
                step = (u1 - u0) / n
                k = i if side == "west" else n - 1 - i
                faces[side] = {"uv": [R(u0 + k * step), v0, R(u0 + (k + 1) * step), v1], "texture": part["faces"][side]["texture"], "tintindex": (3, 5) [i] if n == 2 else 3 + min(2, i * 3 // n)}
            out.append({"from": [x0, y0, R(z0 + i)], "to": [x1, y1, R(z0 + i + 1)], "faces": faces})
    return out


SHADES = (255, 224, 184, 148)  # from tint 3 on, the same in UmbrellaModels.java
SKINS = {
    "red": {"cap": "red_mushroom_block", "spots": "mushroom_stem", "stem": "mushroom_stem"},
    "brown": {"cap": "brown_mushroom_block", "spots": "brown_mushroom_block", "stem": "mushroom_stem", "rim": "mushroom_block_inside"},
    "crimson": {"cap": "nether_wart_block", "spots": "shroomlight", "stem": "stripped_crimson_stem"},
    "warped": {"cap": "warped_wart_block", "spots": "shroomlight", "stem": "stripped_warped_stem"},
}


def open_cap(colour):
    """Red is a tall dome and brown is wide and flat, like the giant mushrooms. Crimson droops, and warped is a pointed hat."""
    cap = Cap()
    cap.light = (6, 0) if colour == "red" else (9, 4)
    layers, lip, spots = {
        "red": (((13, 4, 15, 18), (11, 4, 18, 21), (8, 3, 21, 24), (4, 1, 24, 25)), (13, 4, 13, 15),
                {"up": ((-2, -2, 4, 4), (-7, -1, 2, 3), (5, 2, 2, 3), (-1, 5, 3, 2), (1, -7, 3, 2), (-9, 5, 3, 2), (7, -8, 2, 3), (-12, -3, 1, 3), (11, 3, 2, 3), (-5, 9, 3, 2), (4, 11, 3, 1), (-6, -10, 3, 2)),
                 "south": ((-8, 14, 3, 3), (1, 16, 3, 2), (-3, 19, 3, 2), (6, 13, 2, 2), (4, 21, 2, 2), (9, 16, 3, 2)),
                 "north": ((4, 14, 3, 3), (-5, 16, 3, 2), (1, 19, 3, 2), (-9, 14, 2, 2), (-6, 21, 2, 2)),
                 "east": ((-7, 15, 3, 3), (2, 14, 3, 2), (-2, 19, 3, 2), (6, 16, 2, 2), (3, 22, 2, 2)),
                 "west": ((3, 15, 3, 3), (-4, 13, 3, 2), (-1, 18, 3, 3), (-9, 16, 2, 2), (-6, 21, 2, 2))}),
        "brown": (((15, 4, 17, 19), (11, 4, 19, 21), (5, 2, 21, 22)), (15, 4, 15, 17), {}),
        "crimson": (((14, 4, 15, 18), (12, 4, 18, 20), (8, 3, 20, 22)), (14, 4, 11, 15),
                    {"up": ((-2, -2, 3, 3), (4, 3, 2, 2), (-7, 3, 2, 2), (3, -7, 2, 2), (-10, -6, 2, 2), (9, 0, 2, 2), (-2, 9, 2, 2)),
                     "south": ((-8, 13, 2, 2), (1, 15, 3, 3), (7, 12, 2, 2), (-4, 18, 2, 2)), "north": ((5, 13, 2, 2), (-4, 15, 3, 3), (-9, 12, 2, 2), (2, 18, 2, 2)),
                     "east": ((-7, 12, 2, 2), (3, 15, 3, 3), (8, 12, 2, 2), (-3, 18, 2, 2)), "west": ((4, 12, 2, 2), (-5, 15, 3, 3), (-10, 13, 2, 2), (1, 20, 2, 2))}),
        "warped": (((14, 4, 16, 18), (10, 4, 18, 20), (7, 2, 20, 22), (4, 1, 22, 24), (2, 1, 24, 26)), (14, 4, 14, 16),
                   {"up": ((5, 2, 2, 2), (-6, 4, 2, 2), (-3, -7, 2, 2), (8, -7, 2, 2), (-12, -2, 2, 2), (2, 11, 2, 2)),
                    "south": ((-8, 15, 2, 2), (2, 16, 2, 2), (-3, 20, 2, 2), (8, 15, 2, 2)), "north": ((6, 15, 2, 2), (-4, 16, 2, 2), (1, 20, 2, 2), (-10, 15, 2, 2)),
                    "east": ((-7, 16, 2, 2), (3, 15, 2, 2), (-2, 21, 2, 2), (9, 15, 2, 2)), "west": ((5, 16, 2, 2), (-5, 15, 2, 2), (0, 21, 2, 2), (-11, 15, 2, 2))}),
    }[colour]
    for layer in layers:
        cap.slab(*layer)
    cap.slab(*lip, hole=lip[0] - 2)
    for side, each in spots.items():
        for spot in each:
            cap.spot(side, *spot)
    rim = 1 if colour == "brown" else None
    return cap.faces(under=lip[3], rim=rim), cap.icon(rim)


def closed_cap(colour, pleated=False):
    """A young mushroom that has not opened yet: a slim bell over the upper half of the stem, and a line of the gills below it."""
    cap = Cap()
    cap.light = (6, 0) if colour == "red" else (9, 4)
    bell = {
        "red": ((3, 0, 9, 12), (3, 1, 12, 17), (2, 0, 17, 21), (2, 1, 21, 22), (1, 0, 22, 23)),
        "brown": ((3, 0, 9, 11), (3, 1, 11, 18), (2, 0, 18, 21), (2, 1, 21, 22)),
        "crimson": ((3, 0, 8, 15), (3, 1, 15, 18), (2, 0, 18, 21), (1, 0, 21, 22)),
        "warped": ((3, 0, 9, 11), (3, 1, 11, 15), (2, 0, 15, 18), (2, 1, 18, 20), (1, 0, 20, 25)),
    }[colour]
    for layer in bell:
        cap.slab(*layer)
    if pleated:
        fold = lambda a, b, r: max(-a, a + 1) == r and max(-b, b + 1) == r - 1
        cap.cells = {(x, y, z) for x, y, z in cap.cells if y >= 21 or not any(fold(a, b, 3 if y < 17 else 2) for a, b in ((x, z), (z, x)))}
        cap.cells -= {(x, 9, z) for x in range(-3, 3) for z in range(-3, 3) if max(-x, x + 1) != max(-z, z + 1)}
    spots = {
"red": (((-2, 10, 2, 2), (0, 13, 2, 3), (0, 18, 2, 2)), ((0, 10, 2, 2), (-3, 13, 2, 2), (0, 18, 2, 2))),
        "brown": ((), ()),
        "crimson": (((-3, 9, 2, 2), (0, 13, 2, 2), (-2, 18, 2, 2)), ((1, 10, 2, 2), (-2, 14, 2, 2), (0, 18, 2, 2))),
        "warped": (((0, 10, 2, 2), (-2, 15, 2, 2)), ((-3, 11, 2, 2), (0, 16, 2, 2))),
    }[colour]
    for side, each in zip(("east", "south", "west", "north"), spots * 2):
        for across, up, wide, high in each:
            cap.spot(side, across if side in ("south", "west") else -across - wide, up, wide, high)
    low = bell[0][2]
    gills = box((6, low - 1, 6), (10, low, 10), {**{s: ("#gills", (6, 1, 8, 1.5)) for s in ("north", "south", "east", "west")}, "down": ("#gills", (7, 7, 9, 9))})
    rim, below = 1 if colour == "brown" else None, [stem(3, 0, 4), stem(2, 4, low), gills]
    return below + cap.faces(rim=rim), lit(below, 3) + cap.icon(rim)


SLOT = 0.717  # how big they are in a slot, which makes them as long as the other umbrellas there


def shroombrellas():
    # Same grip and reach as the other umbrellas.
    hand = {"rotation": [18, 0, 8], "translation": [0, 6.5, 0.5], "scale": [1, 1, 1]}
    # Held further out than the cloth ones, because the thick stem would fill the view.
    first = {"red": {"rotation": [4, 0, 6], "translation": [6.5, 12, -8], "scale": [0.55, 0.55, 0.55]},
             "brown": {"rotation": [4, 0, 4], "translation": [7, 13, -9], "scale": [0.65, 0.65, 0.65]}}
    first["crimson"] = first["warped"] = first["red"]
    top = {"red": 15, "brown": 17, "crimson": 15, "warped": 16}
    # In a slot the open one is the closed one with a cap that has opened: how big that is, and how high its top is.
    opened = {"red": (0.74, 20.5), "brown": (0.66, 19), "crimson": (0.66, 20), "warped": (0.7, 21.5)}
    for colour, skin in SKINS.items():
        name = f"{colour}_shroombrella"
        textures = {"particle": "#cap", **{k: f"minecraft:block/{v}" for k, v in skin.items()},
                    "gills": "brollies:block/" + ("shroombrella_gills" if colour in ("red", "brown") else "glowing_shroombrella_gills")}
        (cap, seen), t = open_cap(colour), top[colour]
        closed, folded = closed_cap(colour)
        shut = closed_display(1, (8, 4, 8), (8, 11.75, 8), (35, 0.9), (-14, 12, 0.58, (1.5, 3.5, -4)), SLOT)
        size, high = opened[colour]
        peak = max(e["to"][1] for e in cap)
        shrink = lambda p: [R(8 + (p[0] - 8) * size), R(high + (p[1] - peak) * size), R(8 + (p[2] - 8) * size)]
        icon = lit([stem(3, 0, 4), stem(2, 4, 14)], 3) + [{**e, "from": shrink(e["from"]), "to": shrink(e["to"])} for e in seen]
        slot = {k: shut[k] for k in ("gui", "fixed")}
        models = {
            "open": {"gui_light": "side", "textures": textures, "elements": cap + [stem(3, -3, t), stem(5, t - 6, t - 5), stem(4, -6, -3)],
                     "display": {"thirdperson_righthand": hand, "firstperson_righthand": first[colour], "ground": {"translation": [0, 4, 0], "scale": [0.35, 0.35, 0.35]}}},
            "closed": {"gui_light": "front", "textures": textures, "elements": closed, "display": shut},
            "icon": {"gui_light": "front", "textures": textures, "elements": icon, "display": slot},
            "closed_icon": {"gui_light": "front", "textures": textures, "elements": folded, "display": slot},
        }
        for pose, model in models.items():
            write(f"models/item/{name}_{pose}", model)
            if colour in ("crimson", "warped"):
                # Newer versions can say so here. In the old ones ItemRendererMixin sees to it.
                write(f"models/item/{name}_{pose}", {**model, "elements": [{**e, "light_emission": 12} for e in model["elements"]]}, NEW)
        write(f"models/item/{name}", {"parent": f"brollies:item/{name}_icon", "overrides": [
            {"predicate": {"brollies:pose": 0.5}, "model": f"brollies:item/{name}_open"},
            {"predicate": {"brollies:pose": 0.75}, "model": f"brollies:item/{name}_closed_icon"},
            {"predicate": {"brollies:pose": 1.0}, "model": f"brollies:item/{name}_closed"}]})


# ---------------------------------------------------------------- rain outfit
def outfit():
    """Flat pictures, and the hat as it sits on a head. One pixel of a head is 1.6 here, and the middle of the head is 8, 8, 8. Its face looks north."""
    for name in ("rain_hat", "raincoat", "rubber_boots"):
        write(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"brollies:item/{name}", "layer1": f"brollies:item/{name}_overlay"},
                                      **({"overrides": [{"predicate": {"brollies:pose": 0.5}, "model": "brollies:item/rain_hat_worn"}]} if name == "rain_hat" else {})})
    write("models/item/pet_raincoat", {"parent": "minecraft:item/generated", "textures": {"layer0": "brollies:item/pet_raincoat", "layer1": "brollies:item/pet_raincoat_overlay"}})
    p = 1.6

    def part(a, b, texture=0, tint=0, turn=None):
        size = [min(15.9, (b[i] - a[i])) for i in range(3)]
        u = lambda w, h: ("#hat", px(0, texture, min(w * p, 24), texture + min(h * p, 8 if texture else 24)))
        out = box([8 + p * a[0], 8 + p * a[1], 8 + p * a[2]], [8 + p * b[0], 8 + p * b[1], 8 + p * b[2]],
                  {**{s: u(size[0], size[1]) for s in ("north", "south")}, **{s: u(size[2], size[1]) for s in ("east", "west")}, "up": u(size[0], size[2]), "down": u(size[0], size[2])}, tint)
        if turn:
            y, z, angle = turn
            out["rotation"] = {"origin": [8, R(8 + p * y), R(8 + p * z)], "axis": "x", "angle": angle}
        return out

    px = lambda x0, y0, x1, y1: tuple(n / 2 for n in (x0, y0, x1, y1))
    parts = [
        part((-4.9, 2.2, -4.9), (4.9, 4.9, 4.9)),                                     # the crown, in three steps
        part((-4.2, 4.9, -4.2), (4.2, 6.1, 4.2)),
        part((-2.8, 6.1, -2.8), (2.8, 6.8, 2.8)),
        part((-5.1, 2.1, -5.1), (5.1, 3.1, 5.1), 24, None),                           # the band
        part((-6.6, 1.3, -6.9), (6.6, 2.2, 5.0)),                                     # the brim, short at the front
        part((-6.6, 1.3, 4.6), (6.6, 2.2, 9.4), turn=(2.2, 4.6, 22.5)),               # and long over the neck
    ]
    write("models/item/rain_hat_worn", {"gui_light": "side", "textures": {"particle": "brollies:item/rain_hat", "hat": "brollies:item/rain_hat_worn"}, "elements": parts})


# ---------------------------------------------------------------- blocks
def copper_item(name):
    """A flat picture for each step of green."""
    for stage in STAGES:
        write(f"models/item/{stage}{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"brollies:item/{stage}{name}"}, **({} if stage else {"overrides": [
            {"predicate": {"brollies:weathering": (i + 1) / 10}, "model": f"brollies:item/{s}{name}"} for i, s in enumerate(STAGES[1:])]})})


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
    parasol_state("patio_parasol")
    lightning_parasol(lower, upper, folded, top)
    write("models/item/patio_parasol", {"parent": "minecraft:item/generated", "textures": {
        "layer0": "brollies:item/patio_parasol", "layer1": "brollies:item/patio_parasol_stripes"}})


def lightning_parasol(lower, upper, folded, top):
    """The same shape in copper: one layer of cloth instead of two, and a lightning rod on top, as high as a model may be."""
    plain = lambda parts: [p for p in parts if not any(f["texture"].endswith("_stripes") for f in p["faces"].values())]
    out = []
    for stage in STAGES:
        named = lambda part: f"brollies:block/{stage}lightning_parasol_{part}"
        textures = {"particle": named("cloth"), "pole": named("pole"), "base": named("cloth"), **{t: named(t) for t in ("cloth", "corner", "fringe")}}
        shapes = {"lower": lower, "middle": [shaft(7, 9, 0, 16, "#pole", 0, caps=False)], "upper": plain(upper), "folded": plain(folded)}
        when = {"weathering": stage[:-1] or "unaffected"}
        for (state, part) in PARASOL_PARTS:
            write(f"models/block/{stage}lightning_parasol_{part}", {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout",
                                                                  "textures": textures, "elements": shapes[part]})
            out.append({"when": {**when, **state}, "apply": {"model": named(part)}})
        for powered, t in (("false", "pole"), ("true", "rod_on")):
            name = f"{stage}lightning_parasol_rod" if powered == "false" else "lightning_parasol_rod_on"
            texture = named("pole") if powered == "false" else "brollies:block/lightning_parasol_rod_on"
            low = R(top + 1.6)
            write(f"models/block/{name}", {"parent": "minecraft:block/block", "ambientocclusion": False, "textures": {"particle": texture, "pole": texture}, "elements": [
                shaft(6.7, 9.3, low, low + 0.9, "#pole", 0, v=(8, 9)), shaft(7.4, 8.6, low, 29.8, "#pole", 0, v=(0, 3)), shaft(6.9, 9.1, 29.8, 32, "#pole", 0, v=(9, 11.2))]})
            out.append({"when": {**when, "half": "upper", "powered": powered}, "apply": {"model": f"brollies:block/{name}"}})
    write("blockstates/lightning_parasol", {"multipart": out})
    copper_item("lightning_parasol")


def weather_vane():
    """What stands still: a foot, a pole and the four letters. The rooster is drawn by VaneRenderer."""
    t = "#copper"
    faces = lambda u, v, w, h, d: {**{s: (t, (u, v, u + w, v + h)) for s in ("north", "south")}, **{s: (t, (u, v, u + d, v + h)) for s in ("east", "west")},
                                   **{s: (t, (u, v, u + w, v + d)) for s in ("up", "down")}}
    parts = [box((5, 0, 5), (11, 1, 11), {**faces(0, 0, 6, 1, 6), **{s: (t, (0, 0, 6, 6)) for s in ("up", "down")}}),
             box((6, 1, 6), (10, 2, 10), {**faces(1, 1, 4, 1, 4), **{s: (t, (1, 1, 5, 5)) for s in ("up",)}}),
             box((7.4, 2, 7.4), (8.6, 12, 8.6), {s: (t, (7, 0, 8.2, 6)) for s in ("north", "south", "east", "west", "up")}),
             box((7, 9.6, 7), (9, 10.6, 9), faces(8, 0, 2, 1, 2)),
             box((3, 7.7, 7.7), (13, 8.3, 8.3), {s: (t, (0, 2, 10, 2.6)) for s in ("north", "south", "up", "down")}),
             box((7.7, 7.7, 3), (8.3, 8.3, 13), {s: (t, (0, 3, 10, 3.6)) for s in ("east", "west", "up", "down")})]
    # Upright plates that show their letter to both sides.
    for i, side in enumerate("nesw"):
        uv = (5 * (i % 2), 6 + 5 * (i // 2), 5 * (i % 2) + 5, 11 + 5 * (i // 2))
        far = {"n": 2.5, "s": 13.5, "w": 2.5, "e": 13.5}[side]
        if side in "ns":
            parts.append(box((6, 6, far), (10, 10, far), {"north": (t, uv), "south": (t, uv)}))
        else:
            parts.append(box((far, 6, 6), (far, 10, 10), {"west": (t, uv), "east": (t, uv)}))
    variants = {}
    for stage in STAGES:
        write(f"models/block/{stage}weather_vane", {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout",
                                                  "textures": {"particle": f"brollies:block/{stage}weather_vane", "copper": f"brollies:block/{stage}weather_vane"}, "elements": parts})
        variants[f"weathering={stage[:-1] or 'unaffected'}"] = {"model": f"brollies:block/{stage}weather_vane"}
    write("blockstates/weather_vane", {"variants": variants})
    copper_item("weather_vane")


PARASOL_PARTS = (({"half": "lower", "middle": "false"}, "lower"), ({"half": "lower", "middle": "true"}, "middle"),
                 ({"half": "upper", "open": "true"}, "upper"), ({"half": "upper", "open": "false"}, "folded"))


def parasol_state(name):
    """The four parts. The lanterns are drawn by StandRenderer."""
    out = [{"when": when, "apply": {"model": f"brollies:block/{name}_{part}"}} for when, part in PARASOL_PARTS]
    write(f"blockstates/{name}", {"multipart": out})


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
        parasol_state(name)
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


def mirrored(parts):
    """The same elements with east and west changed over."""
    out = []
    for part in parts:
        faces = {}
        for side, face in part["faces"].items():
            u1, v1, u2, v2 = face["uv"]
            turned = face.get("rotation", 0) % 180
            faces[{"east": "west", "west": "east"}.get(side, side)] = {**face, "uv": [u1, v2, u2, v1] if turned else [u2, v1, u1, v2]}
        new = {**part, "from": [R(16 - part["to"][0]), *part["from"][1:]], "to": [R(16 - part["from"][0]), *part["to"][1:]], "faces": faces}
        if "rotation" in part:
            turn = part["rotation"]
            new["rotation"] = {**turn, "origin": [R(16 - turn["origin"][0]), *turn["origin"][1:]], "angle": turn["angle"] if turn["axis"] == "x" else -turn["angle"]}
        out.append(new)
    return out


def awning():
    """Drawn as if the wall is to the north. Two sheets and a fringe; the stripes lie on top like on the parasol.
    Left and right are as seen from the wall, so left is east here."""
    cos, sin = math.cos(math.radians(22.5)), math.sin(math.radians(22.5))
    bar = "#pole"

    def rail(y0, y1, z0, z1, x0=0, x1=16):
        face = (bar, (0, 0, x1 - x0, 1))
        return box((x0, y0, z0), (x1, y1, z1), {**{s: face for s in ("north", "south", "up", "down")}, "east": (bar, (0, 0, 1, 1)), "west": (bar, (0, 0, 1, 1))})

    top, layers = 15, [("", None), ("_stripes", 0)]
    mid, edge = top - 16 * sin, top - 32 * sin
    ledge = (edge - 1.1, edge - 0.1)
    c = 16 * cos
    end_of_valley = 2 * c - 16  # how far the cloth of the other wall reaches into this block, along the edge

    def straight(left, right):
        """left, right: whether a valley cuts off that end."""
        out = [rail(14.5, 15.5, 0, 1)]
        if not (left and right):
            # Where two of these meet, the right one of them has the corner.
            out.append(rail(*ledge, 2 * c - 1.1, 2 * c - 0.1, end_of_valley - 1.1 if right else 0, 16 - end_of_valley + 0.1 if left else 16))
        for layer, tint in layers:
            cloth, valley = f"#cloth{layer}", f"#valley{layer}"
            out.append(slope("s", -8, top, 16, 22.5, (-8, 8), (0, 16), (0, 16), cloth, tint))
            far = lambda x0, x1, uv, v, texture: slope("s", -8 + c, mid, 16, 22.5, (x0, x1), uv, v, texture, tint)
            # The picture of a valley is two blocks wide and starts at the other wall, one block to the right or left of here.
            cut_right = lambda x0, x1: far(x0, x1, ((x0 + 24) / 2, (x1 + 24) / 2), (8, 16), valley)
            cut_left = lambda x0, x1: far(x0, x1, ((24 - x0) / 2, (24 - x1) / 2), (8, 16), valley)
            if left and right:
                out += [cut_right(-8, 0), cut_left(0, 8)]
                continue
            out.append(cut_right(-8, 8) if right else cut_left(-8, 8) if left else far(-8, 8, (0, 16), (0, 16), cloth))
            x0, x1 = end_of_valley if right else 0, 16 - end_of_valley if left else 16
            fringe = (f"#fringe{layer}", (x0, 0, x1, 3))
            out.append(box((x0, edge - 3, 2 * c), (x1, edge, 2 * c), {"north": fringe, "south": fringe}, tint))
        return out

    closed = [rail(14.8, 15.8, 0, 1)]
    # Two walls that meet, with the second one to the right, which is west. Both slopes end at the line between them.
    inside = [rail(14.5, 15.5, 0, 1), box((0, 14.5, 1), (1, 15.5, 16), {s: (bar, (0, 0, 15, 1)) for s in ("east", "west", "up", "down")})]
    inside_closed = [rail(14.8, 15.8, 0, 1), box((0, 14.8, 1), (1, 15.8, 16), {s: (bar, (0, 0, 15, 1)) for s in ("east", "west", "up", "down")})]
    for layer, tint in layers:
        cloth, fringe, valley = f"#cloth{layer}", (f"#fringe{layer}", (0, 0, 16, 3)), f"#valley{layer}"
        end = (cloth, (0, 0, 4, 4))
        roll = lambda y0, y1, z1: box((0, y0, 0.2), (16, y1, z1), {
            **{s: (cloth, (0, 16 - y1, 16, 16 - y0)) for s in ("north", "south")}, "up": (cloth, (0, 0, 16, z1)), "down": (cloth, (0, 0, 16, z1)), "east": end, "west": end}, tint)
        closed += [roll(11, 15, 4.2), box((0, 8, 3), (16, 11, 3), {"north": fringe, "south": fringe}, tint)]
        for side in "se":
            inside += [slope(side, -8, top, 16, 22.5, (-8, 8), (0, 8), (0, 8), valley, tint),
                       slope(side, -8 + c, mid, 2, 22.5, (6, 8), (0, 1), (0, 1), valley, tint)]
        side, flat = (cloth, (4.2, 1, 16, 5)), (cloth, (0, 4.2, 4, 16))
        part = (f"#fringe{layer}", (3, 0, 16, 3))
        inside_closed += [roll(11, 15, 4.2), box((0.2, 11, 4.2), (4.2, 15, 16), {"east": side, "west": side, "up": flat, "down": flat, "south": end}, tint),
                          box((3, 8, 3), (16, 11, 3), {"north": part, "south": part}, tint), box((3, 8, 3), (3, 11, 16), {"west": part, "east": part}, tint)]
    # The corner, as if the building's corner is to the north-east: it slopes down to the south and to the west.
    # The cloth of a side is as wide as it is deep here, or the two sides would not meet on the diagonal.
    tucked = [box((15, 14.8, 0), (16, 15.8, 1), {s: (bar, (0, 0, 1, 1)) for s in ("south", "west", "up", "down")})]

    def around(left, right):
        out, face = [], (bar, (0, 0, 16, 1))
        for x0, x1 in ((16 - 2 * c + 0.1, 16 - c), (16 - c, 16)):
            z0, z1 = 16 - x1, 16 - x0
            if left and x1 == 16:
                x1 -= end_of_valley - 0.1
            if right and z0 == 0:
                z0 = end_of_valley - 1.1
            out.append(box((x0, ledge[0], 2 * c - 1.1), (x1, ledge[1], 2 * c - 0.1), {s: face for s in ("north", "south", "up", "down", "west")}))
            out.append(box((16 - 2 * c + 0.1, ledge[0], z0), (16 - 2 * c + 1.1, ledge[1], min(z1, 2 * c - 1.1)), {s: face for s in ("west", "east", "up", "down")}))
        for layer, tint in layers:
            cloth, cut, valley = f"#cloth{layer}", f"#corner{layer}", f"#valley{layer}"
            near, far = (8 - c, 8), (8 - 2 * c, 8 - c)  # across the south side, from the middle of the block
            away = lambda pair: (-pair[1], -pair[0])  # the same strip across the west side
            for side, a, b, uv, ends in (("s", near, far, (16, 0), left), ("w", away(near), away(far), (0, 16), right)):
                long = tuple(8 + u * c / 32 for u in uv)
                out += [slope(side, -8, top, 16, 22.5, a, uv, (0, 16), cut, tint),
                        slope(side, -8 + c, mid, 16, 22.5, a, *((long, (8, 16), valley) if ends else (uv, (0, 16), cloth)), tint),
                        slope(side, -8 + c, mid, 16, 22.5, b, uv, (0, 16), cut, tint)]
            for i in (0, 1):
                x1, z0 = 16 - (end_of_valley if left and not i else i * c), end_of_valley if right and not i else i * c
                fringe = lambda w: (f"#fringe{layer}", (0, 0, 16 if w > 14 else w, 3))
                out += [box((16 - (i + 1) * c, edge - 3, 2 * c), (x1, edge, 2 * c), {s: fringe(x1 - 16 + (i + 1) * c) for s in ("north", "south")}, tint),
                        box((16 - 2 * c, edge - 3, z0), (16 - 2 * c, edge, (i + 1) * c), {s: fringe((i + 1) * c - z0) for s in ("west", "east")}, tint)]
        return out

    for layer, tint in layers:
        cloth = f"#cloth{layer}"
        side = (cloth, (0, 0, 4.2, 4))
        tucked += [box((11.8, 11, 0), (15.8, 15, 4.2), {**{s: side for s in ("south", "west")}, "up": (cloth, (0, 0, 4, 4)), "down": (cloth, (0, 0, 4, 4))}, tint),
                   box((13, 8, 3), (16, 11, 3), {s: (f"#fringe{layer}", (0, 0, 3, 3)) for s in ("north", "south")}, tint),
                   box((13, 8, 0), (13, 11, 3), {s: (f"#fringe{layer}", (0, 0, 3, 3)) for s in ("west", "east")}, tint)]
    textures = {"particle": "brollies:block/patio_parasol_cloth", "pole": "brollies:block/patio_parasol_pole",
                **{t + l: f"brollies:block/patio_parasol_{t}{l}" for t in ("cloth", "corner", "fringe", "valley") for l, _ in layers}}
    bends = {"none": (False, False), "left": (True, False), "right": (False, True), "both": (True, True)}
    shapes = {"closed": closed, "corner_closed": tucked, "inside_right_open": inside, "inside_right_closed": inside_closed,
              "inside_left_open": mirrored(inside), "inside_left_closed": mirrored(inside_closed)}
    for bend, ends in bends.items():
        ending = "" if bend == "none" else f"_{bend}"
        shapes[f"open{ending}"], shapes[f"corner_open{ending}"] = straight(*ends), around(*ends)
    for name, parts in shapes.items():
        used = {f["texture"][1:] for p in parts for f in p["faces"].values()}
        write(f"models/block/awning_{name}", {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout",
                                              "textures": {k: v for k, v in textures.items() if k in used or k == "particle"}, "elements": parts})

    def model(corner, bend, opened):
        if not corner and bend.startswith("corner_"):
            return f"inside_{bend[7:]}_{opened}"
        return ("corner_" if corner else "") + opened + (f"_{bend}" if opened == "open" and bend in ("left", "right", "both") else "")
    write("blockstates/awning", {"variants": {
        f"bend={b},corner={k},facing={f},open={o}": {"model": "brollies:block/awning_" + model(k == "true", b, "open" if o == "true" else "closed"), **({"y": y} if y else {})}
        for b in (*bends, "corner_left", "corner_right") for f, y in (("south", 0), ("west", 90), ("north", 180), ("east", 270)) for o in ("true", "false") for k in ("false", "true")}})
    write("models/item/awning", {"parent": "minecraft:item/generated", "textures": {
        "layer0": "brollies:item/awning", "layer1": "brollies:item/awning_stripes"}})


def beach():
    """The towel lies with its head to the north. Somebody in the chair looks north."""
    layers = (("", None), ("_stripes", 0))
    turns = (("north", 0), ("east", 90), ("south", 180), ("west", 270))
    for half, z0, z1, fringe, row in (("head", 1, 16, 0, 0), ("foot", 0, 15, 15, 16)):
        parts = []
        for layer, tint in layers:
            cloth = f"#cloth{layer}"
            uv = lambda x0, y0, x1, y1: (cloth, (x0 / 2, (row + y0) / 2, x1 / 2, (row + y1) / 2))
            end = {"head": "north", "foot": "south"}[half]
            parts.append(box((1, 0, z0), (15, 0.8, z1), {"up": uv(1, z0, 15, z1), "down": uv(1, z0, 15, z1), end: uv(1, 1 if half == "head" else 14, 15, 2 if half == "head" else 15),
                                                       "west": (cloth, (0.5, row / 2, 1, row / 2 + 0.4)), "east": (cloth, (7, row / 2 + 2, 7.5, row / 2 + 2.4))}, tint))
            if not layer:
                parts.append(box((1, 0.3, fringe), (15, 0.3, fringe + 1), {"up": uv(1, fringe, 15, fringe + 1), "down": uv(1, fringe, 15, fringe + 1)}))
        for part in parts:  # the long sides show the colour next to them
            for side in ("west", "east"):
                if side in part["faces"]:
                    part["faces"][side]["uv"] = [0.5, 8 + 2, 8 - 0.5, 8 + 2.4]
        write(f"models/block/beach_towel_{half}", {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout", "textures": {
            "particle": "brollies:block/beach_towel", **{f"cloth{l}": f"brollies:block/beach_towel{l}" for l, _ in layers}}, "elements": parts})
    write("blockstates/beach_towel", {"variants": {f"facing={f},head={h}": {"model": f"brollies:block/beach_towel_{m}", **({"y": y} if y else {})}
                                                   for f, y in turns for h, m in (("true", "head"), ("false", "foot"))}})

    def beam(a, b, row=0, turn=None):
        """Wood with the grain along the longest side. turn: (y, z, angle) around the x axis."""
        size = [b[i] - a[i] for i in range(3)]
        long = size.index(max(size))
        n = min(size[long], 16)
        faces = {}
        for side, (u, v) in {"north": (0, 1), "south": (0, 1), "west": (2, 1), "east": (2, 1), "up": (0, 2), "down": (0, 2)}.items():
            face = {"texture": "#wood"}
            if u == long:
                face["uv"] = [0, row, R(n), R(row + size[v])]
            elif v == long:
                face.update(uv=[0, row, R(n), R(row + size[u])], rotation=90)
            else:
                face["uv"] = [0, row, R(size[u]), R(row + size[v])]
            faces[side] = face
        out = {"from": [R(n) for n in a], "to": [R(n) for n in b], "faces": faces}
        if turn:
            out["rotation"] = {"origin": [8, R(turn[0]), R(turn[1])], "axis": "x", "angle": turn[2]}
        return out

    back = (5.6, 12.4, 22.5)  # where seat and back meet
    parts = []
    for x in (1, 13.8):
        inner = x + 1.3 if x < 8 else x - 1.1
        parts += [beam((x, -0.4, 12.4), (x + 1.2, 20.6, 13.6), 0, back),             # from the floor up along the back
                  beam((x + 0.05, 0, 0.6), (x + 1.15, 1.2, 16.6), 4, (0, 15.6, 22.5)),  # and the two that cross under the seat
                  beam((inner, 0, 0), (inner + 1.1, 1.2, 14.4), 8, (0, 0.8, -22.5))]
    parts += [beam((1.4, 5.2, 0.4), (14.6, 6.4, 1.6), 2), beam((1.6, 19.2, 12.3), (14.4, 20.4, 13.5), 6, back), beam((2.2, 0.6, 14), (13.8, 1.6, 15), 10)]
    for layer, tint in layers:
        cloth = f"#cloth{layer}"
        uv = lambda y0, y1: (cloth, (0, y0 / 2, 6, y1 / 2))
        parts += [box((2.3, 5.6, 1), (13.7, 5.6, 12.4), {"up": uv(16, 27), "down": uv(16, 27)}, tint),
                  box((2.3, 4.8, 0.3), (13.7, 6.5, 1.7), {"up": uv(27, 28), "down": uv(29, 30), "north": uv(28, 30), "south": uv(28, 30)}, tint),
                  {**box((2.3, 5.6, 12.4), (13.7, 20, 12.4), {"north": uv(2, 16), "south": uv(2, 16)}, tint), "rotation": {"origin": [8, 5.6, 12.4], "axis": "x", "angle": 22.5}},
                  {**box((2.3, 19, 12.2), (13.7, 20.5, 13.6), {"up": uv(0, 1), "down": uv(0, 1), "north": uv(0, 2), "south": uv(0, 2)}, tint), "rotation": {"origin": [8, 5.6, 12.4], "axis": "x", "angle": 22.5}}]
    write("models/block/deck_chair", {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout", "textures": {
        "particle": "brollies:block/deck_chair_wood", "wood": "brollies:block/deck_chair_wood", **{f"cloth{l}": f"brollies:block/deck_chair{l}" for l, _ in layers}}, "elements": parts})
    write("blockstates/deck_chair", {"variants": {f"facing={f}": {"model": "brollies:block/deck_chair", **({"y": y} if y else {})} for f, y in turns}})
    for name in ("beach_towel", "deck_chair"):
        write(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"brollies:item/{name}", "layer1": f"brollies:item/{name}_stripes"}})


def sky_lantern():
    write("models/item/sky_lantern", {"parent": "minecraft:item/generated", "textures": {"layer0": "brollies:item/sky_lantern", "layer1": "brollies:item/sky_lantern_paper"}})


def chimes():
    """The chimes themselves are drawn by ChimesRenderer. This is only for the bits that fly off when they break."""
    for stage in STAGES:
        write(f"models/block/{stage}wind_chimes", {"textures": {"particle": f"brollies:block/{stage}wind_chimes"}})
    write("blockstates/wind_chimes", {"variants": {f"weathering={s[:-1] or 'unaffected'}": {"model": f"brollies:block/{s}wind_chimes"} for s in STAGES}})
    copper_item("wind_chimes")


def rain_drum():
    """A round, flat drum: two crossed boxes, a raised top and a small foot."""
    top, side = "#top", "#side"

    def part(a, b, v, skip=()):
        wall = lambda lo, hi: (side, (lo, v, hi, v + b[1] - a[1]))
        faces = {"north": wall(a[0], b[0]), "south": wall(a[0], b[0]), "west": wall(a[2], b[2]), "east": wall(a[2], b[2]),
                 "up": (top, (a[0], a[2], b[0], b[2])), "down": (side, (a[0], 7, b[0], 8))}
        return box(a, b, {s: f for s, f in faces.items() if s not in skip})

    # The sides stick out as steps, so the drum looks round.
    parts = [part((1, 1, 4), (15, 6, 12), 2), part((2, 1, 2), (14, 6, 14), 2), part((4, 1, 1), (12, 6, 15), 2),
             part((3, 6, 4), (13, 8, 12), 0, ("down",)), part((4, 6, 3), (12, 8, 13), 0, ("down",)), part((4, 0, 4), (12, 1, 12), 6, ("up",))]
    # Boxes with tops at the same height would flicker where they cross. A hair apart is enough.
    for i, lift in ((1, 0.01), (2, 0.02), (4, 0.01)):
        parts[i]["to"][1] = R(parts[i]["to"][1] + lift)
    write("models/block/rain_drum", {"parent": "minecraft:block/block", "ambientocclusion": False, "textures": {
        "particle": "brollies:block/rain_drum_side", "top": "brollies:block/rain_drum_top", "side": "brollies:block/rain_drum_side"}, "elements": parts})
    write("blockstates/rain_drum", {"variants": {"": {"model": "brollies:block/rain_drum"}}})
    write("models/item/rain_drum", {"parent": "brollies:block/rain_drum"})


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
    # How they twinkle and run is in the pictures of the bulbs, which move. The wave of running lights is one block long, so it goes on from block to block.
    texture, long = "brollies:block/string_lights", 8 / math.cos(math.radians(22.5))
    parts = [rope(0, long, 12, 0.3, 12, (0, -22.5)), rope(16 - long, 16, 12, 0.3, 12, (16, 22.5))]
    for i, x in enumerate((16 / 6, 8, 16 - 16 / 6)):
        y = 12 - min(x, 16 - x) * math.tan(math.radians(22.5))
        socket = {s: ("#t", (8, 0, 10, 2)) for s in ("north", "south", "east", "west", "up", "down")}
        glass = {**{s: (f"#b{i}", (0, 0, 3, 4)) for s in ("north", "south", "east", "west")}, "down": (f"#b{i}", (0, 4, 3, 7)), "up": (f"#b{i}", (0, 4, 3, 7))}
        bulb = box((x - 1.2, y - 4.4, 6.8), (x + 1.2, y - 1.2, 9.2), glass, i)
        bulb["shade"] = False
        parts += [box((x - 0.8, y - 1.2, 7.2), (x + 0.8, y + 0.2, 8.8), socket), bulb]
    model("string_lights_start", texture, [rope(-7, 0, 12, 0.3, 12)])
    model("string_lights_end", texture, [rope(16, 23, 12, 0.3, 12)])
    # From 26.3 on, a bulb that takes no shade says so in another way.
    newer = [{**{k: v for k, v in part.items() if k != "shade"}, **({"shade_direction_override": "up"} if "shade" in part else {})} for part in parts]
    looks = {"string_lights": [texture] * 3, "string_lights_running": [f"{texture}_running_{i}" for i in range(3)],
             **{f"string_lights_twinkling_{n}": [f"{texture}_twinkling_{i}" for i in bulbs] for n, bulbs in enumerate(((0, 1, 2), (3, 4, 5), (2, 5, 1), (4, 0, 3)))}}
    for name, bulbs in looks.items():
        model(name, texture, parts)
        data = json.loads((OUT / f"models/block/{name}.json").read_text())
        data["textures"].update({f"b{i}": b for i, b in enumerate(bulbs)})
        write(f"models/block/{name}", data)
        write(f"models/block/{name}", data, ROOT / "common-26.2/src/main/resources/assets/brollies")
        write(f"models/block/{name}", {**data, "elements": newer}, NEW)
    parts = []
    for axis, turn in (("x", {}), ("z", {"y": 90})):
        use = lambda name: {"model": f"brollies:block/{name}", **turn}
        # The game picks one of the four for each place, and always the same one.
        for when, apply in (({"lit": "false"}, use("string_lights")), ({"lit": "true", "mode": "steady"}, use("string_lights")), ({"lit": "true", "mode": "running"}, use("string_lights_running")),
                            ({"lit": "true", "mode": "twinkling"}, [use(f"string_lights_twinkling_{n}") for n in range(4)]),
                            ({"start": "true"}, use("string_lights_start")), ({"end": "true"}, use("string_lights_end"))):
            parts.append({"when": {"axis": axis, **when}, "apply": apply})
    for name in ("string_lights", "christmas_lights", "colorful_lights"):
        write(f"blockstates/{name}", {"multipart": parts})

    texture = "brollies:block/clothesline"
    model("clothesline", texture, [rope(0, 16, 13, 0.35, 0)])
    model("clothesline_start", texture, [rope(-7, 0, 13, 0.35, 0)])
    model("clothesline_end", texture, [rope(16, 23, 13, 0.35, 0)])
    wood = {**{s: ("#t", (0, 8, 1.2, 11)) for s in ("north", "south", "east", "west")}, "up": ("#t", (0, 8, 1.2, 9)), "down": ("#t", (0, 8, 1.2, 9))}
    model("clothesline_pegs", texture, [box((x - 0.6, 11.4, 7.2), (x + 0.6, 14.4, 8.8), wood) for x in (4.5, 11.5)])
    line_state("clothesline", (({"used": "true"}, "clothesline_pegs"),))
    for name in ("string_lights", "christmas_lights", "colorful_lights", "clothesline"):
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

    for name in ("umbrella", "paper_umbrella", "copper_umbrella", "phantom_umbrella", "red_shroombrella", "brown_shroombrella",
                 "crimson_shroombrella", "warped_shroombrella"):
        wool = name == "umbrella"
        copper = name == "copper_umbrella"

        def look(pose, slot=False):
            if copper:
                return choose("brollies:weathering", [(s[:-1], model(f"{s}{name}{pose}")) for s in STAGES[1:]], model(name + pose))
            if not wool:
                shroom = "shroom" in name and pose in ("", "_closed_icon")
                return model(name + pose, (white,) * 3 + tuple({"type": "minecraft:constant", "value": shade * 0x10101 - 0x1000000} for shade in SHADES) if shroom else ())
            kind = "brollies:glow_model"
            return choose("brollies:pattern", [(p, model(f"{name}{pose}{'_icon' if slot and i >= 3 else ''}_{p}", umbrella, kind)) for i, p in enumerate(PATTERNS)],
                          model(name + pose, umbrella[:1]))
        # Held, worn or lying around it is open. Everywhere else it is an icon. A closed one looks closed everywhere, except on a head.
        shown = choose("minecraft:display_context", [(["thirdperson_lefthand", "thirdperson_righthand", "firstperson_lefthand",
                                                       "firstperson_righthand", "head", "ground"], look("_open"))], look(""))
        flat = ["gui", "fixed"]
        slot = look("_closed_icon") if "shroom" in name else look("_closed", True)
        item(name, choose("brollies:closed", [("closed", choose("minecraft:display_context", [("head", look("_open")), *([(flat, slot)] if slot != look("_closed") else [])],
                                                                look("_closed")))], shown))
        for pose in ("_open", "_closed"):
            item(name + pose, look(pose))
    for name in ("patio_parasol", "awning", "beach_towel", "deck_chair", "sky_lantern"):
        item(name, model(name, (white, {"type": "brollies:stripes"})))
    yellow = {"type": "minecraft:dye", "default": 0xF7C540 - 0x1000000}
    item("rain_hat", choose("minecraft:display_context", [("head", model("rain_hat_worn", (yellow,)))], model("rain_hat", (yellow,))))
    item("pet_raincoat", model("pet_raincoat", (yellow,)))
    for name in ("raincoat", "rubber_boots"):
        item(name, model(name, (yellow,)))
        write(f"equipment/{name}", {"layers": {"humanoid": [{"dyeable": {"color_when_undyed": 0xF7C540 - 0x1000000}, "texture": f"brollies:{name}"},
                                                            {"texture": f"brollies:{name}_overlay"}]}}, NEW)
    for name in ("lightning_parasol", "weather_vane", "wind_chimes"):
        item(name, choose("brollies:weathering", [(s[:-1], model(s + name)) for s in STAGES[1:]], model(name)))
    for name in ("string_lights", "christmas_lights", "colorful_lights", "clothesline", "umbrella_stand", "rain_sensor", "rain_drum",
                 *(f"{c}_mushroom_parasol" for c in ("red", "brown", "crimson", "warped"))):
        item(name, model(name))


if __name__ == "__main__":
    umbrella_templates()
    shroombrellas()
    outfit()
    parasol()
    mushroom_parasols()
    awning()
    beach()
    sky_lantern()
    chimes()
    weather_vane()
    rain_drum()
    lines()
    parasol_banner()
    hanging()
    stand()
    sensor()
    item_files()
