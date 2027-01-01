# Replacing the art

Every picture in Brollies was drawn by a script as a starting point. You can replace any of them, one at a time.

## How to do it

1. Open a picture in a pixel art program (Aseprite, Piskel, GIMP and paint.net all work).
2. Paint over it. Keep the size at **16x16** and save as **PNG** with a transparent background.
3. Save it with exactly the same name in the same folder.
4. Build the mod (`./gradlew build`) and look at it in the game.

32x32 also works if you want more detail. Keep the picture square.

**Do not run `tools/draw_textures.py` after you replace something.** It would draw over your work.

All paths below start from `common/src/main/resources/`.

## 1. Easiest: inventory icons (16x16)

Folder: `assets/brollies/textures/item/`

| File | What it is | Watch out for |
|---|---|---|
| `patio_parasol.png` | Parasol icon without its stripes | |
| `patio_parasol_stripes.png` | The stripes and outline of the icon | Draw in grey: the game colours it. Leave no pixel filled in both pictures |
| `paper_umbrella.png` | Paper umbrella icon | |
| `copper_umbrella.png` | Copper umbrella icon | `exposed_`, `weathered_` and `oxidized_copper_umbrella.png` are the greener ones |
| `weather_vane.png`, `lightning_parasol.png` | Weather vane and lightning parasol icons | The greener ones have the same three words in front |
| `sky_lantern.png`, `sky_lantern_paper.png` | Sky lantern icon: what keeps its own colour, and the paper | Draw the paper in grey: the game colours it |
| `pet_raincoat.png`, `pet_raincoat_overlay.png` | Pet raincoat icon, and the parts that keep their own colour | **Use only greys** in the first |
| `phantom_umbrella.png` | Phantom umbrella icon | |
| `red_shroombrella.png`, `brown_`, `crimson_` and `warped_shroombrella.png` | Shroombrella icons | |
| `red_mushroom_parasol.png`, `brown_`, `crimson_` and `warped_mushroom_parasol.png` | Mushroom parasol icons | |
| `awning.png` | Awning icon without its stripes | |
| `awning_stripes.png` | The stripes and outline of the icon | Draw in grey: the game colours it. Leave no pixel filled in both pictures |
| `wind_chimes.png` | Wind chimes icon | |
| `string_lights.png`, `clothesline.png` | String lights and clothesline icons | |
| `pattern_stripes_icon.png` and the other `pattern_..._icon.png` | Patterns on the wool umbrella icon | **Use only greys**, and stay inside the shape of `umbrella_canopy.png` |
| `rain_hat.png`, `raincoat.png`, `rubber_boots.png` | Rain outfit icons | **Use only greys.** The game adds the dye colour |
| `rain_hat_overlay.png` and the other two `_overlay.png` | The parts that keep their own colour, laid over the icon | |
| `beach_towel.png`, `deck_chair.png` | Towel and chair icons without their stripes | |
| `beach_towel_stripes.png`, `deck_chair_stripes.png` | Their stripes | Draw in grey: the game colours them. Leave no pixel filled in both pictures |
| `umbrella_handle.png` | Handle and tip of the wool umbrella icon | Drawn on top of the canopy below |
| `umbrella_canopy.png` | Cloth of the wool umbrella icon | **Use only greys.** The game adds the dye colour |

## 2. Easy: block textures (16x16)

Folder: `assets/brollies/textures/block/`

| File | What it is | Watch out for |
|---|---|---|
| `umbrella_stand_side.png` | Sides of the stand | Only the middle 10 columns and bottom 11 rows show |
| `umbrella_stand_top.png` | Rim and inside floor of the stand | The rim is the 10x10 ring in the middle |
| `patio_parasol_pole.png` | Parasol pole | Only the left 4 columns show |
| `patio_parasol_base.png` | Parasol foot | Only the middle 8x8 shows |
| `patio_parasol_cloth.png` | Parasol cloth, also used for the awning | The left and right edges must match, as it repeats |
| `patio_parasol_corner.png` | The same cloth cut along the diagonal | Keep the see-through half exactly as it is |
| `patio_parasol_fringe.png` | Fringe around the rim | Only the top 3 rows show |
| `patio_parasol_cloth_stripes.png`, `_corner_stripes.png`, `_fringe_stripes.png` | The coloured stripes, laid over the three pictures above | Draw in grey: the game colours them |
| `wind_chimes.png` | The bits that fly off when wind chimes break | |
| `rain_drum_top.png` | Rain drum from above | The middle 10x10 is the raised part with the tongues |
| `rain_drum_side.png` | Rain drum from the side | Only the top 8 rows show |
| `lightning_parasol_cloth.png`, `_corner.png`, `_fringe.png`, `_pole.png` | Lightning parasol | Cut like the parasol's. The greener ones have `exposed_`, `weathered_` or `oxidized_` in front |
| `lightning_parasol_rod_on.png` | Its rod in the moment it is hit | |
| `weather_vane.png` | Foot and pole of the weather vane | The rooster itself is `textures/entity/weather_vane_....png` |
| `string_lights.png` | String lights | Top left: the glass of a bulb, **only greys**. The 2x2 to its right: the socket. The bottom rows: the wire |
| `clothesline.png` | Clothesline | Top half: the rope. Bottom half: the pegs |
| `rain_sensor_top.png`, `rain_sensor_wet_top.png` | Rain sensor from above, dry and wet | |
| `rain_sensor_inverted_top.png`, `rain_sensor_inverted_wet_top.png` | The same when reversed | |
| `rain_sensor_side.png` | Rain sensor from the side | Only the bottom 6 rows show |
| `beach_towel.png`, `deck_chair.png` and their `_stripes.png` | Cloth of the towel and the chair | Draw the stripes in grey: the game colours them |
| `deck_chair_wood.png` | Frame of the deck chair | |
| `snow_cover.png` | The snow on parasols and awnings | |

