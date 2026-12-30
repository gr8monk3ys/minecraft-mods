# Minecraft mods

Thirteen Vanilla+ mods for Fabric. Each one does a single thing, most of them borrowed from the real world: fireflies flash together, moss prefers the north side of a tree, forests share food through fungus. The mods teach Minecraft to do it too.

![Six in-game screenshots: copper hoppers at every age, prints in sixteen colours of concrete, wool and carpet faded by the sun, a bridge of mangrove roots over water, firefly bushes lit around a pond at night, and walls streaked green and rust](docs/six-mods-in-game.webp)

*Patina & Chime, Fresh Pour, Sunfast. Living Root Bridges, In Unison, Runoff. Taken by the client tests, which is why the scenery is so plain.*

## Out now

The betas are for Minecraft 26.4, and each is on CurseForge. Their numbers may still change after more play.

| | Mod | What it does | Get it |
|---|---|---|---|
| <img src="patina-and-chime/src/main/resources/assets/patinachime/icon.png" width="64" alt="Patina & Chime icon"> | **[Patina & Chime](patina-and-chime/README.md)** | Copper hoppers change job as they age. Amethyst hears: crystals grow to music and shatter on a high note. | 0.2.1 for 26.2, on [GitHub releases](https://github.com/gr8monk3ys/minecraft-mods/releases) |
| <img src="seasoned/docs/store/avatar.png" width="64" alt="Seasoned icon"> | **[Seasoned](seasoned/README.md)** | Campfires and smokers get better the more you cook in them, like a cast iron pan. | [0.1.0 beta](https://www.curseforge.com/minecraft/mc-mods/seasoned) |
| <img src="sunfast/docs/store/avatar.png" width="64" alt="Sunfast icon"> | **[Sunfast](sunfast/README.md)** | Dyed wool and carpet fade in the sun, and honeycomb locks the colour. Moss grows on the north side of trees. | [0.1.1 beta](https://www.curseforge.com/minecraft/mc-mods/sunfast) |
| <img src="speaking-tubes/docs/store/avatar.png" width="64" alt="Speaking Tubes icon"> | **[Speaking Tubes](speaking-tubes/README.md)** | Copper tubes carry sounds and vibrations from one end to the other. Patina shortens the range. | [0.1.1 beta](https://www.curseforge.com/minecraft/mc-mods/speaking-tubes) |
| <img src="wood-wide-web/docs/store/avatar.png" width="64" alt="Wood Wide Web icon"> | **[Wood Wide Web](wood-wide-web/README.md)** | A mushroom at a tree's roots links it to the trees around it. Linked saplings grow faster and share bone meal. | [0.1.0 beta](https://www.curseforge.com/minecraft/mc-mods/wood-wide-web) |
| <img src="earworms/docs/store/avatar.png" width="64" alt="Earworms icon"> | **[Earworms](earworms/README.md)** | Play a tune on note blocks near villagers three times and they learn it, hum it and pass it on. | [0.1.0 beta](https://www.curseforge.com/minecraft/mc-mods/earworms) |

## Built and tested, not released

All for Minecraft 26.4. To try one, build it from source.

| | Mod | What it does |
|---|---|---|
| <img src="in-unison/docs/store/avatar.png" width="64" alt="In Unison icon"> | **[In Unison](in-unison/README.md)** | Firefly bushes near each other fall into step over a few nights, until the whole bank flashes as one. |
| <img src="living-root-bridges/docs/store/avatar.png" width="64" alt="Living Root Bridges icon"> | **[Living Root Bridges](living-root-bridges/README.md)** | Lay bamboo from a mangrove across a gap and its roots grow along it into a bridge that mends itself. |
| <img src="stalacpipe/docs/store/avatar.png" width="64" alt="Stalacpipe icon"> | **[Stalacpipe](stalacpipe/README.md)** | Tune hanging dripstone with a flint and play it by hand, with an arrow, or with dripping water. |
| <img src="fresh-pour/docs/store/avatar.png" width="64" alt="Fresh Pour icon"> | **[Fresh Pour](fresh-pour/README.md)** | Concrete stays wet for a minute, and whoever walks across it leaves prints for good. |
| <img src="runoff/docs/store/avatar.png" width="64" alt="Runoff icon"> | **[Runoff](runoff/README.md)** | Rain draws green streaks down walls under old copper, and rust under iron. |
| <img src="weatherwise/docs/store/avatar.png" width="64" alt="Weatherwise icon"> | **[Weatherwise](weatherwise/README.md)** | A red dawn or a ring round the moon means rain is coming. The signs are never wrong. |
| <img src="hitchhikers/docs/store/avatar.png" width="64" alt="Hitchhikers icon"> | **[Hitchhikers](hitchhikers/README.md)** | Animals carry seeds off in their coats, and flowers come up along their paths. |

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for the mod's Minecraft version. The game needs Java 25.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the mod's jar in your `mods` folder.

Your client and any server you join both need the mod. Weatherwise is the exception: players without it can still join, and miss only the signs in the sky.

## Build one

Needs JDK 25. Each mod is its own Gradle build, with its own version, changelog and design notes in `docs/specs/`. Work from its folder, never the repo root:

```bash
cd sunfast
./gradlew build runGameTest
```

The jar lands in `build/libs/`. `runGameTest` boots a headless server and plays through the rules. On every push, CI does that for all thirteen, then opens a real client and takes the screenshots, then runs the 26.4 mods again beside popular ones such as Lithium, Sodium and Jade. [`features/README.md`](features/README.md) lists what each check should print, and `make check` at the root runs them all.

New textures are drawn by scripts in this repo. None of Mojang's pixels or code are in it.

## Licence

[MIT](LICENSE). Each mod folder carries its own copy, which ships inside its jar.
