# Earworms 0.1.0: design

Source: section 7 of the build and release plan (Dec 11, 2026), "Earworms (villagers learn tunes)". Minecraft 26.4,
Fabric. Numbers marked *tune* wait on the owner's playtest. Prior-art check on Dec 13, 2026: no mod on Modrinth or
CurseForge has villagers learn, hum or spread tunes played to them (checked DJ Villager, Song Sounds, SongPlayer,
Immersive Melodies, Not So Boring Bard, Villager Sound Changer and others).

## Rules

1. **Hearing a tune.** Each villager and wandering trader within 16 blocks of a tunable note block hears the notes it
   plays, however it was played (a player, redstone, a note block song machine). Notes are grouped into a tune; a
   second with no note ends it. A tune is 3 to 16 notes; notes past the sixteenth are dropped.
2. **Learning.** A villager that hears the same tune (the same notes in the same order) three times learns it. Until
   then it remembers up to 8 tunes it is part way to learning. It knows 4 tunes at most and forgets the oldest past
   that. The tune's writer is the player who hit the note blocks, or for redstone the player nearest them, if one was
   within 16 blocks.
3. **Humming.** A villager that knows a tune hums one of them now and then: its own voice (the vanilla ambient sound)
   pitched to each note, a quarter second apart, with a note particle per note. Not while asleep or trading. The first
   hum after learning comes within a few seconds so the player notices; after that, every `earworms:hum_cooldown`
   ticks (1200, one minute) plus a random half of that again (*tune*).
4. **Spreading.** Villagers and wandering traders within 8 blocks of a hum count it as hearing the tune once, so a
   tune spreads through a village by itself and keeps its writer.
5. **Travel.** A wandering trader learns tunes the same way, hums them in the next village it visits, and so carries
   them there.
6. **The reward.** A villager that knows a tune a player wrote gives that player `earworms:discount_percent` (10) off
   the first cost of every trade, at least 1 item, never down to 0, and at most 25 percent. One discount per villager,
   however many of the player's tunes it knows. It stacks with reputation and Hero of the Village like vanilla's own.
7. **Keeping tunes.** What a villager knows and is learning is saved with it, and stays through turning into a zombie
   villager and being cured.
8. **Game rules.** `earworms:learning` (on) turns rules 1, 2 and 4 off; tunes already known are still hummed and still
   give the discount. `earworms:discount_percent` (10, 0 to 25) and `earworms:hum_cooldown` (1200, 20 to 72000).

## Choices made for 0.1

- The plan said tunes spread through gossip. Hearing a neighbour's hum does the same job, needs no extra hook into
  gossip, and is something a player can watch happen, so 0.1 spreads tunes by humming only.
- Vanilla sounds and particles only: no new textures, sounds or items, so nothing to draw.
- A tune cut short by a server restart is lost; only learned and part-learned tunes are saved.
- The Speaking Tubes link (tunes carried down a tube) waits for 0.2.

## Tests

- Unit: grouping notes into tunes, tunes too short or too long, learning on the third hearing, the four-tune limit,
  the writer, saving and loading a memory, the discount cap and rounding, note pitches.
- GameTests: real note blocks played by redstone three times teach a villager the tune with the nearby player as its
  writer, and it hums it soon after; two plays aren't enough; a villager 20 blocks away hears nothing; the learning rule
  turns it off; three hums teach a villager next door and a wandering trader, keeping the writer; a hum doesn't reach
  12 blocks; the discount is 10% for the writer and nothing for another player; a villager keeps its tunes through
  zombie conversion and curing; a memory saves and loads the same.
- Client test: a villager humming, with note particles; strings resolve; nothing about earworms in the log at WARN
  or ERROR.
- Compat: Lithium and Jade loaded.
