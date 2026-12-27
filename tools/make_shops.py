#!/usr/bin/env python3
"""Writes the shop of the Brellasmith, one small house for each kind of village.

Run from anywhere:  python3 make_shops.py
Every version gets the same house. Only the number of the game version and the way items are written differ.
"""
import gzip
import io
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
# The folder, the data version (1.20.1, 1.21.1 and 26.1), and whether items are written the new way.
VERSIONS = [("common-1.20.1", "structures", 3465, False), ("common-1.21.1", "structure", 3955, True), ("common-26.4", "structure", 4786, True)]
W, H, D = 9, 8, 10


def nbt(data):
    """A bool is a byte, an int an int. Lists hold one kind."""
    out = io.BytesIO()

    def text(s):
        raw = s.encode()
        out.write(struct.pack(">H", len(raw)) + raw)

    def kind(v):
        return 1 if isinstance(v, bool) else 3 if isinstance(v, int) else 8 if isinstance(v, str) else 9 if isinstance(v, list) else 10

    def value(v):
        k = kind(v)
        if k == 1:
            out.write(struct.pack(">b", v))
        elif k == 3:
            out.write(struct.pack(">i", v))
        elif k == 8:
            text(v)
        elif k == 9:
            out.write(struct.pack(">bi", kind(v[0]) if v else 0, len(v)))
            for e in v:
                value(e)
        else:
            for name, e in v.items():
                out.write(struct.pack(">b", kind(e)))
                text(name)
                value(e)
            out.write(b"\0")
    out.write(b"\x0a\0\0")
    value(data)
    return gzip.compress(out.getvalue(), mtime=0)


STYLES = {
    "plains": dict(corner="stripped_oak_log", low="cobblestone", wall="oak_planks", roof="oak_stairs", gable="oak_planks", floor="oak_planks", base="cobblestone",
                   beam="stripped_oak_log", door="oak_door", fence="oak_fence", ground="grass_block", path="dirt_path", colour="red", other="yellow"),
    "taiga": dict(corner="spruce_log", low="cobblestone", wall="spruce_planks", roof="spruce_stairs", gable="spruce_planks", floor="spruce_planks", base="cobblestone",
                  beam="spruce_log", door="spruce_door", fence="spruce_fence", ground="grass_block", path="dirt_path", colour="green", other="white"),
    "savanna": dict(corner="acacia_log", low="orange_terracotta", wall="yellow_terracotta", roof="acacia_stairs", gable="acacia_planks", floor="acacia_planks", base="acacia_planks",
                    beam="acacia_log", door="acacia_door", fence="acacia_fence", ground="grass_block", path="dirt_path", colour="orange", other="magenta"),
    "snowy": dict(corner="stripped_spruce_log", low="polished_diorite", wall="spruce_planks", roof="spruce_stairs", gable="stripped_spruce_wood", floor="spruce_planks", base="cobblestone",
                  beam="stripped_spruce_log", door="spruce_door", fence="spruce_fence", ground="grass_block", path="dirt_path", colour="light_blue", other="red"),
    "desert": dict(corner="cut_sandstone", low="smooth_sandstone", wall="smooth_sandstone", roof=None, gable=None, floor="smooth_sandstone", base="smooth_sandstone",
                   beam=None, door="jungle_door", fence="jungle_fence", ground="sand", path="smooth_sandstone", colour="cyan", other="orange"),
}
DYES = {"red": 0xB02E26, "yellow": 0xFED83D, "green": 0x5E7C16, "white": 0xF9FFFE, "orange": 0xF9801D, "magenta": 0xC74EBD, "light_blue": 0x3AB3DA, "cyan": 0x169C9C}


