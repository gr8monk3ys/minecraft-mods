# Runoff 0.1.0: design

Source: "New mod ideas, round two" (Dec 28, 2026), fourth on the list. Minecraft 26.4, Fabric. Numbers marked *tune* wait
on the owner's playtest. Prior-art check on Dec 28 and again on Dec 29, 2026: mods weather blocks themselves or add rusty
and stained variants to craft; none draws the stain down the wall under the metal.

## Rules

1. **Rain.** Rain that lands on a wall runs down it. The first metal it meets, up to 12 blocks down, bleeds: exposed,
   weathered and oxidized copper green, iron rust. Fresh and waxed copper, snow and anything under a roof do nothing.
2. **Growing.** Each time, one side of that metal gets a streak below it, or the one it has grows a block longer.
3. **Reach.** A streak ends 2 to 5 blocks down. The same spot always has the same reach, so a wall has a ragged edge that
   doesn't change.
4. **On the wall.** Streaks lie on the wall's face as layers with no thickness, up to four around one block of air. They
   need the wall: take it away and its streak goes. Building in their space just replaces them.
5. **Cleaning.** A brush takes one streak off. If the metal is still there, rain will bring it back.
6. **Game rules** `runoff:copper_streaks` and `runoff:rust_streaks` (both on). Off stops new streaks; old ones stay until
   they are cleaned.

## Choices made for 0.1

- Not every builder wants stains, so there is a switch for each metal, a brush for one streak, and waxing the copper
  for one roof.
- Streaks are half see-through, so they sit on brick, plank or concrete without hiding it.
- It hangs on the rain vanilla already sends to blocks, so it costs nothing in dry weather and little in wet.
- `#runoff:bleeds_green` and `#runoff:bleeds_rust` decide which blocks bleed.

## Tests

- Unit: the reach is always 2 to 5, the same for a spot and spread evenly.
- GameTests: a streak grows to its reach and no further; metal under other blocks; waxed, fresh, snow; tag entries exist;
  the brush; no wall, no streak; building over; the game rules; real rain on real pillars.
- Client test: a house with a copper roof and barred windows; strings resolve.
- Compat: Lithium, Sodium and Jade loaded.
