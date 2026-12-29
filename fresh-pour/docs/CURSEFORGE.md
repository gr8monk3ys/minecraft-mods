# CurseForge listing

No CurseForge project yet. Creating one and uploading the file each wait for the owner.

Name: Fresh Pour. Slug: `fresh-pour`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/fresh-pour>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Cosmetic, and Miscellaneous if a second fits (check the names on the form).

File: `fresh-pour-0.1.0+26.4.jar`. The "Publish to CurseForge" workflow builds it from `main`, runs the tests and uploads it. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icon.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch): `all-prints`, `close-up`.

## Summary

Concrete stays wet for a minute after it sets. Walk on it and your boots leave prints for good, and so do paws, hooves and claws.

## Description

Every town has a slab of pavement with a dog's paw prints in it. In Fresh Pour, concrete powder that has just met water stays wet for a minute, and whatever crosses it leaves a mark that never fades.

### Making prints

- **Walk across.** Your boots leave prints that point the way you went. Villagers and other two-legged mobs leave boots too.
- **Animals.** Cats, wolves and foxes leave paws. Cows, sheep, pigs and horses leave hooves. Chickens leave claws.
- **Your hand.** Press an empty hand on wet concrete for a handprint.
- **Sneak** to cross without leaving a mark.

A block holds one print of each kind, so trails can cross. The prints show on all sixteen colours. Hit them to rub them out, or build over them.

### Game rule

- `freshpour:wet_seconds` (60) is how long concrete stays wet. 0 turns prints off.

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- Concrete itself is still vanilla concrete. If you take the mod out, the prints go and clean floors stay.
- Concrete that is wet when you close the world has dried when you open it.
- Tested alongside Lithium, Sodium and Jade.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
