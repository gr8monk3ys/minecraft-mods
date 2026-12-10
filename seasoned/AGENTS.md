# Seasoned

Fabric mod for Minecraft 26.4 (Java 25). The design is in `docs/specs/`; read it before changing behaviour. The setup is copied from Patina & Chime, in `../patina-and-chime`.

## Layout

- Each feature has its own package under `src/main/java/io/github/gr8monk3ys/seasoned/` and a static `init()` called from `Seasoned`.
- Pure logic with no game classes (scores, tiers) is unit tested in `tests/java/`.
- Client-only code goes in `src/client/`. GameTests go in `src/gametest/`.

## Commands

```bash
./gradlew build
```

```bash
./gradlew runGameTest
```

```bash
ALSOFT_DRIVERS=null xvfb-run --auto-servernum ./gradlew runClientGameTest
```

## CI

CI and its results are described in the repo root `CLAUDE.md`. To dump this mod's Minecraft sources, put `[dump-sources:seasoned]` in a commit message.

## Rules

- All art is original: never copy or recolour Mojang's pixels.
- Audio reuses vanilla sounds by id, so no audio files ship with the mod.
- Mojang's mappings are used directly. Minecraft 26.x is not obfuscated, so there is no remapping.
- Never run `./gradlew --stop`: it stops every daemon on the machine, including other sessions' builds.
