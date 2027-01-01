#!/usr/bin/env python3
"""Writes the recipes, loot tables, tags and recipe-book unlocks for every game version.

Run from anywhere:  python3 make_data.py
1.20.1 and 1.21.1 use different folder names and a different recipe result format.
26.3 and later write ingredients, conditions and changes to an item in shorter ways. What is made for 1.21.1 is turned into that.
26.2 does so for ingredients only. Its folder holds just the files that differ from those in common-26.4.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MOD = "brollies"
WOOL, STICK, BAMBOO = {"tag": "minecraft:wool"}, {"item": "minecraft:stick"}, {"item": "minecraft:bamboo"}
# Only found on mushroom islands, and only with Silk Touch. That is what keeps the mushroom things rare.
MYCELIUM = {"item": "minecraft:mycelium"}

# The rain outfit is leather armour with honeycomb in the gap: wax keeps the water out.
LEATHER, WAX = {"item": "minecraft:leather"}, {"item": "minecraft:honeycomb"}
OUTFIT = {"rain_hat": "head_armor", "raincoat": "chest_armor", "rubber_boots": "foot_armor"}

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
    **{f"{c}_shroombrella": (["MLM", " Y ", " S "], {"M": {"item": f"minecraft:{c}_fungus"}, "L": {"item": "minecraft:shroomlight"}, "Y": MYCELIUM,
                                                     "S": STICK}, MYCELIUM, "equipment") for c in ("crimson", "warped")},
    **{f"{c}_mushroom_parasol": (["BBB", " T ", " Y "], {"B": {"item": f"minecraft:{c}_mushroom_block"}, "T": {"item": "minecraft:mushroom_stem"},
                                                          "Y": MYCELIUM}, MYCELIUM, "building") for c in ("red", "brown")},
    **{f"{c}_mushroom_parasol": (["BLB", " T ", " Y "], {"B": {"item": f"minecraft:{b}"}, "L": {"item": "minecraft:shroomlight"},
                                                          "T": {"item": f"minecraft:{c}_stem"}, "Y": MYCELIUM}, MYCELIUM, "building")
       for c, b in (("crimson", "nether_wart_block"), ("warped", "warped_wart_block"))},
    "lightning_parasol": (["CLC", " P "], {"C": {"item": "minecraft:copper_ingot"}, "L": {"item": "minecraft:lightning_rod"}, "P": {"item": f"{MOD}:patio_parasol"}},
                          {"item": "minecraft:lightning_rod"}, "redstone"),
    "weather_vane": ([" C ", "CXC", " C "], {"C": {"item": "minecraft:copper_ingot"}, "X": {"item": "minecraft:compass"}}, {"item": "minecraft:compass"}, "redstone"),
    "awning": (["WWW", "S S"], {"W": WOOL, "S": STICK}, WOOL, "building", 2),
    "beach_towel": (["WWW", "T T"], {"W": WOOL, "T": {"item": "minecraft:string"}}, WOOL, "building"),
    "deck_chair": (["W S", "SWS", "S S"], {"W": WOOL, "S": STICK}, WOOL, "building"),
    "string_lights": (["SSS", "GDG"], {"S": {"item": "minecraft:string"}, "G": {"item": "minecraft:glass"}, "D": {"item": "minecraft:glowstone_dust"}},
                      {"item": "minecraft:glowstone_dust"}, "building", 8),
    "clothesline": (["SSS", "K K"], {"S": {"item": "minecraft:string"}, "K": STICK}, {"item": "minecraft:string"}, "building", 8),
    "wind_chimes": ([" S ", "TTT", "CCC"], {"S": STICK, "T": {"item": "minecraft:string"}, "C": {"item": "minecraft:copper_ingot"}},
                    {"item": "minecraft:copper_ingot"}, "building"),
    "rain_drum": (["III", "INI"], {"I": {"item": "minecraft:iron_ingot"}, "N": {"item": "minecraft:note_block"}}, {"item": "minecraft:note_block"}, "building"),
    "patio_parasol": (["WWW", " F ", " F "], {"W": WOOL, "F": {"tag": "minecraft:wooden_fences"}}, WOOL, "building"),
    "rain_hat": (["LLL", "LHL"], {"L": LEATHER, "H": WAX}, WAX, "equipment"),
    "raincoat": (["LHL", "LLL", "LLL"], {"L": LEATHER, "H": WAX}, WAX, "equipment"),
    "rubber_boots": (["LHL", "L L"], {"L": LEATHER, "H": WAX}, WAX, "equipment"),
    "pet_raincoat": (["LHL", "LLL"], {"L": LEATHER, "H": WAX}, WAX, "equipment"),
    # The dye in the middle decides about the colour, see WoolColour.java.
    "sky_lantern": (["PPP", "PDP", " T "], {"P": {"item": "minecraft:paper"}, "D": {"tag": f"{MOD}:dyes"}, "T": {"item": "minecraft:torch"}},
                    {"item": "minecraft:paper"}, "misc", 4),
    "umbrella_stand": (["B B", "B B", "BBB"], {"B": {"item": "minecraft:brick"}}, {"item": "brollies:umbrella"}, "building"),
    "rain_sensor": (["GGG", "CCC", "SSS"], {"G": {"item": "minecraft:glass"}, "C": {"item": "minecraft:copper_ingot"},
                                            "S": {"tag": "minecraft:wooden_slabs"}}, {"item": "minecraft:copper_ingot"}, "redstone"),
}
# What to add to an umbrella and a dye. UmbrellaPattern.java has the same list.
PATTERNS = {"stripes": {"item": "minecraft:string"}, "dots": {"item": "minecraft:slime_ball"}, "rim": {"item": "minecraft:leather"},
            "creeper": {"item": "minecraft:gunpowder"}, "flowers": {"tag": "minecraft:small_flowers"}, "stars": {"item": "minecraft:glowstone_dust"}}
# The colours of the bulbs, in order. Content.java has the same.
LIGHTS = {"christmas_lights": ("red", "green", "white"), "colorful_lights": ("red", "green", "blue", "yellow")}
# What the Brellasmith buys and sells at each level: (item, count, emeralds, uses, xp, finish). Brellasmith.java has the same list for the older versions.
SMITH_BUYS = {1: [("white_wool", 18, 16, 2), ("paper", 24, 16, 2)], 2: [("bamboo", 32, 16, 10), ("red_wool", 18, 16, 10)], 3: [("copper_ingot", 12, 12, 20)],
              4: [("blue_wool", 16, 12, 30)], 5: []}
SMITH_SELLS = {1: [("paper_umbrella", 1, 2, 12, 1, None), ("umbrella", 1, 4, 12, 2, "coloured")],
               2: [("clothesline", 8, 2, 12, 5, None), ("string_lights", 8, 3, 12, 5, None), ("awning", 2, 3, 12, 5, "coloured"),
                   ("beach_towel", 1, 2, 12, 5, "coloured"), ("sky_lantern", 4, 2, 12, 5, "coloured")],
               3: [("wind_chimes", 1, 4, 12, 10, None), ("patio_parasol", 1, 5, 12, 10, "coloured"), ("umbrella", 1, 6, 12, 10, "patterned"),
                   ("rain_hat", 1, 5, 12, 10, None), ("rubber_boots", 1, 5, 12, 10, None), ("deck_chair", 1, 3, 12, 10, "coloured")],
               4: [("copper_umbrella", 1, 9, 6, 15, None), ("rain_sensor", 1, 6, 12, 15, None), ("raincoat", 1, 9, 12, 15, None), ("pet_raincoat", 1, 6, 12, 15, "coloured")],
               5: [("rain_drum", 1, 10, 12, 30, None), ("umbrella", 1, 12, 6, 30, "glowing")]}
# Our advancements: parent, icon, title, what to do. Goals.java gives them.
# Four rows at most, or the window of the game cannot show them all at once.
GOALS = {
    "root": (None, "umbrella", "Brollies", "Stay dry under an umbrella in the rain"),
    "pattern": ("root", "umbrella", "Make It Yours", "Craft an umbrella with a pattern"),
    "trade": ("pattern", "umbrella_stand", "Shady Business", "Trade with a Brellasmith"),
    "smoke": ("root", "phantom_umbrella", "Practically Perfect", "Ride campfire smoke with a phantom umbrella"),
    "lightning": ("smoke", "lightning_parasol", "Better You Than Me", "Be there when lightning hits a lightning parasol"),
    "clothesline": ("root", "clothesline", "Hung Out to Dry", "Hang an umbrella on a clothesline"),
    "snow": ("clothesline", "awning", "Cold Shoulder", "Close a snowy awning or parasol on somebody"),
    "raincoat": ("root", "pet_raincoat", "Raining Cats and Dogs", "Put a raincoat on your cat or dog"),
    "sky_lantern": ("raincoat", "sky_lantern", "Up Past Bedtime", "Let a sky lantern go at night"),
    "shroombrellas": ("trade", "red_shroombrella", "Mushroom for One More", "Stay dry under all four shroombrellas"),
}
DYES = ("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black")
PARASOLS = [n for n in RECIPES if n.endswith("parasol")]
# Things that turn green. Their items remember it.
COPPER = ("lightning_parasol", "weather_vane", "wind_chimes")
UMBRELLAS = [f"{MOD}:{n}" for n in RECIPES if n.endswith("brella")]


def write(base, path, data):
    text = json.dumps(data, indent=2) + "\n"
    if base == "common-26.2" and text == (ROOT / "common-26.4/src/main/resources/data" / path).read_text():
        return
    file = ROOT / base / "src/main/resources/data" / path
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(text)


def shorter(data):
    """The same data, the way 26.4 writes it."""
    if isinstance(data, list):
        return [shorter(d) for d in data]
    if not isinstance(data, dict):
        return data
    if data.keys() == {"item"}:
        return data["item"]
    if data.keys() == {"tag"}:
        return "#" + data["tag"]
    if data.get("condition") == "minecraft:block_state_property":
        return {"type": "minecraft:match_block", "blocks": data["block"], "state": data["properties"]}
    out = {}
    for key, value in data.items():
        if key == "conditions" and isinstance(value, list):
            value = shorter(value)
            out["condition"] = value[0] if len(value) == 1 else {"type": "minecraft:all_of", "terms": value}
        elif key == "functions":
            out["modifier"] = shorter(value)
        elif key in ("condition", "function"):
            out["type"] = value
        else:
            out[key] = shorter(value)
    return out


def tag(*values):
    return {"replace": False, "values": list(values)}


for base in ("common-1.20.1", "common-1.21.1", "common-26.4", "common-26.2"):
    new = base != "common-1.20.1"
    newer = base.startswith("common-26")
    newest = base == "common-26.4"
    s = "" if new else "s"  # 1.21 dropped the plural folder names
    if newest:  # What a dispenser does is data from 26.4 on. The older versions of 26 do not read this.
        write(base, f"{MOD}/dispense_behavior/use.json", [{"type": f"{MOD}:use"}])
    crafts = {}
    for name, (pattern, key, unlock, category, *count) in RECIPES.items():
        crafts[name] = (unlock, {
            "type": "minecraft:crafting_shaped",
            "category": category,
            "pattern": pattern,
            "key": key,
            "result": {"id" if new else "item": f"{MOD}:{name}", "count": count[0] if count else 1},
        })
    for pattern, material in PATTERNS.items():
        crafts[f"umbrella_{pattern}"] = ({"item": f"{MOD}:umbrella"}, {
            "type": "minecraft:crafting_shapeless", "category": "equipment", "group": "umbrella_pattern",
            "ingredients": [{"item": f"{MOD}:umbrella"}, {"tag": f"{MOD}:dyes"}, material],
            "result": {"id" if new else "item": f"{MOD}:umbrella", "count": 1},
        })
    crafts["umbrella_glow"] = ({"item": "minecraft:glow_ink_sac"}, {
        "type": "minecraft:crafting_shapeless", "category": "equipment", "group": "umbrella_pattern",
        "ingredients": [{"item": f"{MOD}:umbrella"}, {"item": "minecraft:glow_ink_sac"}],
        "result": {"id" if new else "item": f"{MOD}:umbrella", "count": 1},
    })
    for name, dyes in LIGHTS.items():
        crafts[name] = ({"item": f"{MOD}:string_lights"}, {
            "type": "minecraft:crafting_shapeless", "category": "building",
            "ingredients": [{"item": f"{MOD}:string_lights"}] * 4 + [{"item": f"minecraft:{d}_dye"} for d in dyes],
            "result": {"id" if new else "item": f"{MOD}:{name}", "count": 4},
        })
    write(base, f"{MOD}/tags/item{s}/clothes.json", tag(*(f"minecraft:leather_{p}" for p in ("helmet", "chestplate", "leggings", "boots")), *(f"{MOD}:{p}" for p in OUTFIT)))
    write(base, f"{MOD}/tags/item{s}/dyes.json", tag(*(f"minecraft:{d}_dye" for d in DYES)))
    for name, (unlock, craft) in crafts.items():
        write(base, f"{MOD}/recipe{s}/{name}.json", shorter(craft) if newer else craft)
        if new:
            predicate = {"items": "#" + unlock["tag"] if "tag" in unlock else unlock["item"]}
        else:
            predicate = {"tag": unlock["tag"]} if "tag" in unlock else {"items": [unlock["item"]]}
        write(base, f"{MOD}/advancement{s}/recipes/{name}.json", {
            "parent": "minecraft:recipes/root",
            "criteria": {
                "has_material": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [predicate]}},
                "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipes" if newest else "recipe": f"{MOD}:{name}"}},
            },
            "requirements": [["has_material", "has_the_recipe"]],
            "rewards": {"recipes": [f"{MOD}:{name}"]},
        })

    for name, (parent, icon, *_) in GOALS.items():
        hard = name == "shroombrellas"
        picture = "gui/advancements/backgrounds/adventure"
        write(base, f"{MOD}/advancement{s}/{name}.json", {
            **({"parent": f"{MOD}:{parent}"} if parent else {}),
            "display": {"icon": {"id" if new else "item": f"{MOD}:{icon}"}, "title": {"translate": f"advancements.{MOD}.{name}.title"},
                        "description": {"translate": f"advancements.{MOD}.{name}.description"}, **({"frame": "challenge"} if hard else {}),
                        **({} if parent else {"background": f"minecraft:{picture}" if newer else f"minecraft:textures/{picture}.png"})},
            "criteria": {part: {"trigger": "minecraft:impossible"} for part in (("red", "brown", "crimson", "warped") if hard else ("done",))},
            **({"rewards": {"experience": 50}} if hard else {}),
        })

    for block in (*PARASOLS, "awning", "beach_towel", "deck_chair", "wind_chimes", "string_lights", "christmas_lights", "colorful_lights", "clothesline", "umbrella_stand", "rain_sensor", "rain_drum", "weather_vane"):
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
        elif block in ("awning", "deck_chair", "beach_towel"):
            entries += [{**entry, "conditions": [{"condition": "minecraft:inverted", "term": state(color="red")}],
                         "functions": [{"function": "minecraft:copy_state", "block": f"{MOD}:{block}", "properties": ["color"]}]}]
            entry["conditions"] = [state(color="red")]
            if block == "beach_towel":  # the half for the feet drops nothing
                for e in entries:
                    e["conditions"].append(state(head="true"))
        elif block.endswith("parasol"):
            entries += [stick]
            for e, middle in zip(entries, ("false", "true")):
                e["conditions"] = [state(half="lower", middle=middle)]
        if block in COPPER:  # only what is not as new gets written on the item, so new ones stay stackable
            entry["functions"] = [{"function": "minecraft:copy_state", "block": f"{MOD}:{block}", "properties": ["weathering"],
                                   "conditions": [{"condition": "minecraft:inverted", "term": state(weathering="unaffected")}]},
                                  {"function": "minecraft:copy_state", "block": f"{MOD}:{block}", "properties": ["waxed"], "conditions": [state(waxed="true")]}]
        # The lanterns on a parasol are added by ParasolBlockBase.getDrops.
        loot = {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [e],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]} for e in entries],
        }
        write(base, f"{MOD}/loot_table{s}/blocks/{block}.json", shorter(loot) if newest else loot)

    write(base, f"minecraft/tags/block{s}/mineable/axe.json", tag(*(f"{MOD}:{b}" for b in (*(p for p in PARASOLS if p not in COPPER), "awning", "wind_chimes", "rain_sensor", "deck_chair"))))
    write(base, f"minecraft/tags/block{s}/mineable/pickaxe.json", tag(f"{MOD}:umbrella_stand", f"{MOD}:rain_drum", *(f"{MOD}:{b}" for b in COPPER if b != "wind_chimes")))
    write(base, "minecraft/tags/point_of_interest_type/acquirable_job_site.json", tag(f"{MOD}:brellasmith"))
    # The game would lay its snow in the block above, half inside the cloth. SnowLoad.java takes care of it instead.
    write(base, f"minecraft/tags/block{s}/{'cannot_support_snow_layer' if newer else 'snow_layer_cannot_survive_on'}.json", tag(*(f"{MOD}:{b}" for b in (*PARASOLS, "awning"))))
    loot = {"type": "minecraft:chest", "pools": [
        {"rolls": {"type": "minecraft:uniform", "min": 2, "max": 4}, "bonus_rolls": 0, "entries": [
            {"type": "minecraft:item", "name": f"minecraft:{name}", "weight": weight,
             "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": most}, "add": False}]}
            for name, weight, most in (("paper", 4, 4), ("string", 3, 3), ("stick", 3, 4), ("white_wool", 3, 2), ("leather", 2, 2), ("bread", 2, 3))]},
        {"rolls": 1, "bonus_rolls": 0, "entries": [
            {"type": "minecraft:empty", "weight": 7}, {"type": "minecraft:item", "name": "minecraft:emerald", "weight": 3}]}]}
    write(base, f"{MOD}/loot_table{s}/chests/brellasmith.json", shorter(loot) if newest else loot)
    if newer:
        # Dyeing is a recipe like others now, and what the wandering trader sells is data too.
        write(base, f"{MOD}/recipe/umbrella_dyed.json", {"type": "minecraft:crafting_dye", "group": "dyed_umbrella", "target": f"{MOD}:umbrella",
                                                         "dye": "#minecraft:dyes", "result": {"id": f"{MOD}:umbrella"}})
        # What rain, snow and lightning stop on. 26.2 and older work that out from the shape of a block.
        write(base, "minecraft/tags/block/blocks_motion_no_leaves.json", tag(*(f"{MOD}:{b}" for b in (*PARASOLS, "awning", "hanging_umbrella", "rain_sensor", "rain_drum"))))
        # Twice in a list of which two are taken, so about one trader in five has one.
        trades = [f"wandering_trader/rare_umbrella{n}" for n in ("", "_2")]
        for trade in trades:
            write(base, f"{MOD}/villager_trade/{trade}.json", {
                "wants": {"id": "minecraft:emerald", "count": {"type": "minecraft:uniform", "min": 8, "max": 14}},
                "gives": {"id": f"{MOD}:umbrella"},
                **({"given_item_modifier": {"type": f"{MOD}:rare_pattern"}} if newest else {"given_item_modifiers": [{"function": f"{MOD}:rare_pattern"}]}),
                "max_uses": 1, "xp": 5, "reputation_discount": 0.05})
        write(base, "minecraft/tags/villager_trade/wandering_trader/uncommon.json", tag(*(f"{MOD}:{t}" for t in trades)))
        for level in range(1, 6):
            trades = {}
            for item, count, uses, xp in SMITH_BUYS[level]:
                trades[f"{item}_emerald"] = {"wants": {"id": f"minecraft:{item}", "count": count}, "gives": {"id": "minecraft:emerald"}, "max_uses": uses, "xp": xp}
            for item, count, emeralds, uses, xp, finish in SMITH_SELLS[level]:
                change = {} if not finish else {"given_item_modifier": {"type": f"{MOD}:smith_finish", "finish": finish}} if newest \
                    else {"given_item_modifiers": [{"function": f"{MOD}:smith_finish", "finish": finish}]}
                trades[f"emerald_{item}"] = {"wants": {"id": "minecraft:emerald", "count": emeralds}, "gives": {"id": f"{MOD}:{item}", "count": count}, **change,
                                             "max_uses": uses, "xp": xp}
            for name, trade in trades.items():
                write(base, f"{MOD}/villager_trade/brellasmith/{level}/{name}.json", {**trade, "reputation_discount": 0.05})
            write(base, f"{MOD}/tags/villager_trade/brellasmith/level_{level}.json", tag(*(f"{MOD}:brellasmith/{level}/{n}" for n in trades)))
            write(base, f"{MOD}/trade_set/brellasmith/level_{level}.json", {
                "trades": f"#{MOD}:brellasmith/level_{level}", "amount": 2, "random_sequence": f"{MOD}:trade_set/brellasmith/level_{level}"})
        for piece in (*OUTFIT, "pet_raincoat"):
            write(base, f"{MOD}/recipe/{piece}_dyed.json", {"type": "minecraft:crafting_dye", "group": "dyed_outfit", "target": f"{MOD}:{piece}",
                                                            "dye": "#minecraft:dyes", "result": {"id": f"{MOD}:{piece}"}})
    elif new:
        write(base, "minecraft/tags/item/dyeable.json", tag(f"{MOD}:umbrella", *(f"{MOD}:{p}" for p in (*OUTFIT, "pet_raincoat"))))
    if new:
        # Unbreaking and Mending. 1.20.1 allows these on anything with durability already.
        write(base, "minecraft/tags/item/enchantable/durability.json", tag(*UMBRELLAS))
        for piece, kind in OUTFIT.items():
            write(base, f"minecraft/tags/item/{kind}.json", tag(f"{MOD}:{piece}"))
