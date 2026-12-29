# Minecraft mods

Vanilla+ Fabric mods by gr8monk3ys. Each mod is its own Gradle build in its own folder, with its own version, tests and releases.

| Mod | Minecraft | Status |
|---|---|---|
| [In Unison](in-unison/README.md) | 26.4 | In development |
| [Patina & Chime](patina-and-chime/README.md) | 26.2 | 0.2.1 on GitHub releases; CurseForge and Modrinth submissions in review |
| [Living Root Bridges](living-root-bridges/README.md) | 26.4 | In development |
| [Seasoned](seasoned/README.md) | 26.4 | In development |
| [Stalacpipe](stalacpipe/README.md) | 26.4 | In development |
| [Speaking Tubes](speaking-tubes/README.md) | 26.4 | In development |
| [Fresh Pour](fresh-pour/README.md) | 26.4 | In development |
| [Sunfast](sunfast/README.md) | 26.4 | In development |
| [Runoff](runoff/README.md) | 26.4 | In development |
| [Wood Wide Web](wood-wide-web/README.md) | 26.4 | In development |
| [Weatherwise](weatherwise/README.md) | 26.4 | In development |
| [Earworms](earworms/README.md) | 26.4 | In development |
| [Hitchhikers](hitchhikers/README.md) | 26.4 | In development |

## Building

Needs JDK 25. From a mod's folder:

```bash
./gradlew build runGameTest
```

CI builds and tests every mod on each push (`.github/workflows/build.yml`).

## Licence

MIT. Each mod folder carries its own copy of the licence, which ships inside its jar.