## 3. Medium: cloth and poles for the 3D umbrellas (16x16)

Folder: `assets/brollies/textures/item/`

These cover the open umbrella in your hand and the closed one in the stand.

| File | What it is |
|---|---|
| `umbrella_open_cloth.png` | Wool canopy. **Use only greys**, the game adds the dye colour |
| `pattern_stripes.png`, `pattern_dots.png` and so on | Patterns on the wool canopy, laid over the picture above. **Use only greys**, and stay inside its shape |
| `paper_umbrella_open_cloth.png` | Paper canopy |
| `copper_umbrella_open_cloth.png` | Copper canopy. The greener ones have `exposed_`, `weathered_` or `oxidized_` in front, and so do their poles |
| `phantom_umbrella_open_cloth.png` | Phantom canopy, with a ragged edge |
| `umbrella_pole.png` | Wooden pole and grip |
| `paper_umbrella_pole.png` | Bamboo pole and grip |
| `copper_umbrella_pole.png` | Metal pole and grip |
| `phantom_umbrella_pole.png` | Bone pole and grip |

- The cloth picture is one of four matching sides. The point is the top of the umbrella and the bottom row is the rim.
  Keep the wedge shape, or gaps will show where the sides meet.
- On the poles, the left 4 columns are the shaft and columns 9 to 12 are the grip.

**Shroombrellas** use one bigger picture each (64x64): `red_shroombrella_model.png`, and the same for `brown`, `crimson` and `warped`.

| Part of the picture | What it is |
|---|---|
| Top left, 32x32 | The cap seen from above |
| Top right, 32x32 | The gills seen from below |
| Left, rows 33 to 48 | The sides of the cap |
| Columns 41 to 46, below the gills | The stem |
| Columns 49 to 54, below the gills | The folded cap in the stand |

**Mushroom parasols** use one 128x128 picture each, in `assets/brollies/textures/block/`: `red_mushroom_parasol.png`,
`brown_mushroom_parasol.png`, `crimson_mushroom_parasol.png` and `warped_mushroom_parasol.png`.

| Part of the picture | What it is |
|---|---|
| Top left, 48x48 | The cap seen from above |
| Columns 65 to 112, top 48 rows | The gills seen from below |
| Left, rows 65 to 80 | The sides of the cap |
| Columns 65 to 80, rows 65 to 80 | The sides of the closed cap |
| Columns 92 to 101, rows 65 to 94 | The stem, with its ends below row 84 |

**The rain outfit when worn**: the hat is `rain_hat_worn.png` in `textures/item/`. Coat and boots are laid out like leather armor and are there three times, because the game keeps moving the folder:
`common-1.20.1/src/main/resources/assets/minecraft/textures/models/armor/`, `common-1.21.1/src/main/resources/assets/brollies/textures/models/armor/` and
`common-26.4/src/main/resources/assets/brollies/textures/entity/equipment/humanoid/`. **Use only greys** in the ones without `_overlay`.

**Things that move** and the villager use 64x64 pictures in `assets/brollies/textures/entity/`.

| File | What it is |
|---|---|
| `small_parts.png` | Wind chimes, and the arms that hold them and the lanterns. Top left: the wooden disc. Below it: a tube, the string, the clapper and its sail. Lower half: the arm of the chimes. Top right: the arm of a lantern |
| `weather_vane_unaffected.png`, `_exposed.png`, `_weathered.png`, `_oxidized.png` | The rooster and the arrow of the weather vane, in its four steps |
| `sky_lantern.png`, `sky_lantern_flame.png` | The flying lantern: its paper, **only greys**, and the light in it |
| `raincoat_cat.png`, `raincoat_wolf.png` and their `_trim.png` | The pet raincoats, laid out like the cat and the wolf. **Use only greys** in the ones without `_trim` |
| `villager/profession/brellasmith.png` | The clothes of the Brellasmith, laid out like every villager |
| `zombie_villager/profession/brellasmith.png` | The same for the zombie, whose sleeves are longer |

