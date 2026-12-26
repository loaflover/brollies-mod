# CurseForge page

## Summary (under 250 characters)

Umbrellas that really keep the rain and sun off: hold them, hang them over a street or glide with one. Adds parasols, awnings, string lights, clotheslines, giant mushrooms, wind chimes, a drum the rain plays, and a villager who sells it all.

## Description

**Brollies adds umbrellas that work.** Hold one in either hand and the game treats you as dry and shaded.

**Umbrellas**

- **Umbrella** (wool and sticks): takes the colour of the wool you use. Dye it later, or mix your own colour.
- **Paper Umbrella** (paper and bamboo): cheap, but it wears out fast.
- **Copper Umbrella**: attracts lightning to whoever holds it in a thunderstorm. You have been warned.
- **Phantom Umbrella** (phantom membrane): slows your fall while you hold it. Jump over a campfire and the smoke lifts you up; put a hay bale under the fire to go twice as high.
- **Shroombrella** (mushrooms, mycelium and a stick): a giant mushroom to stand under. The red one is a tall spotted dome, the brown one is wide and flat. The crimson and warped ones glow and do not burn.

**Patterns**: craft the wool umbrella with a dye and string, a slimeball, leather, gunpowder, a flower or glowstone dust for stripes, dots, a rim, a creeper face, flowers or stars. Add a glow ink sac to make the pattern glow. Wandering traders sometimes sell rare ones: hearts, a moon, a fish or lightning.

**Hang them up**: right-click a clothesline with any umbrella. Hang a whole row across a street and stay dry below.

**Blocks**

- **Patio Parasol**: shelters the 3x3 area beneath it. Comes in 16 colours. Right-click to open or close it, or use redstone. Use a stick to make it taller, up to four lanterns to light it up, and banners to decorate it.
- **Awning**: a striped roof for shop fronts and windows, in 16 colours. Any width, and around corners: a row opens and closes as one, by hand or with redstone.
- **String Lights**: hang them across a street or between parasols. Dye the bulbs any colour, and switch them by hand or with redstone.
- **Clothesline**: for umbrellas, and to hang your leather armor out to dry. A setting allows all armor.
- **Mushroom Parasol**, red or brown: a giant mushroom that shelters the same area. Land on top and you bounce.
- **Nether Mushroom Parasol**, crimson or warped: no bounce, but it glows.
- **Wind Chimes**: they sway and tinkle in the wind, more in rain, and go wild in a thunderstorm. In December you may hear a Christmas tune in them.
- **Rain Drum**: a steel tongue drum that the rain plays. Put it under the edge of a parasol or awning and it plays faster.
- **Rain Sensor**: like a daylight detector, but for rain. Connect one to a parasol or awning with redstone and it opens itself when it rains. Keep the sensor out from under it, or it stays dry.
- **Umbrella Stand**: holds up to four umbrellas and shows them. Works with comparators.

**The Brellasmith**: a villager who works at an umbrella stand. Sells umbrellas in every colour, some with patterns, and most of the blocks above. Buys wool, paper, bamboo and copper.

**The mushroom items need mycelium**, so you have to find a mushroom island first (and bring Silk Touch).

**Rain drips** from the edges of umbrellas, parasols and awnings.

**Rain sounds different** under an umbrella, a parasol or an awning: muffled, with drops tapping on the cloth.

**Villagers and wandering traders** put up an umbrella when it rains on them and put it away afterwards.

**Some zombies and skeletons** that spawn in the rain bring an umbrella too. They do not burn in daylight while they hold it, and sometimes drop it when you kill them.

Ten settings in `config/brollies.properties` turn off villager umbrellas, monster umbrellas, lightning, wear, slow falling, the campfire lift, the ringing of wind chimes, their Christmas tunes and the dripping, and allow all armor on clotheslines.

**Limits**

