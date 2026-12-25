#!/usr/bin/env python3
"""Writes the recipes, loot tables, tags and recipe-book unlocks for both game versions.

Run from anywhere:  python3 make_data.py
1.20.1 and 1.21.1 use different folder names and a different recipe result format.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MOD = "brollies"
WOOL, STICK, BAMBOO = {"tag": "minecraft:wool"}, {"item": "minecraft:stick"}, {"item": "minecraft:bamboo"}
# Only found on mushroom islands, and only with Silk Touch. That is what keeps the mushroom things rare.
MYCELIUM = {"item": "minecraft:mycelium"}

# name: (pattern, key, the ingredient that unlocks it, category)
RECIPES = {
    "umbrella": (["WWW", " S ", " S "], {"W": WOOL, "S": STICK}, WOOL, "equipment"),
    "paper_umbrella": (["PPP", " B ", " B "], {"P": {"item": "minecraft:paper"}, "B": BAMBOO}, BAMBOO, "equipment"),
    "copper_umbrella": ([" C ", "CUC"], {"C": {"item": "minecraft:copper_ingot"}, "U": {"item": "brollies:umbrella"}},
                        {"item": "brollies:umbrella"}, "equipment"),
    "phantom_umbrella": ([" M ", "MUM"], {"M": {"item": "minecraft:phantom_membrane"}, "U": {"item": "brollies:umbrella"}},
                         {"item": "minecraft:phantom_membrane"}, "equipment"),
    **{f"{c}_shroombrella": (["MMM", " Y ", " S "], {"M": {"item": f"minecraft:{c}_mushroom"}, "Y": MYCELIUM, "S": STICK},
                             MYCELIUM, "equipment") for c in ("red", "brown")},
    **{f"{c}_mushroom_parasol": (["BBB", " T ", " Y "], {"B": {"item": f"minecraft:{c}_mushroom_block"}, "T": {"item": "minecraft:mushroom_stem"},
                                                          "Y": MYCELIUM}, MYCELIUM, "building") for c in ("red", "brown")},
    "patio_parasol": (["WWW", " F ", " F "], {"W": WOOL, "F": {"tag": "minecraft:wooden_fences"}}, WOOL, "building"),
    "umbrella_stand": (["B B", "B B", "BBB"], {"B": {"item": "minecraft:brick"}}, {"item": "brollies:umbrella"}, "building"),
    "rain_sensor": (["GGG", "CCC", "SSS"], {"G": {"item": "minecraft:glass"}, "C": {"item": "minecraft:copper_ingot"},
                                            "S": {"tag": "minecraft:wooden_slabs"}}, {"item": "minecraft:copper_ingot"}, "redstone"),
}
UMBRELLAS = [f"{MOD}:{n}" for n in RECIPES if n.endswith("brella")]


def write(base, path, data):
    file = ROOT / base / "src/main/resources/data" / path
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(json.dumps(data, indent=2) + "\n")


def tag(*values):
    return {"replace": False, "values": list(values)}


for base, new in (("common-1.20.1", False), ("neoforge-1.21.1", True)):
    s = "" if new else "s"  # 1.21 dropped the plural folder names
    for name, (pattern, key, unlock, category) in RECIPES.items():
        write(base, f"{MOD}/recipe{s}/{name}.json", {
            "type": "minecraft:crafting_shaped",
            "category": category,
            "pattern": pattern,
            "key": key,
            "result": {"id" if new else "item": f"{MOD}:{name}", "count": 1},
        })
        if new:
            predicate = {"items": "#" + unlock["tag"] if "tag" in unlock else unlock["item"]}
        else:
            predicate = {"tag": unlock["tag"]} if "tag" in unlock else {"items": [unlock["item"]]}
        write(base, f"{MOD}/advancement{s}/recipes/{name}.json", {
            "parent": "minecraft:recipes/root",
            "criteria": {
                "has_material": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [predicate]}},
                "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": f"{MOD}:{name}"}},
            },
            "requirements": [["has_material", "has_the_recipe"]],
            "rewards": {"recipes": [f"{MOD}:{name}"]},
        })

    for block in ("patio_parasol", "red_mushroom_parasol", "brown_mushroom_parasol", "umbrella_stand", "rain_sensor"):
        entry = {"type": "minecraft:item", "name": f"{MOD}:{block}"}
        entries = [entry]
        stick = {"type": "minecraft:item", "name": "minecraft:stick"}

        def state(**properties):
            return {"condition": "minecraft:block_state_property", "block": f"{MOD}:{block}", "properties": properties}
        if block == "patio_parasol":  # the bottom drops the parasol, and each extra piece drops its stick
            # Red is the colour an item has when nothing is written on it, so red ones stay stackable.
            painted = {**entry, "functions": [{"function": "minecraft:copy_state", "block": f"{MOD}:{block}", "properties": ["color"]}]}
            entries += [painted, stick]
            for e, middle in zip(entries, ("false", "false", "true")):
                e["conditions"] = [state(half="lower", middle=middle)]
            entry["conditions"].append(state(color="red"))
            painted["conditions"].append({"condition": "minecraft:inverted", "term": state(color="red")})
        elif block.endswith("parasol"):
            entries += [stick]
            for e, middle in zip(entries, ("false", "true")):
                e["conditions"] = [state(half="lower", middle=middle)]
        write(base, f"{MOD}/loot_table{s}/blocks/{block}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [e],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]} for e in entries],
        })

    write(base, f"minecraft/tags/block{s}/mineable/axe.json", tag(*(f"{MOD}:{b}" for b in ("patio_parasol", "rain_sensor", "red_mushroom_parasol", "brown_mushroom_parasol"))))
    write(base, f"minecraft/tags/block{s}/mineable/pickaxe.json", tag(f"{MOD}:umbrella_stand"))
    if new:
        write(base, "minecraft/tags/item/dyeable.json", tag(f"{MOD}:umbrella"))
        # Unbreaking and Mending. 1.20.1 allows these on anything with durability already.
        write(base, "minecraft/tags/item/enchantable/durability.json", tag(*UMBRELLAS))
