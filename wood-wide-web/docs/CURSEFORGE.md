# CurseForge listing

Draft, not submitted. Nothing is on CurseForge yet: creating the project and uploading the file wait for the owner.

Name: Wood Wide Web. Slug: `wood-wide-web`. Type: Mods. Loader: Fabric. Game version: 26.4. Java: 25. Client and server: both. Release type: Beta (first public version; the numbers marked *tune* in the design wait on a playtest). Licence: MIT. Required dependency: Fabric API 0.169.3 or newer. Source: <https://github.com/gr8monk3ys/minecraft-mods/tree/main/wood-wide-web>. Issues: <https://github.com/gr8monk3ys/minecraft-mods/issues>. Categories: Farming, and World Generation (or Miscellaneous) (check the names on the form).

File: `wood-wide-web-0.1.0+26.4.jar`, built by CI on `main` at 10432a5 (Actions run 49163136656, artifact `jars-wood-wide-web`). Build it again from a `v0.1.0` tag before uploading, and note its sha256 here. Changelog: the 0.1.0 entry in [CHANGELOG.md](../CHANGELOG.md).

Avatar: [store/avatar.png](store/avatar.png) (416x416, drawn by `tools/gen_icons.py`). Gallery, from `./gradlew runClientGameTest` (CI copies on the `ci-output` branch under `runs/49163136656/wood-wide-web/screenshots/`): `0000_threads`.

## Summary

A mushroom at a tree's roots links it to the trees and saplings around it. Linked saplings grow faster, share bone meal and draw strength from big mother trees.

## Description

Real forests share food through fungus at their roots. In Wood Wide Web, a brown or red mushroom beside a tree's bottom log joins it to the network.

### Links

- A tree is at least 3 logs with leaves touching them. A tree with a mushroom on the ground beside its bottom log is networked.
- Networked trees within 12 blocks of each other link, and the links chain on through the forest (up to 32 trees).
- A sapling within 12 blocks of a networked tree is linked.

### What links do

- **Faster saplings.** A linked sapling grows about twice as fast as vanilla.
- **Mother trees.** A networked tree with a 2x2 trunk or 20 logs or more is a mother tree. Saplings linked to one grow about three times as fast. Fell it or break its mushroom and the bonus is gone.
- **Shared bone meal.** When bone meal grows a linked sapling, every other sapling on the same network has a 1 in 4 chance of growing too.
- **See the threads.** Use a brush on a networked tree's bottom log or its mushroom to see pale threads to every tree and sapling it links to. Nothing in the world changes.

### Game rules

- `woodwideweb:network` (on) turns it all off.
- `woodwideweb:link_radius` (12) and `woodwideweb:mother_tree_bonus` (100, in percent).

### Good to know

- Your client and any server you join both need the mod, along with Fabric API.
- Mushrooms are as fussy as ever: they need shade (light 12 or lower) or podzol or mycelium under them. For a lone tree in the open, put a block of podzol or mycelium beside the trunk first.
- Links are worked out from the blocks each time, so nothing is saved and nothing goes stale.
- Mods that replace vanilla trees, like Dynamic Trees, aren't supported.
- Tested alongside Lithium, C2ME and Jade.
- No new textures or sounds: the threads are vanilla particles.

### How it was made

I picked this idea from a list of new mod ideas and set its scope. Claude, an AI coding tool, designed the details, wrote the code and tests, the scripts that draw the icon and any textures, and this page. The screenshots are taken from the game by the automated tests.
