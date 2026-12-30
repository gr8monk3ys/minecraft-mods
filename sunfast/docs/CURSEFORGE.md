# CurseForge listing

CurseForge project 1903597 (created Dec 25, 2026; approved and public). Newest file: 0.1.1+26.4, beta. Uploading another file waits for the owner.

Name: Sunfast. Slug: `sunfast`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/sunfast>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Cosmetic, and World Generation (check the names on the form). Note on the page that the moss changes need new chunks.

File: `sunfast-0.1.0+26.4.jar`. The "Publish to CurseForge" workflow builds it from `main` (84e1ccc or later, which has the Dec 22 fixes), runs the tests and uploads it. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icons.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch under `runs/51166581055/sunfast/screenshots/`): `0000_wool-and-carpet`, `0001_trunk-moss`.

## Summary

Dyed wool and carpet fade in the sun into a soft pastel palette, honeycomb locks the colour, and moss grows on the north side of trees.

## Description

Leave a red awning out in the sun and over a few in-game weeks it turns pink. Sunfast makes the world show time and direction.

### Fading

- Each of the 16 dyed wools and carpets has three faded stages: faded, bleached and pale. Each is a real block you can mine, so you get a renewable pastel palette for building.
- A block fades only while it can see the sky on a clear day: indoors, under a roof, at night and in rain nothing changes. A stage takes about 2.5 in-game days of sunlight.
- Honeycomb waxes wool or carpet so it never fades. An axe scrapes the wax off.
- Dye of the block's own colour brings a faded block back to full colour.
- 2 faded wool make 3 faded carpet of the same stage, as vanilla.
- Faded and waxed blocks have their own Sunfast creative tab.

### North-side moss

- Trunk moss, a thin moss that grows on the sides of logs, appears in forests and taigas, mostly on north faces.
- Vines and glow lichen favour north faces too.
- In cold biomes, snow on south-facing slopes melts a layer now and then on clear days, while north-facing snow stays.

So the land shows you which way is north. These world generation changes only appear in chunks generated after you add the mod.

### Game rules

- `sunfast:fading` (on) and `sunfast:fade_speed` (100, in percent).
- `sunfast:north_moss` (on).

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- Adding it to a world you already play in: wool and carpet that stands in the sun starts to fade. Wax what should keep its colour, or turn `sunfast:fading` off.
- Taking it out again removes faded and waxed wool and carpet, and trunk moss, from the world, so keep a backup.
- Banners, beds and wool stairs don't fade yet.
- Tested alongside Sodium, Iris, Lithium, C2ME and Jade.
- The faded textures and trunk moss are drawn by scripts in the source repo, not copied from Minecraft. Waxed fresh wool uses vanilla's own texture.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
