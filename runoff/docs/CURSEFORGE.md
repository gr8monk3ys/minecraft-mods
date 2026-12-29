# CurseForge listing

No CurseForge project yet. Creating one and uploading the file each wait for the owner.

Name: Runoff. Slug: `runoff`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/runoff>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Cosmetic, and Miscellaneous if a second fits (check the names on the form).

File: `runoff-0.1.0+26.4.jar`. The "Publish to CurseForge" workflow builds it from `main`, runs the tests and uploads it. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icon.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch): `house-front`, `rust-close-up`.

## Summary

Rain washes green streaks down the walls under old copper and rust under iron, so a building slowly shows its age.

## Description

Look at an old stone building with a copper roof and you will see it: pale green running down the walls. Under an iron grille there's rust. In Runoff, rain does the same to yours.

### How it works

- Rain that lands on a wall runs down it. The first metal it meets, up to 12 blocks down, starts to bleed.
- **Copper** that is exposed, weathered or oxidized leaves green. **Iron** blocks, bars, doors, trapdoors, chains, hoppers and anvils leave rust.
- Streaks grow a block at a time, 2 to 5 blocks down, with a ragged edge that is different on every wall.
- They are half see-through, so brick, planks and concrete show under them.

### Staying clean

- **Wax the copper** and it never bleeds.
- **Brush** a streak and it's gone, until the next rain if the metal is still there.
- **Turn it off** with a game rule for each metal.
- Streaks never get in the way: build straight over them.

### Game rules

- `runoff:copper_streaks` (on) and `runoff:rust_streaks` (on). Off stops new streaks. Old ones stay until you brush them.

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- If you take the mod out, the streaks go and your walls stay.
- Tested alongside Lithium, Sodium and Jade.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