def shop(style, new):
    """The front looks south (z = 9). y = 0 is the ground, and one walks on y = 1."""
    s = STYLES[style]
    blocks = {}

    def put(x, y, z, name, data=None, **properties):
        name = name if ":" in name else "minecraft:" + name
        blocks[x, y, z] = ({"Name": name, **({"Properties": {k: str(v).lower() for k, v in properties.items()}} if properties else {})}, data)

    def item(name, colour=None):
        if new:
            return {"id": name, "count": 1, **({"components": {"minecraft:dyed_color": DYES[colour]}} if colour else {})}
        return {"id": name, "Count": True, **({"tag": {"display": {"color": DYES[colour]}}} if colour else {})}

    def holds(*items):
        return {"id": "brollies:umbrella_stand", "Umbrellas": list(items)}

    for x in range(W):
        for z in range(D):
            put(x, 0, z, s["ground"])
            for y in range(1, H if s["roof"] else 6):
                put(x, y, z, "air")
    # floor, walls and windows
    for x in range(1, 8):
        for z in range(1, 7):
            edge = x in (1, 7) or z in (1, 6)
            put(x, 0, z, s["base"] if edge else s["floor"])
            if not edge:
                continue
            for y in (1, 2, 3):
                put(x, y, z, s["corner"] if x in (1, 7) and z in (1, 6) else s["low"] if y == 1 else s["wall"])
    for x, z in ((2, 6), (6, 6), (1, 4), (7, 3), (7, 4), (4, 1)):
        along = z in (1, 6)
        put(x, 2, z, "glass_pane", north=not along, south=not along, east=along, west=along, waterlogged=False)  # villages do not join panes by themselves
    for y, half in ((1, "lower"), (2, "upper")):
        put(4, y, 6, s["door"], facing="north", half=half, hinge="left", open=False, powered=False)
    # roof
    if s["roof"]:
        for i in range(4):
            for x in range(W):
                put(x, 4 + i, i, s["roof"], facing="south", half="bottom", shape="straight", waterlogged=False)
                put(x, 4 + i, 7 - i, s["roof"], facing="north", half="bottom", shape="straight", waterlogged=False)
            for x in (1, 7):
                for z in range(i + 1, 7 - i):
                    put(x, 4 + i, z, s["gable"])
        for x in range(1, 8):
            put(x, 4, 4, s["beam"], axis="x")
    else:
        for x in range(1, 8):
            for z in range(1, 7):
                put(x, 4, z, "smooth_sandstone")
                if x in (1, 7) or z in (1, 6):
                    put(x, 5, z, "sandstone_slab", type="bottom", waterlogged=False)
    # inside
    put(2, 1, 2, s["colour"] + "_bed", {"id": "minecraft:bed"}, facing="north", part="head", occupied=False)
    put(2, 1, 3, s["colour"] + "_bed", {"id": "minecraft:bed"}, facing="north", part="foot", occupied=False)
    put(6, 1, 2, "chest", {"id": "minecraft:chest", "LootTable": "brollies:chests/brellasmith"}, facing="west", type="single", waterlogged=False)
    put(6, 1, 3, "crafting_table")
    put(4, 1, 4, s["other"] + "_carpet")
    put(4, 1, 3, s["other"] + "_carpet")
    put(3, 3, 2, "wall_torch", facing="south")
    put(5, 3, 5, "wall_torch", facing="north")
    put(5, 3, 4, "brollies:hanging_umbrella", holds(item("brollies:umbrella", s["other"])), line=False, glowing=False)
    # in front
    for z in (7, 8, 9):
        put(4, 0, z, s["path"])
    for x in range(1, 8):
        put(x, 3, 7, "brollies:awning", facing="south", open=True, corner=False, powered=False, color=s["colour"])
    put(2, 1, 7, "brollies:umbrella_stand", holds(item("brollies:umbrella", s["colour"]), item("brollies:paper_umbrella"), item("brollies:umbrella", s["other"]), item("brollies:paper_umbrella")))
    for y in (1, 2, 3):
        for x in (5, 8):
            put(x, y, 9, s["fence"])
    for x, what in ((6, "rain_hat"), (7, "rubber_boots")):
        put(x, 3, 9, "brollies:clothesline", holds(item(f"brollies:{what}")), axis="x", start=x == 6, end=x == 7, used=True)

    def jigsaw(x, y, z, orientation, joint, name, pool, final):
        put(x, y, z, "jigsaw", {"id": "minecraft:jigsaw", "joint": joint, "name": name, "target": name, "pool": pool, "final_state": final}, orientation=orientation)
    jigsaw(4, 1, 9, "south_up", "aligned", "minecraft:building_entrance", "minecraft:empty", "minecraft:structure_void")
    jigsaw(4, 0, 3, "up_north", "rollable", "minecraft:bottom", f"minecraft:village/{style}/villagers", "minecraft:" + s["floor"])
    if not s["roof"]:  # no eaves here, so the empty strips at the back and at the side go
        return {(x - 1, y, z - 1): b for (x, y, z), b in blocks.items() if x > 0 and z > 0}
    return blocks


for base, folder, version, new in VERSIONS:
    for style in STYLES:
        palette, blocks = [], []
        for (x, y, z), (state, data) in sorted(shop(style, new).items(), key=lambda b: (b[0][1], b[0][2], b[0][0])):
            if state not in palette:
                palette.append(state)
            blocks.append({"pos": [x, y, z], "state": palette.index(state), **({"nbt": data} if data else {})})
        file = ROOT / base / "src/main/resources/data/brollies" / folder / "village" / f"{style}_brellasmith.nbt"
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_bytes(nbt({"DataVersion": version, "size": [max(b["pos"][i] for b in blocks) + 1 for i in range(3)], "palette": palette, "blocks": blocks, "entities": []}))
