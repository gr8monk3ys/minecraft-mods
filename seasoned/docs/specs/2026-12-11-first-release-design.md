# Seasoned 0.1.0: design

Campfires, soul campfires and smokers get better the more they cook, like a cast iron pan. Vanilla+, Fabric, Minecraft 26.2 (same versions as Patina & Chime). Written Dec 11, 2026, before any code. Numbers marked *tune* are first guesses for Lorenzo's playtest.

## Rules

1. **Seasoning per food group.** Every campfire, soul campfire and smoker keeps a score for each food group, from 0 to 128:

   | Group | Item tag | Vanilla items |
   |---|---|---|
   | Meat | `seasoned:seasons/meat` | beef, porkchop, mutton, chicken, rabbit |
   | Fish | `seasoned:seasons/fish` | cod, salmon |
   | Vegetables | `seasoned:seasons/vegetable` | potato |
   | Other | everything else a smoker or campfire cooks | kelp, and any modded recipe not tagged |

   Groups are item tags, so packs and other mods can sort their foods.

2. **Cooking seasons it.** Each finished item adds 1 to its group's score and multiplies every other group's score by 0.99 (*tune*), so a fish-only smoker becomes the best fish smoker and cooking beef in it slowly shifts it.

3. **Three tiers.** A group's score sets its tier: lightly seasoned at 16 or more, well at 64 or more, master at 128 (the cap). *tune*

   | Tier | Cook time | Saturation of the food it makes |
   |---|---|---|
   | None | vanilla | vanilla |
   | Lightly | 90% | +10% |
   | Well | 80% | +20% |
   | Master | 70% | +30% |

   The speed-up applies to the group of the item being cooked. Nutrition never changes, only saturation.

4. **Seasoned food.** Food from a seasoned cooker carries a `seasoned:seasoning` component holding its tier, and its food component's saturation is raised by the tier's bonus. Food of the same kind and tier stacks; plain and seasoned food don't. The tooltip says "Lightly seasoned", "Well seasoned" or "Master seasoned".

5. **No stalled smokers.** If a smoker's output slot already holds that food at another tier, the new item takes the tier already in the slot, so the stack keeps growing instead of blocking the smoker. The new tier shows from the next empty output.

6. **Rain.** A lit campfire with rain falling on it loses 5% of every score each 5 seconds (100 ticks) (*tune*). Soul campfires the same. Smokers are blocks with a roof and aren't affected. Lithium puts idle lit campfires to sleep, which would stop the rain check, so Seasoned turns off Lithium's `sleeping.campfire.lit` option through `lithium:options` in its fabric.mod.json (found by the compat run, Dec 11).

7. **Breaking resets.** Seasoning lives on the block entity, so breaking the block loses it, silk touch included. That's what makes a good smoker worth protecting.

8. **Comparator.** A comparator reading a campfire outputs 0 to 3 for the best tier among its groups. Smokers keep vanilla's comparator reading (how full they are), so existing smoker farms don't change. The campfire tells its comparators on its next tick when the signal changes, whether from cooking, rain or the game rule, so Seasoned also turns off Lithium's `sleeping.campfire.unlit` option (found by the compat run, Dec 22).

9. **Game rules.** `seasoned:seasoning` (on by default) turns the whole mod off: no scores change and no bonuses apply. `seasoned:rain_strips_campfires` (on by default) turns rule 6 off.

## What stays vanilla

Furnaces and blast furnaces, campfire smoke, fuel use, recipes, XP, and the food you already have.

## Technical approach

- Scores are a small record saved on the block entity as a persistent Fabric data attachment.
- Pure logic (scores, tiers, cook time, saturation) is plain Java in `SeasoningScores` and `SeasoningTier`, unit tested without the game.
- Mixins: the campfire's place-food and cook tick (cook time and output), the furnace's total cook time and burn step (smoker only), and the campfire block's comparator output. One mixin config: `seasoned.cooking.mixins.json`.
- Client: tooltip line through Fabric's item tooltip callback.
- No new blocks or items, so no new textures in 0.1.0. Optional tier overlays are left for later.

## Tests

- Unit: score gain and wear, cap, tier thresholds, cook-time and saturation formulas, group lookup fallback to Other.
- GameTests: a campfire and a smoker reach each tier after enough cooks; a master smoker cooks fish in fewer ticks than a fresh one; its fish carries the tier and higher saturation and stacks with same-tier fish; cooking beef wears the fish score; a campfire in rain loses seasoning and one under a roof doesn't; breaking and replacing resets; a hopper-fed smoker keeps running across a tier change; the comparator reads the tier; scores survive a block entity save and load; both game rules switch their part off; furnaces are untouched.
- Client GameTest: tooltip screenshot for each tier; every string resolves.
- Compat run: `-Pcompat=appleskin,lithium,jade`.

## Lorenzo's part

Playtest the numbers in survival (rule 2, 3 and 6 values), and decide whether tier overlays on the campfire logs and smoker front are worth adding.
