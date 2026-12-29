# Living Root Bridges 0.1.0: design

Source: "New mod ideas, round two" (Dec 28, 2026), first on the list. Minecraft 26.4, Fabric. Numbers marked *tune* wait
on the owner's playtest. Prior-art check on Dec 28 and again on Dec 29, 2026 with other words: no mod on Modrinth,
CurseForge or GitHub grows a walkable bridge from a tree's roots.

The idea comes from Meghalaya in India, where the Khasi and Jaintia people lead the roots of rubber trees across rivers
through hollow betel nut trunks. A bridge takes years to carry anyone, and then gets stronger with age.

## Rules

1. **The guide.** A block of bamboo laid on its side, with open air or water under it, guides roots. A bamboo floor on
   solid ground, an upright post and stripped bamboo are left alone. An upright block of bamboo guides roots only up or
   down from a living root, so posts and hangers work inside a bridge and nowhere else.
2. **Creeping.** A guide next to a mangrove's roots, or to a living root that has knitted, along the guide's own
   direction, turns into a thin living root about 3.5 minutes later (*tune*). It has to knit before it leads on, so a bridge
   grows about 11 minutes a block from each end, and only one step of it is ever too thin for a person.
3. **The tree feeds it.** Roots only creep, thicken and mend while they lead back to a mangrove log with leaves on it,
   followed root by root through at most 1,024 blocks. Cut the tree and the bridge stays, but it stops growing and mending.
4. **Age.** Thin roots knit in about 8 minutes and thicken in about 11 more (*tune*).
5. **Footing.** Thin roots hold only bodies of up to 0.4 cubic blocks: a cat, wolf, fox, chicken, rabbit or dropped
   item. A person falls through. Knitted and thick roots hold everyone.
6. **Mending.** A break of up to 4 blocks along the bridge's own line closes by itself, about 5 minutes a block
   (*tune*). A longer one needs new bamboo.
7. **Bone meal** on bamboo that roots have reached brings them over it at once, and on a living root ages it one step.
   Thick roots drop mangrove roots, and any living root drops itself with Silk Touch.
8. **Game rule** `rootbridges:growth_speed` (100, in percent, 0 to 10000). 0 stops all of it.

## Choices made for 0.1

- Vanilla's block of bamboo is the guide, so there is nothing new to craft and the scaffolding looks like what it is.
- The guide's own axis says where a break was, so a bridge mends only in the line it was built in and never sprawls.
- One block with three ages. A living root can be waterlogged, so a low bridge doesn't make holes in a river.
- Only mangroves: the one vanilla tree with roots above ground.

## Tests

- Unit: the root search and its limit, the chances at each speed, who thin roots hold.
- GameTests: roots creep one block at a time and age; thin roots carry on nowhere; floors, walls, posts and stripped
  bamboo are left alone; a cut tree stops it; breaks of 4 mend and of 5 don't; a cow falls and a cat doesn't; bone meal;
  water stays; drops; the game rule.
- Client test: a bridge over water, the hanging rootlets from below, the three ages; strings resolve.
- Compat: Lithium, Sodium and Jade loaded.
