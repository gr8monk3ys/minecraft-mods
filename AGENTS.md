# Minecraft mods

One repo for all of gr8monk3ys's Fabric mods. Each mod lives in its own folder as a separate Gradle build, with design specs in `docs/specs/`, changelog and version:

- `in-unison/`: firefly bushes fall into step and flash as one, Minecraft 26.4.
- `patina-and-chime/`: copper and amethyst, Minecraft 26.2.
- `living-root-bridges/`: mangrove roots grow along bamboo into a bridge that mends itself, Minecraft 26.4.
- `seasoned/`: campfires and smokers that improve with use, Minecraft 26.4.
- `stalacpipe/`: stalactites tuned with a flint and played by hand, arrow or dripping water, Minecraft 26.4.
- `speaking-tubes/`: copper tubes that carry vibrations and sound, Minecraft 26.4.
- `fresh-pour/`: footprints and paw prints left for good in wet concrete, Minecraft 26.4.
- `sunfast/`: wool and carpet that fade in the sun, and moss that grows north, Minecraft 26.4.
- `runoff/`: rain draws green and rust streaks down walls under copper and iron, Minecraft 26.4.
- `wood-wide-web/`: trees linked by mushrooms at their roots share growth, Minecraft 26.4.
- `weatherwise/`: red skies, a ring round the moon, bees and frogs tell what weather is coming, Minecraft 26.4.
- `earworms/`: villagers learn, hum and spread tunes played on note blocks, Minecraft 26.4.
- `hitchhikers/`: seeds cling to animals' coats and come up along their paths, Minecraft 26.4.

Work inside one mod's folder at a time and read its `AGENTS.md` first, where it has one. Run Gradle from that folder, never from the repo root. `make check` at the root runs the repo-wide checks and then every mod's `make check`.

## How we work

- **Corrections become checks:** a mistake corrected twice becomes a lint,
  type or test whose error names the fix; delete the prose once it lands.
  `scripts/agent_ratchet.py` fails any new suppression or uncited TODO.
- Simplest correct fix at the root cause, not the smallest diff. Later agents
  copy band-aids.

## CI

`.github/workflows/build.yml` builds and tests every mod in a matrix. Logs, test reports and client screenshots for each push or manual run are pushed to `runs/<run id>/<mod>/` on the `ci-output` branch, so a session that can't download Actions artifacts can read them with `git fetch origin ci-output`.

## Rules for every mod

- All art is original: never copy or recolour Mojang's pixels.
- Never commit or publish Minecraft's code, decompiled or not: this repo is public and the code is Mojang's. Read it in your own checkout with `./gradlew genSources`.
- Mojang's mappings are used directly. Minecraft 26.x is not obfuscated, so there is no remapping.
- Never run `./gradlew --stop`: it stops every daemon on the machine, including other sessions' builds.
- Nothing is uploaded to Modrinth or CurseForge, and no GitHub release is published, without the owner's yes.
