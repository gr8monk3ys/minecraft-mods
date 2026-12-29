# In Unison 0.1.0: design

Source: "New mod ideas, round two" (Dec 28, 2026), seventh on the list. Minecraft 26.4, Fabric. Numbers marked *tune*
wait on the owner's playtest. Prior-art check on Dec 28 and again on Dec 29, 2026: mods add fireflies or more of them;
none has them fall into step.

The idea comes from fireflies such as *Photinus carolinus* in the Great Smoky Mountains and *Pteroptyx* along rivers in
Southeast Asia, which flash together.

## Rules

1. **Flashing.** At night a firefly bush within 64 blocks of a player flashes once every 4 seconds. Each starts on its own
   beat, always the same for the same spot.
2. **A bank.** Bushes within 8 blocks see each other, and bushes joined that way, however long the chain, are a bank.
   Each night every bush in a bank moves half way to the bank's middle beat. Most banks flash as one after 4 to 6 nights.
3. **Settled.** A bush is settled when every bush it sees flashes within 2 ticks of it. A bush alone never settles.
4. **Redstone.** A settled bush gives a pulse with each flash, 4 ticks long and as strong as the number of bushes in step
   there: itself and those it sees, up to 15.
5. **It lasts.** Beats are saved with the chunk. A new bush starts on its own beat and unsettles its neighbours until it
   has joined in.
6. **Game rule** `inunison:flashing` (on). Off means no flashing, no learning and no pulses.

## Choices made for 0.1

- A bank follows its shared middle and not just the next bush along. With neighbours only, a ring of bushes round a pond
  takes weeks and can chase itself round for good.
- Bushes are found through the game's own index of points of interest, so wild bushes from before the mod count and
  nothing searches the world.
- The flash is two particles of the mod's own that shine by themselves: a soft glow and a few sparks. Vanilla's dust
  takes its light from the world, so at night it can hardly be seen.

## Tests

- Unit: 200 random banks settle in 3 to 6 nights on average and never more than 7; evenly spread beats still settle; the
  short way round the period.
- GameTests: bushes are found and forgotten; a clump and a ring settle; a bush alone or out of sight keeps its beat; two
  wires beside settled bushes light together every 80 ticks; nothing by day; the game rule.
- Client test: a pond ringed with settled bushes in a flash and between two; strings resolve.
- Compat: Lithium, C2ME and Jade loaded.
