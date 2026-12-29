# Hitchhikers 0.1.0: design

Source: "New mod ideas, round two" (Dec 28, 2026), sixth on the list. Minecraft 26.4, Fabric. Numbers marked *tune* wait
on the owner's playtest. Prior-art check on Dec 28 and again on Dec 29, 2026: flowers spread by themselves, by wind or by
bees in several mods; none has animals carry the seeds in their coats.

## Rules

1. **Picking up.** An animal walking through a flower, fern or grass may get one of its seeds in its coat, about once in
   six seconds of brushing past (*tune*). A sheep's fleece holds 4, a shorn sheep 1, other coats 2 (cows, wolves, horses,
   goats, foxes and their like). Chickens, pigs and other bare animals carry none.
2. **Dropping.** Walking on, it drops one about every forty seconds, some 30 to 60 blocks on (*tune*).
3. **Coming up.** A seed that falls on grass, dirt, podzol or moss comes up 5 to 10 minutes later as the plant it came
   from. Tall grass and big ferns sow the small kind.
4. **Lost seeds.** Built over or trampled into farmland before then, the seed is lost. Farmland, paths and mud never take
   one, so nobody's field fills with poppies.
5. **Not too many.** A seed only takes where fewer than 12 plants stand or lie within 8 blocks: `hitchhikers:plants_per_area`.
6. **Brushing.** A brush combs every seed out of a coat as the plant's item.
7. **Game rule** `hitchhikers:seeds` (on).

## Choices made for 0.1

- The limit counts what already grows there, so a flower forest gets nothing new and a bare pasture fills in slowly.
- The game itself keeps animals from wandering unless a player is within 32 blocks, so seeds travel where people are.
- Seeds are saved with the animal and with the ground, so nothing is lost when a chunk unloads.
- `#hitchhikers:clings`, `takes_seeds`, `has_fleece` and `has_coat` decide what takes part.

## Tests

- Unit: how much each coat holds.
- GameTests: a real sheep walks through flowers and fills its fleece while one standing still doesn't; shorn, cow and
  chicken; where seeds take; the limit; coming up, on time and as the right plant; built over; brushing; the game rule;
  tag entries exist.
- Client test: a path that has come into flower behind three sheep; strings resolve.
- Compat: Lithium, C2ME and Jade loaded.
