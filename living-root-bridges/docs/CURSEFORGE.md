# CurseForge listing

CurseForge project 1920472 (created Dec 30, 2026; status New, no file yet, not visible to others). Uploading the file waits for the owner.

Name: Living Root Bridges. Slug: `living-root-bridges`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/living-root-bridges>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Miscellaneous.

File: `living-root-bridges-0.1.0+26.4.jar`. The "Publish to CurseForge" workflow builds it from `main`, runs the tests and uploads it. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icon.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch): `bridge`, `from-below`, `ages`.

## Summary

Lay bamboo out from a mangrove and its roots grow along it into a living bridge, one that thickens with age and mends itself for as long as the tree stands.

## Description

In Meghalaya in India, people lead the roots of living trees across rivers. The bridges take years to grow and get stronger with age. This mod lets you grow one.

### Growing a bridge

1. Find a mangrove with its roots showing, or plant one on your side of the gap.
2. Lay blocks of bamboo on their side, end to end, from the roots across open air or water.
3. Wait. The roots take the bamboo one block at a time, about eleven minutes each: they creep over it, knit together, and only then reach for the next. Ten blocks take around two hours of play, or half that with a mangrove at each end. Bone meal hurries it along.

### What a living root does

- **Three ages.** Thin roots hold a cat, a wolf or a chicken, but people fall through. Knitted and thick roots hold everyone.
- **It mends.** A break of up to 4 blocks closes by itself. A longer one needs new bamboo.
- **It needs its tree.** Cut the mangrove down, or strip its leaves, and the bridge stays up but stops growing and mending.
- **Posts and hangers.** An upright block of bamboo above or below a living root is taken too, so you can grow railings and arches.
- **Bone meal** speeds up one step at a time.
- Thick roots drop mangrove roots. Silk Touch takes the living root itself.

Bamboo floors on solid ground and stripped bamboo are never touched, so your bamboo house is safe.

### Game rule

- `rootbridges:growth_speed` (100, in percent). 0 stops all growth, 1000 is ten times as fast.

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- If you take the mod out, living roots disappear and the bamboo the roots grew over doesn't come back.
- Tested alongside Lithium, Sodium and Jade.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
