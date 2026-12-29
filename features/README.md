# Features

One row per mod. Each check is run from the repo root and boots a headless GameTest server; what a feature looks and sounds like needs a game client.

| Feature | Check | Expect |
|---|---|---|
| Patina & Chime: copper hoppers age, wax and scrape | `make -C patina-and-chime check` | `All 171 required tests passed`, `BUILD SUCCESSFUL` |
| Living Root Bridges: mangrove roots grow along bamboo into bridges | `make -C living-root-bridges check` | `All 15 required tests passed` |
| Seasoned: campfires and smokers learn what they cook | `make -C seasoned check` | `All 15 required tests passed` |
| Speaking Tubes: copper tubes carry vibrations and sound | `make -C speaking-tubes check` | `All 24 required tests passed` |
| Sunfast: wool and carpet fade in the sun and can be waxed | `make -C sunfast check` | `All 23 required tests passed` |
| Wood Wide Web: trees linked by mushrooms share growth | `make -C wood-wide-web check` | `All 12 required tests passed` |
| Earworms: villagers learn and hum note block tunes | `make -C earworms check` | `All 11 required tests passed` |