- It must be installed on both the server and the player's game.
- An umbrella in your hand shelters only you, not the horse you ride or the friend next to you.
- Only rain and sunlight are blocked. Snow falls as usual, and lightning can still hit you.
- Rain is drawn stopping at parasols, awnings, hanging umbrellas and players' umbrellas. Shader or performance mods that replace the rain may still draw it falling through. The shelter itself still works.
- Awnings go around corners that stick out, not ones that go in.
- String lights and clotheslines hang in a straight line, not diagonally.
- With some performance mods, glowing patterns may look like normal ones.
- Patterns go on the wool umbrella only. Parasols and awnings always have stripes.
- The parasol's canopy is wider than its block, so it will poke through walls and blocks placed right next to it. Two parasols keep their distance.
- The glowing shroombrellas light up themselves, but not the ground around you. On a clothesline they do.
- Villager umbrellas are only a picture. They cannot be traded for, stolen or dropped, and they do not shelter the villager.
- Villagers with a changed model from another mod may not show an umbrella.

## Changelog: 1.7.0

New

- **Brellasmith**, a villager who works at an umbrella stand. Stands that are already in your world count too.
- **Rain Drum**: rain plays soft notes on it, faster under the edge of a parasol, awning or hanging umbrella.
- **Crimson and Warped Shroombrella**: they glow and do not burn.
- Up to four lanterns on a parasol, one per side.
- Wind chimes sway in the wind, and their tubes swing when they ring. In December they sometimes find a Christmas tune. The setting `christmas` turns that off.
- Our own soft sounds for the wind chimes and for bouncing on a mushroom.

Changed

- Umbrellas hang from clotheslines only. Those that hang from blocks or strings in your world stay up, and you can take them down.
- A new parasol has to keep clear of the ones next to it. Those that overlap in your world stay.
- After placing a parasol, the game tells you how to make it taller.

Fixed

- Wind chimes stay close to the pole when a parasol closes, and hang from the cloth of an awning, open or rolled up.
- Closed shroombrellas in the stand look like small mushrooms, and no longer stick through each other.

## Categories

Main: Cosmetic. Also: Armor, Tools, and Weapons; Adventure and RPG.

## Supported versions

| File | Minecraft | Loader | Needs |
|---|---|---|---|
| `brollies-forge-1.20.1-1.7.0.jar` | 1.20.1 | Forge (tested on 47.4.32) | nothing else |
| `brollies-fabric-1.20.1-1.7.0.jar` | 1.20.1 | Fabric (tested on loader 0.16.14 and 0.20.1) | Fabric API |
| `brollies-neoforge-1.21.1-1.7.0.jar` | 1.21, 1.21.1 | NeoForge (tested on 21.0.167 and 21.1.268) | nothing else |
| `brollies-fabric-1.21.1-1.7.0.jar` | 1.21, 1.21.1 | Fabric (tested on loader 0.16.14) | Fabric API |
| `brollies-neoforge-26.1-1.7.0.jar` | 26.1.2 | NeoForge (tested on 26.1.2.71 and 26.1.2.130) | nothing else |
| `brollies-fabric-26.1-1.7.0.jar` | 26.1, 26.1.1, 26.1.2 | Fabric (tested on loader 0.18.4 and 0.20.1) | Fabric API |
| `brollies-neoforge-26.2-1.7.0.jar` | 26.2 | NeoForge (tested on 26.2.0.57 and 26.2.0.95) | nothing else |
| `brollies-fabric-26.2-1.7.0.jar` | 26.2 | Fabric (tested on loader 0.18.4 and 0.20.1) | Fabric API |
| `brollies-neoforge-26.3-1.7.0.jar` | 26.3 | NeoForge (tested on 26.3.0.76 and 26.3.0.119) | nothing else |
| `brollies-fabric-26.3-1.7.0.jar` | 26.3 | Fabric (tested on loader 0.19.3 and 0.20.1) | Fabric API |
| `brollies-neoforge-26.4-1.7.0.jar` | 26.4, 26.4.1 | NeoForge (tested on 26.4.0.0-beta, 26.4.0.34-beta and 26.4.1.5-beta, there are only betas so far) | nothing else |
| `brollies-fabric-26.4-1.7.0.jar` | 26.4, 26.4.1 | Fabric (tested on loader 0.20.0 and 0.20.1) | Fabric API |

## Pictures

Use the ones in `screenshots/`. `icon.png` is the page icon.
