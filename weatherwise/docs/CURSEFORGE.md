# CurseForge listing

CurseForge project 1920499 (created Dec 30, 2026; status New, no file yet, not visible to others). Uploading the file waits for the owner.

Name: Weatherwise. Slug: `weatherwise`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/weatherwise>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Miscellaneous and Cosmetic.

File: `weatherwise-0.1.0+26.4.jar`. The "Publish to CurseForge" workflow builds it from `main`, runs the tests and uploads it. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icon.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch): `sunset-red`, `sunrise-red`, `moon-ring`.

## Summary

Read tomorrow's rain in the sky: a red evening means fair weather, a red dawn or a ring round the moon means rain, and bees fly home just before it falls.

## Description

Sailors and farmers read the weather long before there were forecasts. Minecraft knows when its next rain is due, and in Weatherwise the sky lets you see it.

### The signs

- **A red evening.** At least a day of fair weather is ahead.
- **A red morning.** Rain will come before night.
- **A ring round the moon.** Rain within half a day or so.
- **Bees go home.** Two minutes before rain, bees fly back to the hive and stay in.
- **Frogs.** Just before rain they croak far more than usual.

An ordinary sunset means the sky has nothing to tell you. The signs are never wrong, and there's no screen, item or number to look at.

### Game rule

- `weatherwise:signs` (on) turns every sign off.

### Good to know

- The mod goes on the server, and on each player's game for the signs in the sky. Players without it can still join, and see the bees and hear the frogs.
- It changes nothing about when it rains. Beds and `/weather` work as before.
- In a world where the weather never changes, there are no signs.
- Tested alongside Sodium, Iris and Lithium. A shader pack that draws its own sky may hide the red sky and the ring.
- No new textures or sounds.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
