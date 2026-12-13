# Minecraft mods

One repo for all of gr8monk3ys's Fabric mods. Each mod lives in its own folder as a separate Gradle build, with its own `CLAUDE.md`, design specs in `docs/specs/`, changelog and version:

- `patina-and-chime/`: copper and amethyst, Minecraft 26.2.
- `seasoned/`: campfires and smokers that improve with use, Minecraft 26.4.
- `speaking-tubes/`: copper tubes that carry vibrations and sound, Minecraft 26.4.
- `sunfast/`: wool and carpet that fade in the sun, and moss that grows north, Minecraft 26.4.
- `wood-wide-web/`: trees linked by mushrooms at their roots share growth, Minecraft 26.4.
- `earworms/`: villagers learn, hum and spread tunes played on note blocks, Minecraft 26.4.

Work inside one mod's folder at a time and read its `CLAUDE.md` first. Run Gradle from that folder, never from the repo root.

## CI

`.github/workflows/build.yml` builds and tests every mod in a matrix. Logs, test reports and client screenshots for each run are pushed to `runs/<run id>/<mod>/` on the `ci-output` branch, so a session that can't download Actions artifacts can read them with `git fetch origin ci-output`. A commit whose message contains `[dump-sources:<mod folder>]` also copies the decompiled Minecraft classes that mod touches to `sources/<mod>/` on that branch.

## Rules for every mod

- All art is original: never copy or recolour Mojang's pixels.
- Audio reuses vanilla sounds by id, so no audio files ship.
- Mojang's mappings are used directly. Minecraft 26.x is not obfuscated, so there is no remapping.
- Never run `./gradlew --stop`: it stops every daemon on the machine, including other sessions' builds.
- Nothing is uploaded to Modrinth or CurseForge, and no GitHub release is published, without the owner's yes.
