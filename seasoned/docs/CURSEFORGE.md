# CurseForge listing

CurseForge project 1903592 (created Dec 25, 2026; approved and public). Newest file: 0.1.0+26.4, beta. Uploading another file waits for the owner.

Name: Seasoned. Slug: `seasoned`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/seasoned>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Food, and Utility & QoL (check the names on the form).

File: `seasoned-0.1.0+26.4.jar`. The "Publish to CurseForge" workflow builds it from `main` (84e1ccc or later, which has the Dec 22 fixes), runs the tests and uploads it. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icons.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch under `runs/51166581055/seasoned/screenshots/`): `0000_cookers`, `0001_master-cod-tooltip`, `0002_plain-cod-tooltip`.

## Summary

Campfires and smokers get better the more you cook in them, like a cast iron pan: faster cooking and more filling food.

## Description

A cooker you use every day should feel like yours. In Seasoned, every campfire, soul campfire and smoker remembers what you cook in it.

### Seasoning

Each cooker keeps a score for four food groups: meat, fish, vegetables and everything else. Every item it finishes adds to that group and lets the others slip a little, so a smoker you only use for fish becomes a great fish smoker.

| Tier | Reached at | Cook time | Saturation |
|---|---|---|---|
| Lightly seasoned | 16 | 90% | +10% |
| Well seasoned | 64 | 80% | +20% |
| Master seasoned | 128 | 70% | +30% |

Nutrition never changes, only saturation. Seasoned food says so in its tooltip and stacks with food of the same tier.

### Look after it

- Rain on a lit campfire washes a little seasoning off every few seconds. Smokers have a roof and keep theirs.
- Breaking the block loses its seasoning, silk touch included, so a master smoker is worth protecting.
- A comparator next to a campfire reads 0 to 3 for its best tier, and 0 while `seasoned:seasoning` is off. Smokers keep vanilla's comparator reading.
- A smoker never jams: if its output already holds the same food at another tier, the new food joins that stack.

### Game rules

- `seasoned:seasoning` (on) turns the whole mod off.
- `seasoned:rain_strips_campfires` (on) turns the rain rule off.

Food groups are item tags (`seasoned:seasons/meat`, `fish`, `vegetable`), so packs can sort modded food.

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- Furnaces, blast furnaces, fuel, recipes and XP are unchanged.
- Tested alongside Lithium and Jade. Seasoned turns off Lithium's sleeping-campfire option so rain still reaches idle campfires.
- No new textures or sounds: everything you see and hear is vanilla's.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
