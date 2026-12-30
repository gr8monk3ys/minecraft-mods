# CurseForge listing

CurseForge project 1920481 (created Dec 30, 2026; status New, no file yet, not visible to others). Uploading the file waits for the owner.

Name: Stalacpipe. Slug: `stalacpipe`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/stalacpipe>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Miscellaneous and Redstone.

File: `stalacpipe-0.1.0+26.4.jar`. The "Publish to CurseForge" workflow builds it from `main`, runs the tests and uploads it. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icon.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch): `organ`.

## Summary

Tune the stalactites in a cave with a flint and play them by hand, by arrow, or with dripping water. A long stone rings low and a short one rings high.

## Description

Luray Caverns in Virginia has an organ whose pipes are stalactites, each ground down until it rang true. Now your caves can have one.

### Tuning

- Use a flint on hanging pointed dripstone and it rings. Its length sets the note: long stones ring low, short ones high.
- Use the flint again to shave it a semitone higher, and once more after that. The third shave goes back to the start.
- Eight lengths and three shaves give 24 notes, the same two octaves as a note block.

### Playing

- **By hand.** Ring a tuned stone with an empty hand, or hit it.
- **By arrow.** Anything thrown or shot at a stone rings it.
- **By water.** Put water over the block a tuned stone hangs from and a stalagmite under it. Each drop rings as it lands, so a cave can play by itself.
- **Icicles and sulfur spikes** can be tuned too. Icicles ring like small bells.

Stones you haven't tuned stay as quiet as ever, and a tuned stone stops growing, so it stays in tune. Sculk sensors hear a stone as they hear a note block.

### Game rules

- `stalacpipe:drips` (on) lets water play the stones.
- `stalacpipe:drip_interval` (160) is how many ticks each stone takes for one drop.

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- The stones stay vanilla blocks. If you take the mod out, nothing in your world changes but the ringing.
- Tested alongside Lithium, C2ME and Jade.
- No new textures or sounds: the notes are vanilla's.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
