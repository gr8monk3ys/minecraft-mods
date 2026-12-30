# CurseForge listing

CurseForge project 1903602 (created Dec 25, 2026; approved and public). Newest file: 0.1.0+26.4, beta. Uploading another file waits for the owner.

Name: Earworms. Slug: `earworms`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/earworms>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Mobs, and Miscellaneous (check the names on the form).

File: `earworms-0.1.0+26.4.jar`. The "Publish to CurseForge" workflow builds it from `main` (84e1ccc or later, which has the Dec 22 fixes), runs the tests and uploads it. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icons.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch under `runs/51166581055/earworms/screenshots/`): `0000_humming`.

## Summary

Play a tune on note blocks near villagers three times and they learn it, hum it and spread it, and a wandering trader can carry it to the next village.

## Description

Your village should know your song. In Earworms, villagers listen.

### Learning a tune

- Villagers and wandering traders within 16 blocks hear any note block you play, by hand or by redstone.
- Notes become a tune; a second of silence ends it. A tune is 3 to 16 notes.
- Hear the same tune three times and a villager learns it. A villager knows up to 4 tunes and forgets the oldest.

### Humming and spreading

- A villager who knows a tune hums it now and then, in its own voice and pitched note by note, with note particles over its head.
- Villagers and wandering traders within 8 blocks of a hum count it as hearing the tune, so a tune spreads through a village on its own.
- A wandering trader who learns your tune hums it in the next village it visits.

### Your reward

The writer of a tune is whoever hit the note blocks, even with a friend standing closer; for a tune played by redstone it is the nearest player. A villager who knows a tune you wrote gives you 10% off its trades, at least one item off and never free. It stacks with reputation and Hero of the Village. Villagers keep their tunes through being zombified and cured.

### Game rules

- `earworms:learning` (on): villagers listen and learn. Tunes they already know stay.
- `earworms:discount_percent` (10, at most 25).
- `earworms:hum_cooldown` (1200 ticks, about a minute; a random half of it again is added each time).

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- Mob-head instruments on note blocks don't count as notes.
- Tested alongside Lithium and Jade.
- No new textures or sounds: the hums use each villager's own voice.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
