# Wood Wide Web 0.1.0: design

Source: section 2 of the build and release plan (Dec 11, 2026), "Wood Wide Web (mushroom network)". Minecraft 26.4,
Fabric. Numbers marked *tune* wait on the owner's tree-farm playtest. Prior-art check on Dec 13, 2026: no mod on
Modrinth or CurseForge links trees through mushrooms or shares growth between them.

## Rules

1. **A tree.** Starting from a log, the mod follows touching logs (`#minecraft:logs`, including diagonals) up to 256 of
   them. It is a tree if at least 3 logs were found and leaves (`#minecraft:leaves`) touch at least one of them, so a
   player's log pillar without leaves is not a tree.
2. **A networked tree.** A tree whose bottom log (a log standing on natural soil, `#minecraft:substrate_overworld`: dirt, grass, podzol, moss, mud) has a brown or red mushroom on
   the ground beside it, on any of its four sides.
3. **Links.** Two networked trees link when their bottom logs are within the link radius of each other (game rule
   `woodwideweb:link_radius`, 12): horizontal straight-line distance at most the radius, and at most 6 blocks apart in
   height. Linked trees form one network, followed link by link up to 32 trees. A sapling is linked when a networked
   tree is within the radius of it.
4. **Faster saplings.** A linked sapling gets an extra growth chance on each random tick in enough light, on top of
   vanilla's own 1 in 7: another 1 in 7, so it grows about twice as fast (*tune*).
5. **Mother trees.** A networked tree with a 2x2 trunk, or 20 logs or more, is a mother tree. A sapling linked to one
   gets more: the extra chance is raised by `woodwideweb:mother_tree_bonus` percent (100, so about three times vanilla
   speed). Fell the tree below 20 logs, or break its mushroom, and the bonus goes, because links are worked out from
   the blocks each time and never stored.
6. **Shared bone meal.** When bone meal makes a linked sapling grow, every other sapling linked to the same network
   gets a 1 in 4 chance of a growth step too (*tune*).
7. **Seeing it.** Using a brush on a networked tree's bottom log or its mushroom shows threads: a pale cream line of vanilla
   dust particles from that tree to each tree and sapling it links to. Nothing changes in the world.
8. **Game rule** `woodwideweb:network` (on) turns rules 4 to 7 off.

## Choices made for 0.1

- Links are recomputed from the blocks when a sapling ticks, is bone-mealed or a root is brushed, instead of a saved
  graph. Saplings tick rarely (about once every 1,400 game ticks each), so this is cheap and can't go stale, and it
  needs no saved data. Searches stay inside loaded chunks.
- Vanilla particles only: no new textures, sounds or advancement, so nothing to draw.
- Dynamic Trees replaces vanilla saplings and trees; the store page will say it isn't supported.

## Tests

- Unit: tree shapes (a pillar without leaves, a small oak, a 2x2 trunk, 20 logs), reach at 12 and 13, the network
  following links, the growth chances.
- GameTests: two networked trees 12 apart link and 13 apart don't; a pillar without leaves isn't a tree; a sapling
  near a networked tree gets the extra chance and one near a mother tree gets more; breaking the mushroom or felling
  the mother tree takes it away; bone meal shares to a linked sapling; brushing makes particles and changes nothing;
  the game rule turns it off.
- Client test: threads drawn between two trees and a sapling; strings resolve.
- Compat: Lithium, C2ME and Jade loaded.
