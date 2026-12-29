# Fresh Pour 0.1.0: design

Source: "New mod ideas, round two" (Dec 28, 2026), third on the list. Minecraft 26.4, Fabric. Numbers marked *tune* wait
on the owner's playtest. Prior-art check on Dec 28 and again on Dec 29, 2026: footprint mods draw prints that fade after
a while, on any soft ground; none sets prints for good in concrete that is still wet.

## Rules

1. **Wet.** Concrete powder that water has just turned into concrete is wet for 60 seconds, however it met the water:
   placed beside it, reached by it or dropped into it. A glint shows on it now and then. Wetness isn't saved: concrete
   that was wet when the world closed has dried when it opens.
2. **Prints.** Whoever walks on wet concrete leaves a print, pointing the way they were going. Sneaking leaves none.
3. **Whose.** Boots for people and anything two-legged like them, paws for cats, wolves, foxes and their like, hooves
   for farm animals and horses, claws for birds. Entity type tags decide, so a pack can add others.
4. **A handprint.** Press an empty hand on wet concrete.
5. **For good.** Once there, prints stay. They lie on the concrete as a layer with no thickness, up to one of each kind
   on a block, crossing each other. Building over them, breaking the concrete or hitting the prints removes them.
6. **Any colour.** Prints are a soft shadow and a pale edge, so they show on all sixteen colours.
7. **Game rule** `freshpour:wet_seconds` (60, 0 to 3600). 0 turns it off.

## Choices made for 0.1

- A layer block over vanilla concrete rather than new concrete blocks: builders keep their concrete, and taking the mod
  out leaves clean floors.
- One print of each kind on a block. A crowd makes a pattern and not a smear.
- `#freshpour:takes_prints` holds every concrete, so other mods' concretes that use the common tag work too.

## Tests

- Unit: headings turn and mirror with a structure.
- GameTests: the three ways of getting wet; drying; boots, paws, hooves and claws from the real animals; a real chicken
  walking across; sneaking; the handprint; crossing prints; prints go with their block; the game rule.
- Client test: every kind of print on every colour; strings resolve.
- Compat: Lithium, Sodium and Jade loaded.
