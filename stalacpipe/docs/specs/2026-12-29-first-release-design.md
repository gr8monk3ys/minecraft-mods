# Stalacpipe 0.1.0: design

Source: "New mod ideas, round two" (Dec 28, 2026), second on the list. Minecraft 26.4, Fabric. Numbers marked *tune* wait
on the owner's playtest. Prior-art check on Dec 28 and again on Dec 29, 2026: mods add dripstone note block sounds and
cave sounds, none lets a stalactite be tuned and played.

The idea comes from the Great Stalacpipe Organ in Luray Caverns, Virginia, built by Leland Sprinkle in the 1950s from
stalactites he ground down until each rang true.

## Rules

1. **Stones.** A hanging column of pointed dripstone, sulfur spike or icicle is one stone. Its length counts, from the
   block that holds the ceiling to the tip.
2. **Tuning.** Use a flint on a hanging stone to tune it. Its length picks a group of three neighbouring notes, longer
   for lower (1 block is notes 21 to 23, 8 or more is 0 to 2). The first use takes the lowest of the three, each later
   one goes a semitone up, and the third goes back. So 8 lengths and 3 shaves give 24 notes, two octaves less one.
3. **Ringing by hand.** An empty hand or a hit rings a tuned stone: a xylophone, or a bell for an icicle, with a note
   block's coloured note.
4. **Ringing from afar.** An arrow, snowball or any other projectile that hits one rings it too. Ringing is the same
   signal to a sculk sensor as a note block.
5. **Water plays it.** A tuned stone with water above its ceiling block drips by itself, and the drop rings on the
   stalagmite below it (up to 16 blocks down), after the time it takes to fall. Each stone
   lets one drop go in every 160 ticks (*tune*), never twice at the same moment, so a cave neither repeats itself nor falls
   silent. Icicles, and stones of 11 blocks or more, never drip.
6. **Tuned stones keep.** Tuning is saved with the chunk. A tuned stone stops growing, or it would slide out of tune.
   Break it and the tuning is gone.
7. **Game rules** `stalacpipe:drips` (on) and `stalacpipe:drip_interval` (160 ticks).

## Choices made for 0.1

- Only tuned stones ring. An untouched cave sounds as it always has.
- The tuning lives in the chunk, not in new blocks, so the stones stay vanilla: take the mod out and nothing is missing.
- Vanilla's own note block sounds and particles: no new sounds or textures.

## Tests

- Unit: every length and shave gives its own note; the pitch and the fall time match vanilla's formulas.
- GameTests: untuned stones stay silent; tuning, shaving and going back round; hand and arrow; drips land after the
  fall and only with water; icicles ring like a bell and never drip; a tuned stone doesn't grow; breaking forgets; the
  game rules.
- Client test: five stones over their stalagmites, playing; strings resolve.
- Compat: Lithium, C2ME and Jade loaded.
