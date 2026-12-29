# Weatherwise 0.1.0: design

Source: "New mod ideas, round two" (Dec 28, 2026), fifth on the list. Minecraft 26.4, Fabric. Numbers marked *tune* wait
on the owner's playtest. Prior-art check on Dec 28 and again on Dec 29, 2026: forecasts exist as screens, items and
detector blocks, and one weather mod colours the clouds before its own storms; none gives vanilla's rain the old signs.

## Rules

1. **What the sky knows.** Vanilla already keeps a countdown to the next rain. The signs read it and change nothing. More
   than 26,000 ticks away (a day and a bit) is fair; 14,000 or less is rain coming; in between there is no sign. While it
   rains, and in worlds whose weather never changes, there are none either.
2. **Red sky.** A red evening means at least a day of fair weather. A red morning means rain before night. Red lies over
   the biome's own sunset colour, and other evenings look as they always have.
3. **The ring.** At night a pale ring round the moon means rain within half a day or so.
4. **Bees.** Two minutes before rain, bees fly home and stay in, as they do once it falls.
5. **Frogs.** In those two minutes frogs near a player croak far more than usual.
6. **Game rule** `weatherwise:signs` (on).

## Choices made for 0.1

- No forecast screen and no item. Looking up is the whole mod.
- The signs never lie. A player who learns them can plan by them, and `/weather` and beds still work as before.
- The sky is drawn on each player's own game. Players without the mod can still join the server, and see the bees and
  hear the frogs.

## Tests

- Unit: the bands, the countdown from vanilla's counters, the last two minutes.
- GameTests: rain falls on the very tick the signs promised; a bee in the open goes home before it; the game rule.
- Client test: the same evening, morning and night with and without their signs; strings resolve.
- Compat: Sodium, Iris and Lithium loaded.
