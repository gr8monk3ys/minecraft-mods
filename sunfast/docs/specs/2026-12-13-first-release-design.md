# Sunfast 0.1.0: design

Source: the "Sunfast" and "North-side moss" sections of the build and release plan (Dec 11, 2026). Minecraft 26.4,
Fabric. Numbers marked *tune* wait on the owner's playtest.

## Fading

1. **Stages.** Each of the 16 dyed wool blocks and 16 dyed carpets has three faded stages. Stage 0 is vanilla's own
   block. Every stage is a real block (`sunfast:faded_`, `bleached_` and `pale_<colour>_wool` / `_carpet`), so builders get a
   renewable pastel palette, and mining keeps the stage.
2. **When it fades.** A random tick on dyed wool or carpet (vanilla or a faded stage short of the last) moves it one
   stage on, with a small chance, only when all hold: the block above it can see the sky, it is daytime, and it isn't
   raining or thundering. Indoors, under an awning, at night and in rain nothing changes. The chance is set for about
   2.5 in-game days of daylight per stage (*tune*), scaled by the game rule `sunfast:fade_speed` (percent, 100).
3. **Wax.** Honeycomb on a dyed or faded block waxes it: faded blocks get `waxed=true`; vanilla wool and carpet become
   `sunfast:waxed_<colour>_wool` / `_carpet`, which never fade. An axe scrapes the wax off again. Both match vanilla
   copper's sounds and particles.
4. **Restoring.** Using dye of the block's own colour on a faded block returns it to full colour (vanilla's block, or
   the waxed fresh block if it was waxed), using one dye.
5. **Colours.** The faded colours come from `tools/gen_fade_assets.py`, which works in OKLab: each stage moves toward
   a pale tone and loses chroma, so every colour fades evenly. White yellows slightly instead, like sun-bleached cloth.
   The table is written to `assets/sunfast/fade_palette.json`, which the unit tests check.
6. **Recipes.** 2 faded wool make 3 faded carpet of the same stage and colour, as vanilla.
7. **Creative tab.** Faded and waxed blocks live in their own "Sunfast" tab, not in vanilla's, so they don't crowd it.
8. **Game rules.** `sunfast:fading` (on) and `sunfast:fade_speed` (100).
9. **Art.** The owner's choice per the plan. Until then: one original wool base texture (`tools/gen_fade_assets.py`)
   is tinted into every faded stage when the assets are generated, so no Mojang pixels ship or are recoloured. Waxed
   fresh blocks point at vanilla's own texture for their colour (a reference, no copy).

## North-side moss (module, game rule `sunfast:north_moss`, on)

10. **Trunk moss.** A thin moss that grows on log sides like glow lichen on stone (a multiface block), placed in
    forests by world generation on log faces, mostly north ones. None generates while the rule is off.
11. **Facing bias.** When vines, glow lichen and trunk moss generate, each candidate face is kept with a weight: north 3,
    east and west 1.5, south 1 (*tune*). Trunk moss, there to point north, uses those weights squared. For lichen and
    moss the answer belongs to the face and never changes, because generation tries a spot many times, and spreading
    while generating obeys it too. Vines that come with a jungle or swamp tree, which is most of them, get one
    answer per column so hanging vines have no gaps. Loose vines, which vanilla tries in a fixed order, roll each time. Bone meal spreading is left as vanilla has it.
12. **Snow.** In a cold biome on a clear day, a snow layer on a south-facing slope (solid block to its north, open sky
    to its south) sometimes loses a layer on a random tick. North-facing snow keeps its layers.
13. Generation changes only show in chunks generated after the mod is added; the store page has to say so.

## Deferred to 0.2

Banners and beds (colour lives in block entities), wool stairs and slabs (new in 26.x), recipe-viewer grouping.

## Tests

- Unit: the fade palette has every colour and stage; each stage is lighter than the last (warmer, for white) and no
  more saturated; the facing weights favour north.
- GameTests: wool under open sky fades after enough random ticks; under a slab it doesn't; at night and in rain it
  doesn't; carpet fades too; wax stops every stage; an axe scrapes; matching dye restores and other dye doesn't;
  mining drops the faded stage; the game rules stop fading; generated vines and lichen face north at least 2 to 1;
  south-facing snow melts on a clear day and north-facing snow doesn't; the moss rule restores vanilla behaviour.
- Client test: all 16 colours by 4 stages in sunlight; trunk moss on a log; every model, texture and string resolves.
- Compat: Sodium, Iris, Lithium, C2ME, Continuity and Jade loaded for the game and client tests.
