# CurseForge listing

Draft, not submitted. Nothing is on CurseForge yet: creating the project and uploading the file wait for the owner.

Name: Speaking Tubes. Slug: `speaking-tubes`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/speaking-tubes>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Redstone, and Technology (check the names on the form).

File: `speaking-tubes-0.1.0+26.4.jar`, built by CI on `main` at 10432a5 (Actions run 49163136656, artifact `jars-speaking-tubes`). Build it again from a `v0.1.0` tag before uploading, and note its sha256 here. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icons.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch under `runs/49163136656/speaking-tubes/screenshots/`): `0000_tubes`, `0001_mouth-close-up`.

## Summary

Copper tubes carry sounds and vibrations from one end to the other. Patina shortens the range, and wax holds it.

## Description

Run a copper tube from your front door to your workshop and hear the doorbell. Pipe a sculk sensor's vibrations across your base. Speaking Tubes turns copper into a way to move sound.

### Tubes and mouths

Copper tubes connect to each other on all six sides, like pipes. The open ends are mouths. A sound or vibration within 2 blocks of a mouth comes out of every other mouth on the network, sounds at half volume.

3 copper ingots in a row make 6 tubes.

### Copper ages, and so does the tube

| Oldest tube on the path | Longest path | What it carries |
|---|---|---|
| Copper | 64 | Everything |
| Exposed | 48 | Everything |
| Weathered | 32 | Loud things: note blocks, bells, explosions, jukeboxes |
| Oxidized | 24 | Music only: note blocks and jukeboxes |

Wax a tube with honeycomb to stop it aging, and scrape it back a stage with an axe, as with vanilla copper. Anything that isn't a tube, like a wool block, plugs the line.

### Safe by default

- A relayed vibration doesn't carry who made it, so a sculk shrieker can't summon a warden through a tube, and wardens don't get angry at you through one. `speakingtubes:relay_wakes_wardens` (off) changes that.
- Relayed sounds are never relayed again, and sculk clicks and shrieks are ignored, so two sensors on one tube can't set each other off forever.
- `speakingtubes:relay` (on) turns relaying off for the world, for servers with land claims.
- `speakingtubes:max_network_size` (512) caps how many tubes one search visits.

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- A jukebox's disc plays on each player's computer, so a tube carries the jukebox's vibration but not the song.
- Tested alongside Lithium, C2ME, FerriteCore and Jade.
- The tube textures are drawn by scripts in the source repo, not copied from Minecraft. The sounds are vanilla's.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
