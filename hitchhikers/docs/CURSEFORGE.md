# CurseForge listing

CurseForge project 1920502 (created Dec 30, 2026; status New, no file yet, not visible to others). Uploading the file waits for the owner.

Name: Hitchhikers. Slug: `hitchhikers`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/hitchhikers>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Miscellaneous, Technology > Farming and World Gen > Mobs.

File: `hitchhikers-0.1.0+26.4.jar`. The "Publish to CurseForge" workflow builds it from `main`, runs the tests and uploads it. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icon.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch): `path-in-flower`.

## Summary

Flower and grass seeds cling to sheep, cows and other furry animals that walk through them, then drop and come up along the paths they take.

## Description

Walk a dog through long grass and you'll be picking seeds out of its coat all evening. Plenty of real plants travel that way. Now Minecraft's do too.

### How it works

- An animal that walks through flowers, ferns or grass may get a seed in its coat. A woolly sheep holds four, most other animals two, a shorn sheep one. Pigs and chickens have nothing for a seed to hold on to.
- As it walks on, the seeds fall. Five to ten minutes later each comes up as the plant it came from.
- So the paths animals take slowly come into flower. Lead a sheep home through a meadow and it brings some of the meadow with it.
- Animals only wander while someone is near them, so it happens around the places you spend time.
- **Brush** an animal to comb the seeds out as flowers you can plant.

### It stays tidy

- A seed only grows where there are fewer than 12 plants close by, so nothing gets buried in flowers.
- Farmland and paths never take one.

### Game rules

- `hitchhikers:seeds` (on) turns it off.
- `hitchhikers:plants_per_area` (12) is how many plants may stand within 8 blocks before no more seeds take.

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- If you take the mod out, every plant that has come up stays.
- Tested alongside Lithium, C2ME and Jade.
- No new textures or sounds.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