The shapes of the chimes are in `client/SmallParts.java`, not in a model file.

## 4. The mod's icon (128x128)

| File | Where it shows |
|---|---|
| `brollies_icon.png` | The in-game mod list. You can also use it for the CurseForge page, where 400x400 looks sharper |

## 5. Harder: 3D models

Open these in [Blockbench](https://www.blockbench.net) (free) with *File > Open Model*.

| File | What it is |
|---|---|
| `assets/brollies/models/item/template_umbrella_open.json` | Open umbrella. The four cloth umbrellas share it. The *Display* tab sets how it is held |
| `assets/brollies/models/item/template_umbrella_closed.json` | Closed umbrella shown in the stand |
| `assets/brollies/models/item/red_shroombrella_open.json` and the other three colours | Open shroombrellas |
| `assets/brollies/models/item/red_shroombrella_closed.json`, `brown_shroombrella_closed.json` | The same, folded in the stand |
| `assets/brollies/models/block/umbrella_stand.json` | Umbrella stand |
| `assets/brollies/models/block/patio_parasol_lower.json` | Parasol foot and lower pole |
| `assets/brollies/models/block/patio_parasol_upper.json` | Open parasol canopy and upper pole |
| `assets/brollies/models/block/patio_parasol_folded.json` | The same, closed |
| `assets/brollies/models/block/red_mushroom_parasol_*.json` and the other three colours | Mushroom parasols, in the same four parts |
| `assets/brollies/models/block/awning_open.json`, `awning_closed.json` | Awning |
| `assets/brollies/models/block/awning_corner_open.json`, `awning_corner_closed.json` | Awning corner |
| `assets/brollies/models/block/string_lights*.json`, `clothesline*.json` | String lights and clothesline. The `_start` and `_end` pieces reach into the wall |
| `assets/brollies/models/block/parasol_banner.json` | The arm that holds a banner on a parasol |
| `assets/brollies/models/block/rain_drum.json` | Rain drum |
| `assets/brollies/models/block/rain_sensor*.json` | Rain sensor |

- The two `..._pattern.json` models are the same umbrellas with the pattern on top. Change both when you change the shape.
- Cloth faces of the two umbrella models need *Tint* switched on, or dyes will not colour them.
- Do not run `tools/make_models.py` after editing these. It would write over your work.
- To give one umbrella its own shape, edit its small file, such as `paper_umbrella_open.json`, in place of the template.

## 6. Sounds

Six sounds are our own. `tools/make_sounds.py` makes them from sine waves and noise, so there are no recordings in them:

| Files in `assets/brollies/sounds/` | Sound |
|---|---|
| `wind_chimes1.ogg` to `3` | One tube of the wind chimes, on the note F. The game plays it higher or lower for the others |
| `rain_drum1.ogg` to `3` | One tongue of the rain drum, also on F, one octave lower |
| `mushroom_bounce1.ogg`, `2` | Bouncing on a mushroom parasol |
| `snow_slide1.ogg` to `3` | Snow sliding off a parasol or an awning |
| `sky_lantern1.ogg` to `3` | Letting go of a sky lantern |
| `weather_vane1.ogg` to `3` | The weather vane turning before rain |

Keep the chimes and the drum on F when you replace them, or the drum and the chimes no longer fit together. Use mono `.ogg` files.

For everything else Brollies uses the game's own sounds:

| Moment | Sound used now |
|---|---|
| Putting an umbrella in the stand | Item placed in an item frame |
| Taking one out | Item taken from an item frame |
| Umbrella breaking | Tool breaking |
| Rubber boots on wet ground | Fishing bobber splashing, quieter and a bit higher |
| Parasol placed, broken or walked on | Wool |
| Mushroom parasol placed, broken or walked on | Wood |
| Nether mushroom parasol placed, broken or walked on | Nether wood |
| Awning, hanging umbrella or beach towel | Wool |
| Deck chair placed, broken or walked on | Wood |
| Armor hung on a clothesline or taken off, banner hung on a parasol | Wool |
| String lights or clothesline hung up | Lead tied to a fence |
| String lights switched | Lever |
| Lantern hung up or taken down | Lantern |
| Rain drum placed or broken | Copper |
| Brellasmith at work | Shepherd |
| Stand placed, broken or walked on | Stone |

Any other new sound needs an entry in `sounds.json` and a small
code change, so ask a programmer to help. Good ones to add first: an umbrella opening, and rain tapping on cloth.
