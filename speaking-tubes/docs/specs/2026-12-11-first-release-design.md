# Speaking Tubes 0.1.0: design

Source: the "Speaking Tubes" section of the build and release plan (Dec 11, 2026). Minecraft 26.4, Fabric.
Numbers marked *tune* wait on the owner's playtest.

## Rules

1. **Blocks.** Copper tube in 4 ages (copper, exposed, weathered, oxidized) and 4 waxed versions. A tube connects on
   all six sides to neighbouring tubes, like a pipe. Waxed and unwaxed tubes of any age connect to each other.
2. **Mouths.** A tube with at most one connected tube is a mouth (an end of the line, or a lone tube).
3. **Relay.** A vibration (game event) within 2 blocks of a mouth is replayed at every other mouth on the network
   that the path rules allow, at the mouth's centre. A sound played within 2 blocks of a mouth is replayed the same
   way, at half volume (*tune*).
4. **Range and age.** A path is a chain of connected tubes from one mouth to another; its length counts every tube in
   it, both mouths included. The oldest tube in the path sets the path's age, and the path must be no longer than
   that age allows: copper 64, exposed 48, weathered 32, oxidized 24 (*tune*; the plan gave no oxidized range).
   A mouth relays if any path to it qualifies.
5. **Filters by age.** Copper and exposed paths carry every vibration and sound. Weathered paths carry only loud ones:
   note blocks, bells, explosions and jukeboxes. Oxidized paths carry only music: note blocks and jukeboxes.
   (The plan listed weathered as "loud" without jukeboxes; jukeboxes are added so each older age carries a subset of
   the younger one's.) Game events are classified by the tags `speakingtubes:loud` and `speakingtubes:music`; a
   `minecraft:block_change` counts as loud when it happens at a bell. Sounds are classified by their id. Sculk sensor clicks and shrieks (tag `speakingtubes:ignored`) are never relayed,
   so two sensors on one tube can't set each other off forever.
6. **Wax and axes.** Honeycomb waxes a tube and an axe scrapes it back a stage, as vanilla copper. Wax stops aging.
7. **Plugs.** Anything that isn't a tube breaks the line. Wool needs no special rule: vanilla wool already blocks
   vibrations reaching a sensor through it, and a wool block in the line is simply not a tube.
8. **No loops.** While a relay is being replayed, mouths ignore what they hear, so a relayed event or sound is never
   relayed again. Each mouth relays at most eight game events and eight sounds per tick, which leaves room for
   a chord; what the tubes don't carry doesn't count.
9. **Wardens.** By default a relayed vibration carries no source entity, so a sculk shrieker can't tie it to a player
   and summon a warden, and a warden can't get angry at the player who made it. The game rule
   `speakingtubes:relay_wakes_wardens` (off) keeps the source entity.
10. **Game rules.** `speakingtubes:relay` (on) turns relaying off, which also answers land-claim worries on servers.
    `speakingtubes:max_network_size` (512) caps how many tubes a search visits.
11. **Recipe.** 3 copper ingots in a row make 6 copper tubes.
12. **Particles.** A vanilla vibration particle travels from where a sound or event started to the mouth that heard
    it. (The plan wanted the particle drawn along the tube; that waits for 0.2.)

## Deferred to 0.2

- Patina & Chime integration (music at a mouth feeds crystal growth): Patina & Chime targets 26.2, Speaking Tubes 26.4.
- Jukebox audio: discs play on the client, so only the jukebox's game event is relayed, not the song itself.
- Allays flying to a note block heard through a tube: an allay only keeps a liked note block if one stands where it
  heard it, and the relayed vibration arrives at the far mouth, not at the note block.

## Performance

A search over a dense 10x10x10 block of tubes (1,002 tubes) took 1.3 to 2.5 ms on CI runners (logged by the
performance GameTest, Dec 11). Each mouth's routes are cached per loudness until any tube is placed, removed, ages, or
loads or unloads, so a doorbell or alarm that fires often costs one lookup per relay.

## Tests

- Unit: range per age; filters per age; a path's age is its oldest tube; the search on sample graphs (straight line at
  64 and 65, branches, an old tube in the only path, a detour around an old tube, the size cap).
- GameTests: a step at mouth A triggers a sculk sensor at mouth B; 64 tubes work and 65 don't on fresh copper;
  weathered drops a step but passes a bell and a note block; oxidized passes a note block but not a bell; wax holds age
  through random ticks; an axe scrapes; a wool block plugs; two mouths with a short line relay once and don't loop;
  a branching network reaches every mouth; a relayed vibration has no source entity unless the warden rule is on;
  the relay rule turns it off; a sound at mouth A is replayed at mouth B; the recipe makes 6 tubes; a 1,000-tube
  network relaying every tick stays under a tick budget, logged.
- Client test: screenshots of all ages, a corner and mouths; every model, texture and string resolves.
- Compat: Lithium, Jade, C2ME and FerriteCore loaded for the game and client tests (FerriteCore had no 26.4 build on
  Dec 11 and is skipped until it does).
