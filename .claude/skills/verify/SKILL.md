---
name: verify
description: Boots a headless Minecraft dedicated server with one of this repo's mods loaded and runs its server GameTests, checking that all required tests pass.
---

# Verify a mod in a running server

Each mod is its own Gradle build in its own folder (`patina-and-chime/`, `seasoned/`, `speaking-tubes/`, `sunfast/`, `wood-wide-web/`, `earworms/`). Run every command below from that folder.

1. Needs a JDK 25 or newer on `PATH` (`java -version`). There is no install
   step: the wrapper fetches Gradle, Minecraft and Fabric on first run (a few
   minutes and network access; later runs take about two minutes).

2. Start the test server, run every GameTest and let it shut down:

   ```bash
   sh ./gradlew runGameTest 2>&1 | grep -E "required tests|BUILD"
   ```

3. Expected:

   ```
   ... (Minecraft) All N required tests passed :)
   BUILD SUCCESSFUL in ...
   ```

   N is the mod's GameTest count (171 for Patina & Chime). It rises when you add a GameTest under `src/gametest/`. A failure
   prints the test name and block position above `BUILD FAILED`; rerun
   without the `grep` to read it.

Nothing to stop: the server exits when the tests finish. Never run
`./gradlew --stop` (it kills other sessions' daemons).

## What this does not cover

Client GameTests (`sh ./gradlew runClientGameTest`) open a game window and need
a display and a sound device. On a headless box CI sets `ALSOFT_DRIVERS=null`, and runs Patina & Chime (26.2)
under `xvfb-run --auto-servernum` and the 26.4 mods without a virtual screen on a software Vulkan driver (see
`.github/workflows/build.yml`). Anything visual (textures, tooltips) needs that run and its
screenshots in `build/run/clientGameTest/screenshots/`.
