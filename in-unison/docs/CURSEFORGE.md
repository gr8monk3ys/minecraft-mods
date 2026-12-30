# CurseForge listing

CurseForge project 1920504 (created Dec 30, 2026; status New, no file yet, not visible to others). Uploading the file waits for the owner.

Name: In Unison. Slug: `in-unison`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/in-unison>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Miscellaneous and Redstone.

File: `in-unison-0.1.0+26.4.jar`. The "Publish to CurseForge" workflow builds it from `main`, runs the tests and uploads it. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icon.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch): `flash`, `between-flashes`.

## Summary

Firefly bushes near each other fall into step over a few nights, until the whole bank flashes as one and pulses redstone with every flash.

## Description

In a few places in the world, thousands of fireflies flash at the same moment. Plant firefly bushes near each other and yours will learn to.

### How it works

- At night every firefly bush flashes once every four seconds. At first each keeps its own time.
- Bushes within 8 blocks see each other, and every night they move closer to the same beat. After about five nights the whole bank flashes as one.
- A bush that joins later is out of step until it has learned the beat.
- Wild bushes do it too, so an old swamp can already be in step a few nights after you arrive.

### Redstone

- A bush that is in step with every bush it sees gives a short pulse with each flash. The more bushes in step around it, the stronger the pulse, up to 15.
- So a settled bank is a slow, steady clock that only runs at night.

### Game rule

- `inunison:flashing` (on) turns it all off.

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- The bushes stay vanilla blocks. If you take the mod out, nothing in your world changes but the flashing.
- Bushes only flash and learn within 64 blocks of a player.
- Tested alongside Lithium, C2ME and Jade.
- No new sounds.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
